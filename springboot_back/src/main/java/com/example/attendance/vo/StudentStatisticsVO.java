package com.example.attendance.vo;

import java.math.BigDecimal;
import java.util.List;

public class StudentStatisticsVO {

    private Long studentId;
    private String username;
    private String realName;
    private String studentNo;
    private Integer totalCount;
    private Integer signedCount;
    private Integer pendingCount;
    private Integer timeoutUnsignedCount;
    private Integer normalCount;
    private Integer makeupCount;
    private BigDecimal attendanceRate;
    private List<StudentAttendanceDetailVO> details;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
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

    public List<StudentAttendanceDetailVO> getDetails() {
        return details;
    }

    public void setDetails(List<StudentAttendanceDetailVO> details) {
        this.details = details;
    }
}
