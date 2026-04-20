package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.Seq;
import com.ruoyi.system.domain.LeaveApprovalRecord;
import com.ruoyi.system.domain.LeaveRequest;
import com.ruoyi.system.mapper.LeaveApprovalRecordMapper;
import com.ruoyi.system.mapper.LeaveRequestMapper;
import com.ruoyi.system.service.ILeaveService;

/**
 * 请假审批 服务实现
 *
 * @author ruoyi
 */
@Service
public class LeaveServiceImpl implements ILeaveService
{
    private static final ZoneId ZONE_CN = ZoneId.of("GMT+8");

    private static final String STATUS_PENDING_L1 = "PENDING_L1";

    private static final String STATUS_PENDING_L2 = "PENDING_L2";

    private static final String STATUS_APPROVED = "APPROVED";

    private static final String STATUS_REJECTED = "REJECTED";

    private static final String STATUS_CANCELLED = "CANCELLED";

    /** 提交前虚拟状态，用于 SUBMIT 轨迹 from_status（满足 NOT NULL） */
    private static final String STATUS_INIT = "INIT";

    private static final String ACTION_SUBMIT = "SUBMIT";

    private static final String ACTION_APPROVE = "APPROVE";

    private static final String ACTION_REJECT = "REJECT";

    private static final String ACTION_CANCEL = "CANCEL";

    private static final String ROLE_APPLICANT = "APPLICANT";

    private static final String ROLE_APPROVER = "APPROVER";

    private static final String MSG_STATUS_CONFLICT = "单据状态已更新，请刷新后重试";

    /** 首版固定三类：固定码或中文展示值 */
    private static final Set<String> ALLOWED_LEAVE_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
        "ANNUAL", "PERSONAL", "SICK", "年假", "事假", "病假")));

    @Autowired
    private LeaveRequestMapper leaveRequestMapper;

    @Autowired
    private LeaveApprovalRecordMapper leaveApprovalRecordMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LeaveRequest apply(LeaveRequest request)
    {
        if (request == null)
        {
            throw new ServiceException("请假参数不能为空");
        }
        Long applicantId = request.getApplicantId();
        if (applicantId == null)
        {
            throw new ServiceException("申请人信息不完整");
        }
        validateTimeRange(request.getStartTime(), request.getEndTime());
        validateApprovers(request.getL1ApproverId(), request.getL2ApproverId(), applicantId);
        validateLeaveType(request.getLeaveType());

        List<LeaveRequest> locked = leaveRequestMapper.lockOverlappingInProgress(applicantId,
            request.getStartTime(), request.getEndTime());
        if (locked != null && !locked.isEmpty())
        {
            throw new ServiceException("与进行中的请假时间重叠，无法提交");
        }

        request.setRequestNo(buildRequestNo());
        request.setStatus(STATUS_PENDING_L1);
        request.setCurrentLevel(1);
        request.setVersion(0);
        request.setLeaveDays(calcLeaveDaysNatural(request.getStartTime(), request.getEndTime()));
        request.setLastActionTime(new Date());
        if (StringUtils.isEmpty(request.getDelFlag()))
        {
            request.setDelFlag("0");
        }

        leaveRequestMapper.insertLeaveRequest(request);
        insertApprovalRecord(request.getId(), ACTION_SUBMIT, 0, applicantId, ROLE_APPLICANT, null, STATUS_INIT,
            STATUS_PENDING_L1, request.getCreateBy());
        return request;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long requestId, Long operatorUserId, String comment)
    {
        LeaveRequest db = requireRequest(requestId);
        assertApprover(db, operatorUserId);

        String from = db.getStatus();
        if (STATUS_PENDING_L1.equals(from))
        {
            assertLevel(db, 1, operatorUserId);
            int rows = leaveRequestMapper.updateStatusWithVersion(db.getId(), STATUS_PENDING_L1, STATUS_PENDING_L2,
                db.getVersion(), updateByOf(operatorUserId), 2);
            if (rows != 1)
            {
                throw new ServiceException(MSG_STATUS_CONFLICT);
            }
            insertApprovalRecord(db.getId(), ACTION_APPROVE, 1, operatorUserId, ROLE_APPROVER, comment,
                STATUS_PENDING_L1, STATUS_PENDING_L2, updateByOf(operatorUserId));
        }
        else if (STATUS_PENDING_L2.equals(from))
        {
            assertLevel(db, 2, operatorUserId);
            int rows = leaveRequestMapper.updateStatusWithVersion(db.getId(), STATUS_PENDING_L2, STATUS_APPROVED,
                db.getVersion(), updateByOf(operatorUserId), null);
            if (rows != 1)
            {
                throw new ServiceException(MSG_STATUS_CONFLICT);
            }
            insertApprovalRecord(db.getId(), ACTION_APPROVE, 2, operatorUserId, ROLE_APPROVER, comment,
                STATUS_PENDING_L2, STATUS_APPROVED, updateByOf(operatorUserId));
        }
        else
        {
            throw new ServiceException("当前状态不可审批");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long requestId, Long operatorUserId, String comment)
    {
        LeaveRequest db = requireRequest(requestId);
        assertApprover(db, operatorUserId);

        String from = db.getStatus();
        if (STATUS_PENDING_L1.equals(from))
        {
            assertLevel(db, 1, operatorUserId);
            int rows = leaveRequestMapper.updateStatusWithVersion(db.getId(), STATUS_PENDING_L1, STATUS_REJECTED,
                db.getVersion(), updateByOf(operatorUserId), null);
            if (rows != 1)
            {
                throw new ServiceException(MSG_STATUS_CONFLICT);
            }
            insertApprovalRecord(db.getId(), ACTION_REJECT, 1, operatorUserId, ROLE_APPROVER, comment,
                STATUS_PENDING_L1, STATUS_REJECTED, updateByOf(operatorUserId));
        }
        else if (STATUS_PENDING_L2.equals(from))
        {
            assertLevel(db, 2, operatorUserId);
            int rows = leaveRequestMapper.updateStatusWithVersion(db.getId(), STATUS_PENDING_L2, STATUS_REJECTED,
                db.getVersion(), updateByOf(operatorUserId), null);
            if (rows != 1)
            {
                throw new ServiceException(MSG_STATUS_CONFLICT);
            }
            insertApprovalRecord(db.getId(), ACTION_REJECT, 2, operatorUserId, ROLE_APPROVER, comment,
                STATUS_PENDING_L2, STATUS_REJECTED, updateByOf(operatorUserId));
        }
        else
        {
            throw new ServiceException("当前状态不可驳回");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long requestId, Long applicantUserId, String comment)
    {
        LeaveRequest db = requireRequest(requestId);
        if (!Objects.equals(db.getApplicantId(), applicantUserId))
        {
            throw new ServiceException("仅申请人本人可撤回请假");
        }
        String from = db.getStatus();
        if (!STATUS_PENDING_L1.equals(from) && !STATUS_PENDING_L2.equals(from))
        {
            throw new ServiceException("当前状态不可撤回");
        }
        int rows = leaveRequestMapper.updateStatusWithVersion(db.getId(), from, STATUS_CANCELLED, db.getVersion(),
            updateByOf(applicantUserId), null);
        if (rows != 1)
        {
            throw new ServiceException(MSG_STATUS_CONFLICT);
        }
        insertApprovalRecord(db.getId(), ACTION_CANCEL, 0, applicantUserId, ROLE_APPLICANT, comment, from,
            STATUS_CANCELLED, updateByOf(applicantUserId));
    }

    @Override
    public LeaveRequest getById(Long requestId)
    {
        return leaveRequestMapper.selectLeaveRequestById(requestId);
    }

    @Override
    public List<LeaveRequest> listMyLeave(LeaveRequest query)
    {
        return leaveRequestMapper.selectMyLeaveList(query);
    }

    @Override
    public List<LeaveRequest> listTodo(LeaveRequest query, Long approverUserId)
    {
        ensureParams(query).put("approverId", approverUserId);
        return leaveRequestMapper.selectTodoList(query);
    }

    @Override
    public List<LeaveRequest> listProcessed(LeaveRequest query, Long operatorUserId)
    {
        ensureParams(query).put("operatorId", operatorUserId);
        return leaveRequestMapper.selectProcessedList(query);
    }

    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<LeaveRequest> listAdmin(LeaveRequest query)
    {
        return leaveRequestMapper.selectAdminList(query);
    }

    @Override
    public List<LeaveApprovalRecord> listApprovalRecords(Long requestId)
    {
        return leaveApprovalRecordMapper.listRecordsByRequestId(requestId);
    }

    private static void validateLeaveType(String leaveType)
    {
        if (StringUtils.isEmpty(leaveType))
        {
            throw new ServiceException("请假类型不能为空");
        }
        String normalized = leaveType.trim();
        if (!ALLOWED_LEAVE_TYPES.contains(normalized))
        {
            throw new ServiceException("请假类型无效，首版仅支持年假、事假、病假");
        }
    }

    private static void validateTimeRange(Date start, Date end)
    {
        if (start == null || end == null)
        {
            throw new ServiceException("请假起止时间不能为空");
        }
        if (!start.before(end))
        {
            throw new ServiceException("开始时间必须早于结束时间");
        }
    }

    private static void validateApprovers(Long l1, Long l2, Long applicantId)
    {
        if (l1 == null || l2 == null)
        {
            throw new ServiceException("审批人不能为空");
        }
        if (l1.equals(l2))
        {
            throw new ServiceException("一级与二级审批人不能相同");
        }
        if (l1.equals(applicantId) || l2.equals(applicantId))
        {
            throw new ServiceException("审批人不能为申请人本人");
        }
    }

    private static BigDecimal calcLeaveDaysNatural(Date start, Date end)
    {
        LocalDate s = start.toInstant().atZone(ZONE_CN).toLocalDate();
        LocalDate e = end.toInstant().atZone(ZONE_CN).toLocalDate();
        long days = ChronoUnit.DAYS.between(s, e) + 1;
        return BigDecimal.valueOf(days).setScale(1, RoundingMode.HALF_UP);
    }

    private LeaveRequest requireRequest(Long requestId)
    {
        LeaveRequest db = leaveRequestMapper.selectLeaveRequestById(requestId);
        if (db == null)
        {
            throw new ServiceException("请假单不存在");
        }
        return db;
    }

    private static void assertApprover(LeaveRequest db, Long operatorUserId)
    {
        if (operatorUserId == null)
        {
            throw new ServiceException("操作人信息不完整");
        }
        boolean ok = (STATUS_PENDING_L1.equals(db.getStatus()) && operatorUserId.equals(db.getL1ApproverId()))
            || (STATUS_PENDING_L2.equals(db.getStatus()) && operatorUserId.equals(db.getL2ApproverId()));
        if (!ok)
        {
            throw new ServiceException("您不是当前待办审批人");
        }
    }

    private static void assertLevel(LeaveRequest db, int expectedLevel, Long operatorUserId)
    {
        if (db.getCurrentLevel() == null || db.getCurrentLevel() != expectedLevel)
        {
            throw new ServiceException("审批层级与单据状态不一致");
        }
    }

    private void insertApprovalRecord(Long requestId, String action, Integer level, Long operatorId,
        String operatorRole, String comment, String fromStatus, String toStatus, String createBy)
    {
        LeaveApprovalRecord rec = new LeaveApprovalRecord();
        rec.setRequestId(requestId);
        rec.setAction(action);
        rec.setLevel(level);
        rec.setOperatorId(operatorId);
        rec.setOperatorRole(operatorRole);
        rec.setComment(comment);
        rec.setFromStatus(fromStatus);
        rec.setToStatus(toStatus);
        rec.setActionTime(new Date());
        rec.setCreateBy(createBy);
        leaveApprovalRecordMapper.insertLeaveApprovalRecord(rec);
    }

    private static String buildRequestNo()
    {
        return "LV" + Seq.getId();
    }

    private static String updateByOf(Long userId)
    {
        return userId == null ? "" : String.valueOf(userId);
    }

    private static java.util.Map<String, Object> ensureParams(LeaveRequest query)
    {
        if (query.getParams() == null)
        {
            query.setParams(new HashMap<>());
        }
        return query.getParams();
    }
}
