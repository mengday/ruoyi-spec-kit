package com.ruoyi.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Date;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.LeaveRequest;
import com.ruoyi.system.mapper.LeaveApprovalRecordMapper;
import com.ruoyi.system.mapper.LeaveRequestMapper;
import com.ruoyi.system.service.impl.LeaveServiceImpl;

/**
 * 请假提交校验：审批人、时间、重叠
 */
@ExtendWith(MockitoExtension.class)
class LeaveServiceValidationTest
{
    @Mock
    private LeaveRequestMapper leaveRequestMapper;

    @Mock
    private LeaveApprovalRecordMapper leaveApprovalRecordMapper;

    @InjectMocks
    private LeaveServiceImpl leaveService;

    @Test
    void apply_when_approverEmpty_shouldFail()
    {
        LeaveRequest r = validBody();
        r.setL1ApproverId(null);
        r.setL2ApproverId(2L);
        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.apply(r));
        assertEquals("审批人不能为空", ex.getMessage());
        verify(leaveRequestMapper, never()).lockOverlappingInProgress(anyLong(), any(), any());
    }

    @Test
    void apply_when_sameApprover_shouldFail()
    {
        LeaveRequest r = validBody();
        r.setL1ApproverId(5L);
        r.setL2ApproverId(5L);
        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.apply(r));
        assertEquals("一级与二级审批人不能相同", ex.getMessage());
    }

    @Test
    void apply_when_approverIsApplicant_shouldFail()
    {
        LeaveRequest r = validBody();
        r.setL1ApproverId(100L);
        r.setL2ApproverId(2L);
        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.apply(r));
        assertEquals("审批人不能为申请人本人", ex.getMessage());
    }

    @Test
    void apply_when_startNotBeforeEnd_shouldFail()
    {
        LeaveRequest r = validBody();
        r.setStartTime(new Date(124, 2, 5, 0, 0, 0));
        r.setEndTime(new Date(124, 2, 5, 0, 0, 0));
        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.apply(r));
        assertEquals("开始时间必须早于结束时间", ex.getMessage());
    }

    @Test
    void apply_when_leaveTypeInvalid_shouldFail()
    {
        LeaveRequest r = validBody();
        r.setLeaveType("MATERNITY");
        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.apply(r));
        assertEquals("请假类型无效，首版仅支持年假、事假、病假", ex.getMessage());
        verify(leaveRequestMapper, never()).lockOverlappingInProgress(anyLong(), any(), any());
    }

    @Test
    void apply_when_overlapInProgress_shouldFail()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any()))
            .thenReturn(Collections.singletonList(new LeaveRequest()));

        LeaveRequest r = validBody();
        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.apply(r));
        assertEquals("与进行中的请假时间重叠，无法提交", ex.getMessage());
        verify(leaveRequestMapper, never()).insertLeaveRequest(any(LeaveRequest.class));
    }

    private static LeaveRequest validBody()
    {
        LeaveRequest r = new LeaveRequest();
        r.setApplicantId(100L);
        r.setApplicantDeptId(1L);
        r.setLeaveType("ANNUAL");
        r.setStartTime(new Date(124, 2, 1, 0, 0, 0));
        r.setEndTime(new Date(124, 2, 3, 0, 0, 0));
        r.setReason("ok");
        r.setL1ApproverId(1L);
        r.setL2ApproverId(2L);
        r.setCreateBy("u100");
        return r;
    }
}
