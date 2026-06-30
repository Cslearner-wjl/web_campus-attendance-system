package com.example.attendance.vo;

import java.time.LocalDateTime;

public class MakeupApplicationVO {

    private Long id;
    private Long recordId;
    private Long taskId;
    private String taskTitle;
    private Long classId;
    private String className;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String taskStatus;
    private Long studentId;
    private String studentUsername;
    private String studentName;
    private String studentNo;
    private String recordStatus;
    private String signType;
    private LocalDateTime signTime;
    private String applicationReason;
    private String proofUrl;
    private String auditStatus;
    private Long teacherAuditorId;
    private String teacherAuditorName;
    private LocalDateTime teacherAuditTime;
    private String teacherAuditRemark;
    private Long adminAuditorId;
    private String adminAuditorName;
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

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getTaskStatus() {
        return taskStatus;
    }

    public void setTaskStatus(String taskStatus) {
        this.taskStatus = taskStatus;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentUsername() {
        return studentUsername;
    }

    public void setStudentUsername(String studentUsername) {
        this.studentUsername = studentUsername;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(String recordStatus) {
        this.recordStatus = recordStatus;
    }

    public String getSignType() {
        return signType;
    }

    public void setSignType(String signType) {
        this.signType = signType;
    }

    public LocalDateTime getSignTime() {
        return signTime;
    }

    public void setSignTime(LocalDateTime signTime) {
        this.signTime = signTime;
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

    public String getTeacherAuditorName() {
        return teacherAuditorName;
    }

    public void setTeacherAuditorName(String teacherAuditorName) {
        this.teacherAuditorName = teacherAuditorName;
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

    public String getAdminAuditorName() {
        return adminAuditorName;
    }

    public void setAdminAuditorName(String adminAuditorName) {
        this.adminAuditorName = adminAuditorName;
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
