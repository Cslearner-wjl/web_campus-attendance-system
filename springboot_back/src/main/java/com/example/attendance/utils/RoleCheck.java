package com.example.attendance.utils;

import com.example.attendance.exception.BusinessException;

import java.util.Arrays;

public final class RoleCheck {

    private RoleCheck() {
    }

    public static boolean hasAnyRole(String currentRole, String... requiredRoles) {
        if (currentRole == null || requiredRoles == null || requiredRoles.length == 0) {
            return false;
        }
        return Arrays.asList(requiredRoles).contains(currentRole);
    }

    public static void requireAnyRole(String currentRole, String... requiredRoles) {
        if (!hasAnyRole(currentRole, requiredRoles)) {
            throw new BusinessException(403, "无权限访问该资源");
        }
    }
}
