package com.example.attendance.dto;

public class MakeupApplicationQuery extends PageQuery {

    private Long taskId;
    private Long classId;
    private Long studentId;
    private String auditStatus;
    private String studentKeyword;
    private String taskTitle;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(String auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getStudentKeyword() {
        return studentKeyword;
    }

    public void setStudentKeyword(String studentKeyword) {
        this.studentKeyword = studentKeyword;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }
}
