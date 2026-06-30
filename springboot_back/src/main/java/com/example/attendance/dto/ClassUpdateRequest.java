package com.example.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ClassUpdateRequest {

    @NotBlank(message = "不能为空")
    @Size(max = 100, message = "长度不能超过100")
    private String className;

    @NotBlank(message = "不能为空")
    @Size(max = 50, message = "长度不能超过50")
    private String classCode;

    @NotNull(message = "不能为空")
    private Long teacherId;

    @Size(max = 255, message = "长度不能超过255")
    private String description;

    private Integer status = 1;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
