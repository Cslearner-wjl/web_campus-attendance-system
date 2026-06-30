package com.example.attendance.utils;

import com.example.attendance.exception.BusinessException;

public final class LoginUserContext {

    private static final ThreadLocal<LoginUser> LOGIN_USER = new ThreadLocal<>();

    private LoginUserContext() {
    }

    public static void set(LoginUser loginUser) {
        LOGIN_USER.set(loginUser);
    }

    public static LoginUser get() {
        return LOGIN_USER.get();
    }

    public static LoginUser requireLoginUser() {
        LoginUser loginUser = get();
        if (loginUser == null) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        return loginUser;
    }

    public static Long requireUserId() {
        return requireLoginUser().getUserId();
    }

    public static void clear() {
        LOGIN_USER.remove();
    }
}
