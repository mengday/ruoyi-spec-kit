package com.ruoyi.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.LeaveApprovalRecord;
import com.ruoyi.system.domain.LeaveRequest;
import com.ruoyi.system.mapper.LeaveApprovalRecordMapper;
import com.ruoyi.system.mapper.LeaveRequestMapper;
import com.ruoyi.system.service.impl.LeaveServiceImpl;

/**
 * 请假状态机核心流转
 */
@ExtendWith(MockitoExtension.class)
class LeaveServiceStateMachineTest
{
    @Mock
    private LeaveRequestMapper leaveRequestMapper;

    @Mock
    private LeaveApprovalRecordMapper leaveApprovalRecordMapper;

    @InjectMocks
    private LeaveServiceImpl leaveService;

    @BeforeEach
    void stubInsertRequest()
    {
        when(leaveRequestMapper.insertLeaveRequest(any(LeaveRequest.class))).thenAnswer(invocation -> {
            LeaveRequest r = invocation.getArgument(0);
            if (r.getId() == null)
            {
                r.setId(10L);
            }
            return 1;
        });
        when(leaveApprovalRecordMapper.insertLeaveApprovalRecord(any(LeaveApprovalRecord.class))).thenReturn(1);
    }

    @Test
    void submit_then_l1Approve_then_l2Approve_shouldEndApproved()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());

        LeaveRequest req = baseApplyCommand();
        LeaveRequest saved = leaveService.apply(req);
        assertEquals(10L, saved.getId());
        assertEquals("PENDING_L1", saved.getStatus());

        LeaveRequest pendingL1 = pendingL1Row(0);
        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL1);
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L1"), eq("PENDING_L2"), eq(0), any(),
            eq(2))).thenReturn(1);

        leaveService.approve(10L, 1L, "ok-l1");

        LeaveRequest pendingL2 = pendingL2Row(1);
        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL2);
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L2"), eq("APPROVED"), eq(1), any(),
            isNull())).thenReturn(1);

        leaveService.approve(10L, 2L, "ok-l2");

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(approvedRow());
        assertEquals("APPROVED", leaveService.getById(10L).getStatus());

        ArgumentCaptor<LeaveApprovalRecord> cap = ArgumentCaptor.forClass(LeaveApprovalRecord.class);
        verify(leaveApprovalRecordMapper, times(3)).insertLeaveApprovalRecord(cap.capture());
        LeaveApprovalRecord submitRec = cap.getAllValues().get(0);
        assertEquals("SUBMIT", submitRec.getAction());
        assertEquals("INIT", submitRec.getFromStatus());
        assertEquals("PENDING_L1", submitRec.getToStatus());
        assertEquals("APPROVE", cap.getAllValues().get(1).getAction());
        assertEquals("APPROVE", cap.getAllValues().get(2).getAction());
    }

    @Test
    void submit_then_l1Reject_shouldEndRejected()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        LeaveRequest req = baseApplyCommand();
        leaveService.apply(req);

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL1Row(0));
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L1"), eq("REJECTED"), eq(0), any(),
            isNull())).thenReturn(1);

        leaveService.reject(10L, 1L, "no");

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(rejectedRow());
        assertEquals("REJECTED", leaveService.getById(10L).getStatus());
    }

    @Test
    void submit_l1Approve_l2Reject_shouldEndRejected()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        leaveService.apply(baseApplyCommand());

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL1Row(0));
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L1"), eq("PENDING_L2"), eq(0), any(),
            eq(2))).thenReturn(1);
        leaveService.approve(10L, 1L, "pass1");

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL2Row(1));
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L2"), eq("REJECTED"), eq(1), any(),
            isNull())).thenReturn(1);
        leaveService.reject(10L, 2L, "no2");

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(rejectedRow());
        assertEquals("REJECTED", leaveService.getById(10L).getStatus());
    }

    @Test
    void cancel_at_pendingL1_shouldEndCancelled()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        leaveService.apply(baseApplyCommand());

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL1Row(0));
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L1"), eq("CANCELLED"), eq(0), any(),
            isNull())).thenReturn(1);

        leaveService.cancel(10L, 100L, "撤了");

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(cancelledRow());
        assertEquals("CANCELLED", leaveService.getById(10L).getStatus());
    }

    @Test
    void cancel_at_pendingL2_shouldEndCancelled()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        leaveService.apply(baseApplyCommand());

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL1Row(0));
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L1"), eq("PENDING_L2"), eq(0), any(),
            eq(2))).thenReturn(1);
        leaveService.approve(10L, 1L, "ok");

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL2Row(1));
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L2"), eq("CANCELLED"), eq(1), any(),
            isNull())).thenReturn(1);

        leaveService.cancel(10L, 100L, "撤了");

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(cancelledRow());
        assertEquals("CANCELLED", leaveService.getById(10L).getStatus());
    }

    @Test
    void approve_when_update_returns_zero_shouldThrowStatusConflictMessage()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        leaveService.apply(baseApplyCommand());

        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(pendingL1Row(0));
        when(leaveRequestMapper.updateStatusWithVersion(eq(10L), eq("PENDING_L1"), eq("PENDING_L2"), eq(0), any(),
            eq(2))).thenReturn(0);

        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.approve(10L, 1L, "x"));
        assertEquals("单据状态已更新，请刷新后重试", ex.getMessage());
    }

    private static LeaveRequest baseApplyCommand()
    {
        LeaveRequest r = new LeaveRequest();
        r.setApplicantId(100L);
        r.setApplicantDeptId(1L);
        r.setLeaveType("ANNUAL");
        r.setStartTime(new Date(124, 2, 1, 0, 0, 0));
        r.setEndTime(new Date(124, 2, 3, 23, 59, 59));
        r.setReason("rest");
        r.setL1ApproverId(1L);
        r.setL2ApproverId(2L);
        r.setCreateBy("u100");
        return r;
    }

    private static LeaveRequest pendingL1Row(int version)
    {
        LeaveRequest r = new LeaveRequest();
        r.setId(10L);
        r.setApplicantId(100L);
        r.setStatus("PENDING_L1");
        r.setCurrentLevel(1);
        r.setVersion(version);
        r.setL1ApproverId(1L);
        r.setL2ApproverId(2L);
        r.setLeaveDays(new BigDecimal("3.0"));
        return r;
    }

    private static LeaveRequest pendingL2Row(int version)
    {
        LeaveRequest r = pendingL1Row(version);
        r.setStatus("PENDING_L2");
        r.setCurrentLevel(2);
        return r;
    }

    private static LeaveRequest approvedRow()
    {
        LeaveRequest r = pendingL2Row(2);
        r.setStatus("APPROVED");
        return r;
    }

    private static LeaveRequest rejectedRow()
    {
        LeaveRequest r = pendingL1Row(1);
        r.setStatus("REJECTED");
        return r;
    }

    private static LeaveRequest cancelledRow()
    {
        LeaveRequest r = pendingL1Row(1);
        r.setStatus("CANCELLED");
        return r;
    }
}
