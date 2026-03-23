package com.ruoyi.system.mapper;

import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.system.domain.LeaveRequest;

/**
 * 请假申请单 数据层
 *
 * @author ruoyi
 */
public interface LeaveRequestMapper
{
    /**
     * 新增请假申请单
     *
     * @param request 请假申请单
     * @return 结果
     */
    int insertLeaveRequest(LeaveRequest request);

    /**
     * 查询请假申请单
     *
     * @param id 主键
     * @return 请假申请单
     */
    LeaveRequest selectLeaveRequestById(Long id);

    /**
     * 查询请假申请单列表（通用条件，不含数据权限）
     *
     * @param query 查询条件
     * @return 集合
     */
    List<LeaveRequest> selectLeaveRequestList(LeaveRequest query);

    /**
     * 我的请假列表
     *
     * @param query 查询条件（applicantId 必填）
     * @return 集合
     */
    List<LeaveRequest> selectMyLeaveList(LeaveRequest query);

    /**
     * 审批待办列表（当前用户为对应层级审批人且状态匹配）
     *
     * @param query 查询条件（params.approverId 为当前用户ID）
     * @return 集合
     */
    List<LeaveRequest> selectTodoList(LeaveRequest query);

    /**
     * 我已审批列表（曾作为审批人产生通过/驳回记录）
     *
     * @param query 查询条件（params.operatorId 为当前用户ID）
     * @return 集合
     */
    List<LeaveRequest> selectProcessedList(LeaveRequest query);

    /**
     * 管理端全量列表（配合 params.dataScope）
     *
     * @param query 查询条件
     * @return 集合
     */
    List<LeaveRequest> selectAdminList(LeaveRequest query);

    /**
     * 乐观锁更新状态（WHERE id + fromStatus + version）
     *
     * @param id 主键
     * @param fromStatus 期望当前状态
     * @param toStatus 目标状态
     * @param version 期望版本号
     * @param updateBy 更新人
     * @param nextCurrentLevel 下一审批层级，可空表示不修改 current_level
     * @return 影响行数
     */
    int updateStatusWithVersion(@Param("id") Long id, @Param("fromStatus") String fromStatus,
        @Param("toStatus") String toStatus, @Param("version") Integer version, @Param("updateBy") String updateBy,
        @Param("nextCurrentLevel") Integer nextCurrentLevel);

    /**
     * 锁定与时间段重叠的进行中申请单（FOR UPDATE），用于提交前判重
     *
     * @param applicantId 申请人
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 被锁定的行（可能为空）
     */
    List<LeaveRequest> lockOverlappingInProgress(@Param("applicantId") Long applicantId,
        @Param("startTime") Date startTime, @Param("endTime") Date endTime);
}
