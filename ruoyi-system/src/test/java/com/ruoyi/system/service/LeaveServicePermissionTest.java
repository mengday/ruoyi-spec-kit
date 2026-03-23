package com.ruoyi.system.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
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

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.system.domain.LeaveApprovalRecord;
import com.ruoyi.system.domain.LeaveRequest;
import com.ruoyi.system.mapper.LeaveApprovalRecordMapper;
import com.ruoyi.system.mapper.LeaveRequestMapper;
import com.ruoyi.system.service.impl.LeaveServiceImpl;

/**
 * 请假权限与待办校验
 */
@ExtendWith(MockitoExtension.class)
class LeaveServicePermissionTest
{
    @Mock
    private LeaveRequestMapper leaveRequestMapper;

    @Mock
    private LeaveApprovalRecordMapper leaveApprovalRecordMapper;

    @InjectMocks
    private LeaveServiceImpl leaveService;

    @BeforeEach
    void stubInsert()
    {
        lenient().when(leaveRequestMapper.insertLeaveRequest(any(LeaveRequest.class))).thenAnswer(invocation -> {
            LeaveRequest r = invocation.getArgument(0);
            r.setId(10L);
            return 1;
        });
        lenient().when(leaveApprovalRecordMapper.insertLeaveApprovalRecord(any(LeaveApprovalRecord.class))).thenReturn(1);
    }

    @Test
    void cancel_when_notApplicant_shouldFail()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        leaveService.apply(buildApply());

        LeaveRequest row = pendingL1();
        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(row);

        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.cancel(10L, 999L, "x"));
        assertEquals("仅申请人本人可撤回请假", ex.getMessage());
    }

    @Test
    void approve_when_wrongApprover_shouldFail()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        leaveService.apply(buildApply());

        LeaveRequest row = pendingL1();
        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(row);

        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.approve(10L, 2L, "x"));
        assertEquals("您不是当前待办审批人", ex.getMessage());
    }

    @Test
    void reject_at_l2_when_l1Operator_shouldFail()
    {
        when(leaveRequestMapper.lockOverlappingInProgress(anyLong(), any(), any())).thenReturn(Collections.emptyList());
        leaveService.apply(buildApply());

        LeaveRequest row = pendingL2();
        when(leaveRequestMapper.selectLeaveRequestById(10L)).thenReturn(row);

        ServiceException ex = assertThrows(ServiceException.class, () -> leaveService.reject(10L, 1L, "x"));
        assertEquals("您不是当前待办审批人", ex.getMessage());
    }

    @Test
    void adminList_shouldApplyDataScope() throws Exception
    {
        Method m = LeaveServiceImpl.class.getMethod("listAdmin", LeaveRequest.class);
        DataScope ds = m.getAnnotation(DataScope.class);
        assertNotNull(ds);
        assertEquals("d", ds.deptAlias());
        assertEquals("u", ds.userAlias());
    }

    @Test
    void adminList_queryPassesDataScopeParamToMapper()
    {
        when(leaveRequestMapper.selectAdminList(any(LeaveRequest.class))).thenReturn(Collections.emptyList());
        LeaveRequest q = new LeaveRequest();
        q.getParams().put("dataScope", " AND (1=1)");
        leaveService.listAdmin(q);
        ArgumentCaptor<LeaveRequest> cap = ArgumentCaptor.forClass(LeaveRequest.class);
        verify(leaveRequestMapper).selectAdminList(cap.capture());
        assertEquals(" AND (1=1)", cap.getValue().getParams().get("dataScope"));
    }

    private static LeaveRequest buildApply()
    {
        LeaveRequest r = new LeaveRequest();
        r.setApplicantId(100L);
        r.setApplicantDeptId(1L);
        r.setLeaveType("ANNUAL");
        r.setStartTime(new Date(124, 2, 1, 0, 0, 0));
        r.setEndTime(new Date(124, 2, 2, 0, 0, 0));
        r.setReason("r");
        r.setL1ApproverId(1L);
        r.setL2ApproverId(2L);
        r.setCreateBy("u100");
        return r;
    }

    private static LeaveRequest pendingL1()
    {
        LeaveRequest r = new LeaveRequest();
        r.setId(10L);
        r.setApplicantId(100L);
        r.setStatus("PENDING_L1");
        r.setCurrentLevel(1);
        r.setVersion(0);
        r.setL1ApproverId(1L);
        r.setL2ApproverId(2L);
        r.setLeaveDays(BigDecimal.ONE);
        return r;
    }

    private static LeaveRequest pendingL2()
    {
        LeaveRequest r = pendingL1();
        r.setStatus("PENDING_L2");
        r.setCurrentLevel(2);
        r.setVersion(1);
        return r;
    }
}
