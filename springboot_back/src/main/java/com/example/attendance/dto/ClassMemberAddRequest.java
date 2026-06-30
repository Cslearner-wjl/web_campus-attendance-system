package com.example.attendance.dto;

import jakarta.validation.constraints.NotNull;

public class ClassMemberAddRequest {

    @NotNull(message = "不能为空")
    private Long studentId;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }
}
