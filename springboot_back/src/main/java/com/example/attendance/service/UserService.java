package com.example.attendance.service;

import com.example.attendance.dto.UserCreateRequest;
import com.example.attendance.dto.UserQuery;
import com.example.attendance.dto.UserStatusRequest;
import com.example.attendance.dto.UserUpdateRequest;
import com.example.attendance.vo.PageResult;
import com.example.attendance.vo.UserVO;

public interface UserService {

    PageResult<UserVO> listUsers(UserQuery query);

    UserVO getUser(Long id);

    UserVO createUser(UserCreateRequest request);

    UserVO updateUser(Long id, UserUpdateRequest request);

    void updateStatus(Long id, UserStatusRequest request);
}
