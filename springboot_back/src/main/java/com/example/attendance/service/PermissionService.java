package com.example.attendance.service;

public interface PermissionService {

    void requireAdmin();

    void requireAnyRole(String... roles);

    void requireClassManagePermission(Long classId);

    void requireClassViewPermission(Long classId);

    void requireStudentSelf(Long studentId);
}
