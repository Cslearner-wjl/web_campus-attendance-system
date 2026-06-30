package com.example.attendance.config;

import com.example.attendance.entity.SysUser;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.mapper.SysUserMapper;
import com.example.attendance.utils.JwtUtil;
import com.example.attendance.utils.LoginUser;
import com.example.attendance.utils.LoginUserContext;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtProperties jwtProperties;
    private final JwtUtil jwtUtil;
    private final SysUserMapper sysUserMapper;

    public JwtInterceptor(JwtProperties jwtProperties, JwtUtil jwtUtil, SysUserMapper sysUserMapper) {
        this.jwtProperties = jwtProperties;
        this.jwtUtil = jwtUtil;
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String authorization = request.getHeader(jwtProperties.getHeader());
        if (!StringUtils.hasText(authorization)) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        String prefix = jwtProperties.getTokenPrefix() + " ";
        if (!authorization.startsWith(prefix)) {
            throw new BusinessException(401, "token格式错误");
        }
        String token = authorization.substring(prefix.length()).trim();
        try {
            LoginUser loginUser = jwtUtil.parseToken(token);
            SysUser user = sysUserMapper.selectByIdWithRole(loginUser.getUserId());
            if (user == null) {
                throw new BusinessException(401, "账号不存在，请重新登录");
            }
            if (user.getStatus() == null || user.getStatus() != 1) {
                throw new BusinessException(403, "账号已被禁用");
            }
            LoginUserContext.set(new LoginUser(user.getId(), user.getUsername(), user.getRealName(), user.getRoleCode()));
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BusinessException(401, "token无效或已过期");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUserContext.clear();
    }
}
