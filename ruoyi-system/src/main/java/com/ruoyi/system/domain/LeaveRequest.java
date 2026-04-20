package com.ruoyi.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 请假申请单表 leave_request
 *
 * @author ruoyi
 */
public class LeaveRequest extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 申请单号 */
    private String requestNo;

    /** 申请人用户ID */
    private Long applicantId;

    /** 申请人部门ID */
    private Long applicantDeptId;

    /** 请假类型 */
    private String leaveType;

    /** 开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /** 结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endTime;

    /** 请假天数 */
    private BigDecimal leaveDays;

    /** 事由 */
    private String reason;

    /** 单据状态 */
    private String status;

    /** 当前审批层级 */
    private Integer currentLevel;

    /** 一级审批人用户ID */
    private Long l1ApproverId;

    /** 二级审批人用户ID */
    private Long l2ApproverId;

    /** 乐观锁版本 */
    private Integer version;

    /** 最后操作时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastActionTime;

    /** 扩展JSON */
    private String extJson;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getRequestNo()
    {
        return requestNo;
    }

    public void setRequestNo(String requestNo)
    {
        this.requestNo = requestNo;
    }

    public Long getApplicantId()
    {
        return applicantId;
    }

    public void setApplicantId(Long applicantId)
    {
        this.applicantId = applicantId;
    }

    public Long getApplicantDeptId()
    {
        return applicantDeptId;
    }

    public void setApplicantDeptId(Long applicantDeptId)
    {
        this.applicantDeptId = applicantDeptId;
    }

    public String getLeaveType()
    {
        return leaveType;
    }

    public void setLeaveType(String leaveType)
    {
        this.leaveType = leaveType;
    }

    public Date getStartTime()
    {
        return startTime;
    }

    public void setStartTime(Date startTime)
    {
        this.startTime = startTime;
    }

    public Date getEndTime()
    {
        return endTime;
    }

    public void setEndTime(Date endTime)
    {
        this.endTime = endTime;
    }

    public BigDecimal getLeaveDays()
    {
        return leaveDays;
    }

    public void setLeaveDays(BigDecimal leaveDays)
    {
        this.leaveDays = leaveDays;
    }

    public String getReason()
    {
        return reason;
    }

    public void setReason(String reason)
    {
        this.reason = reason;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Integer getCurrentLevel()
    {
        return currentLevel;
    }

    public void setCurrentLevel(Integer currentLevel)
    {
        this.currentLevel = currentLevel;
    }

    public Long getL1ApproverId()
    {
        return l1ApproverId;
    }

    public void setL1ApproverId(Long l1ApproverId)
    {
        this.l1ApproverId = l1ApproverId;
    }

    public Long getL2ApproverId()
    {
        return l2ApproverId;
    }

    public void setL2ApproverId(Long l2ApproverId)
    {
        this.l2ApproverId = l2ApproverId;
    }

    public Integer getVersion()
    {
        return version;
    }

    public void setVersion(Integer version)
    {
        this.version = version;
    }

    public Date getLastActionTime()
    {
        return lastActionTime;
    }

    public void setLastActionTime(Date lastActionTime)
    {
        this.lastActionTime = lastActionTime;
    }

    public String getExtJson()
    {
        return extJson;
    }

    public void setExtJson(String extJson)
    {
        this.extJson = extJson;
    }

    public String getDelFlag()
    {
        return delFlag;
    }

    public void setDelFlag(String delFlag)
    {
        this.delFlag = delFlag;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("requestNo", getRequestNo())
            .append("applicantId", getApplicantId())
            .append("applicantDeptId", getApplicantDeptId())
            .append("leaveType", getLeaveType())
            .append("startTime", getStartTime())
            .append("endTime", getEndTime())
            .append("leaveDays", getLeaveDays())
            .append("reason", getReason())
            .append("status", getStatus())
            .append("currentLevel", getCurrentLevel())
            .append("l1ApproverId", getL1ApproverId())
            .append("l2ApproverId", getL2ApproverId())
            .append("version", getVersion())
            .append("lastActionTime", getLastActionTime())
            .append("extJson", getExtJson())
            .append("delFlag", getDelFlag())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
