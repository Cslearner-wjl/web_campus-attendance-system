package com.example.attendance.vo;

import java.math.BigDecimal;

public class ClassStatisticsVO {

    private Long classId;
    private String className;
    private String classCode;
    private Long teacherId;
    private String teacherName;
    private Integer taskCount;
    private Integer totalCount;
    private Integer signedCount;
    private Integer pendingCount;
    private Integer timeoutUnsignedCount;
    private Integer normalCount;
    private Integer makeupCount;
    private BigDecimal attendanceRate;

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

    public String getClassCode() {
        return classCode;
    }

    public void setClassCode(String classCode) {
        this.classCode = classCode;
    }

    public Long getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public Integer getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(Integer taskCount) {
        this.taskCount = taskCount;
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
