package com.example.attendance.service;

import com.example.attendance.dto.LoginRequest;
import com.example.attendance.vo.CurrentUserVO;
import com.example.attendance.vo.LoginVO;

public interface AuthService {

    LoginVO login(LoginRequest request);

    CurrentUserVO currentUser();

    void logout();
}
