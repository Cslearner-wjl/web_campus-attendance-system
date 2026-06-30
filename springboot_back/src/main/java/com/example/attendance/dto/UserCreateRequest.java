package com.example.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UserCreateRequest {

    @NotBlank(message = "不能为空")
    @Size(max = 50, message = "长度不能超过50")
    private String username;

    @NotBlank(message = "不能为空")
    @Size(max = 100, message = "长度不能超过100")
    private String password;

    @NotBlank(message = "不能为空")
    @Size(max = 50, message = "长度不能超过50")
    private String realName;

    @NotNull(message = "不能为空")
    private Long roleId;

    @Size(max = 32, message = "长度不能超过32")
    private String studentNo;

    @Size(max = 20, message = "长度不能超过20")
    private String phone;

    @Size(max = 100, message = "长度不能超过100")
    private String email;

    private Integer status = 1;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
