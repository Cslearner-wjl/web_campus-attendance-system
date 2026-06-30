package com.example.attendance.service.impl;

import com.example.attendance.dto.LoginRequest;
import com.example.attendance.entity.SysUser;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.mapper.SysUserMapper;
import com.example.attendance.service.AuthService;
import com.example.attendance.utils.JwtUtil;
import com.example.attendance.utils.LoginUser;
import com.example.attendance.utils.LoginUserContext;
import com.example.attendance.utils.PasswordUtil;
import com.example.attendance.vo.CurrentUserVO;
import com.example.attendance.vo.LoginVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(SysUserMapper sysUserMapper, JwtUtil jwtUtil) {
        this.sysUserMapper = sysUserMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    @Transactional
    public LoginVO login(LoginRequest request) {
        SysUser user = sysUserMapper.selectByUsernameWithRole(request.getUsername());
        if (user == null || !PasswordUtil.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(400, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(403, "账号已被禁用");
        }

        sysUserMapper.updateLastLoginTime(user.getId());
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRealName(), user.getRoleCode());
        String token = jwtUtil.generateToken(loginUser);

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoleCode(user.getRoleCode());
        vo.setRoleName(user.getRoleName());
        return vo;
    }

    @Override
    public CurrentUserVO currentUser() {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        CurrentUserVO vo = new CurrentUserVO();
        vo.setUserId(loginUser.getUserId());
        vo.setUsername(loginUser.getUsername());
        vo.setRealName(loginUser.getRealName());
        vo.setRoleCode(loginUser.getRoleCode());
        return vo;
    }

    @Override
    public void logout() {
        LoginUserContext.requireLoginUser();
    }
}
