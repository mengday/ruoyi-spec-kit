package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.LeaveApprovalRecord;
import com.ruoyi.system.domain.LeaveRequest;

/**
 * 请假审批 服务层
 *
 * @author ruoyi
 */
public interface ILeaveService
{
    /**
     * 提交请假（创建即进入待一级审批）
     *
     * @param request 请假单（需已设置 applicantId、createBy 等业务字段）
     * @return 持久化后的请假单（含生成的主键、单号等）
     */
    LeaveRequest apply(LeaveRequest request);

    /**
     * 审批通过
     *
     * @param requestId 请假单 ID
     * @param operatorUserId 操作人用户 ID（须为当前层级审批人）
     * @param comment 审批意见
     */
    void approve(Long requestId, Long operatorUserId, String comment);

    /**
     * 审批驳回
     *
     * @param requestId 请假单 ID
     * @param operatorUserId 操作人用户 ID
     * @param comment 审批意见
     */
    void reject(Long requestId, Long operatorUserId, String comment);

    /**
     * 申请人撤回
     *
     * @param requestId 请假单 ID
     * @param applicantUserId 申请人用户 ID
     * @param comment 说明（可空）
     */
    void cancel(Long requestId, Long applicantUserId, String comment);

    /**
     * 按主键查询
     *
     * @param requestId 主键
     * @return 请假单，不存在则返回 null
     */
    LeaveRequest getById(Long requestId);

    /**
     * 我的请假（query.applicantId 须由调用方设置）
     */
    List<LeaveRequest> listMyLeave(LeaveRequest query);

    /**
     * 我的待办（当前用户为对应层级审批人）
     *
     * @param query 筛选条件
     * @param approverUserId 当前审批人用户 ID
     */
    List<LeaveRequest> listTodo(LeaveRequest query, Long approverUserId);

    /**
     * 我已审批（曾作为审批人通过/驳回）
     *
     * @param query 筛选条件
     * @param operatorUserId 当前用户 ID
     */
    List<LeaveRequest> listProcessed(LeaveRequest query, Long operatorUserId);

    /**
     * 管理端列表（params.dataScope 由调用方注入）
     */
    List<LeaveRequest> listAdmin(LeaveRequest query);

    /**
     * 审批轨迹列表
     */
    List<LeaveApprovalRecord> listApprovalRecords(Long requestId);
}
