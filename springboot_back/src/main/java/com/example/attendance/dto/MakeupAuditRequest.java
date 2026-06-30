package com.example.attendance.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MakeupAuditRequest {

    @NotNull(message = "不能为空")
    private Boolean approved;

    @Size(max = 255, message = "长度不能超过255")
    private String auditRemark;

    @Size(max = 255, message = "长度不能超过255")
    private String rejectReason;

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public String getAuditRemark() {
        return auditRemark;
    }

    public void setAuditRemark(String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }
}
