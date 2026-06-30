package com.example.attendance.entity;

import java.time.LocalDateTime;

public class MakeupApplication {

    private Long id;
    private Long recordId;
    private Long taskId;
    private Long studentId;
    private String applicationReason;
    private String proofUrl;
    private String auditStatus;
    private Long teacherAuditorId;
    private LocalDateTime teacherAuditTime;
    private String teacherAuditRemark;
    private Long adminAuditorId;
    private LocalDateTime adminAuditTime;
    private String adminAuditRemark;
    private String rejectReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getApplicationReason() {
        return applicationReason;
    }

    public void setApplicationReason(String applicationReason) {
        this.applicationReason = applicationReason;
    }

    public String getProofUrl() {
        return proofUrl;
    }

    public void setProofUrl(String proofUrl) {
        this.proofUrl = proofUrl;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public Long getTeacherAuditorId() {
        return teacherAuditorId;
    }

    public void setTeacherAuditorId(Long teacherAuditorId) {
        this.teacherAuditorId = teacherAuditorId;
    }

    public LocalDateTime getTeacherAuditTime() {
        return teacherAuditTime;
    }

    public void setTeacherAuditTime(LocalDateTime teacherAuditTime) {
        this.teacherAuditTime = teacherAuditTime;
    }

    public String getTeacherAuditRemark() {
        return teacherAuditRemark;
    }

    public void setTeacherAuditRemark(String teacherAuditRemark) {
        this.teacherAuditRemark = teacherAuditRemark;
    }

    public Long getAdminAuditorId() {
        return adminAuditorId;
    }

    public void setAdminAuditorId(Long adminAuditorId) {
        this.adminAuditorId = adminAuditorId;
    }

    public LocalDateTime getAdminAuditTime() {
        return adminAuditTime;
    }

    public void setAdminAuditTime(LocalDateTime adminAuditTime) {
        this.adminAuditTime = adminAuditTime;
    }

    public String getAdminAuditRemark() {
        return adminAuditRemark;
    }

    public void setAdminAuditRemark(String adminAuditRemark) {
        this.adminAuditRemark = adminAuditRemark;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
