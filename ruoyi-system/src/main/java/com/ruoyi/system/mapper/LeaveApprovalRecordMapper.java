package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.LeaveApprovalRecord;

/**
 * 请假审批记录 数据层
 *
 * @author ruoyi
 */
public interface LeaveApprovalRecordMapper
{
    /**
     * 新增审批轨迹
     *
     * @param record 审批记录
     * @return 结果
     */
    int insertLeaveApprovalRecord(LeaveApprovalRecord record);

    /**
     * 按请假单ID查询轨迹（按操作时间升序）
     *
     * @param requestId 请假单ID
     * @return 集合
     */
    List<LeaveApprovalRecord> listRecordsByRequestId(Long requestId);
}
