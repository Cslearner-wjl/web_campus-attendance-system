package com.example.attendance.vo;

import java.math.BigDecimal;

public class TaskStatisticsVO {

    private Long taskId;
    private String taskTitle;
    private Long classId;
    private String className;
    private Integer totalCount;
    private Integer signedCount;
    private Integer pendingCount;
    private Integer timeoutUnsignedCount;
    private Integer normalCount;
    private Integer makeupCount;
    private BigDecimal attendanceRate;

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

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getSignedCount() {
        return signedCount;
    }

    public void setSignedCount(Integer signedCount) {
        this.signedCount = signedCount;
    }

    public Integer getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(Integer pendingCount) {
        this.pendingCount = pendingCount;
    }

    public Integer getTimeoutUnsignedCount() {
        return timeoutUnsignedCount;
    }

    public void setTimeoutUnsignedCount(Integer timeoutUnsignedCount) {
        this.timeoutUnsignedCount = timeoutUnsignedCount;
    }

    public Integer getNormalCount() {
        return normalCount;
    }

    public void setNormalCount(Integer normalCount) {
        this.normalCount = normalCount;
    }

    public Integer getMakeupCount() {
        return makeupCount;
    }

    public void setMakeupCount(Integer makeupCount) {
        this.makeupCount = makeupCount;
    }

    public BigDecimal getAttendanceRate() {
        return attendanceRate;
    }

    public void setAttendanceRate(BigDecimal attendanceRate) {
        this.attendanceRate = attendanceRate;
    }
}
