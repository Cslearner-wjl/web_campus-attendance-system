package com.example.attendance.service.impl;

import com.example.attendance.entity.OperationLog;
import com.example.attendance.mapper.OperationLogMapper;
import com.example.attendance.service.OperationLogService;
import com.example.attendance.utils.LoginUser;
import com.example.attendance.utils.LoginUserContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    public OperationLogServiceImpl(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public void log(String module, String operationType, String content) {
        LoginUser loginUser = LoginUserContext.get();
        OperationLog log = new OperationLog();
        if (loginUser != null) {
            log.setOperatorId(loginUser.getUserId());
            log.setUsername(abbreviate(loginUser.getUsername(), 50));
            log.setRoleCode(abbreviate(loginUser.getRoleCode(), 32));
        }
        log.setOperationType(abbreviate(operationType, 50));
        log.setModule(abbreviate(module, 50));
        log.setContent(abbreviate(content, 1000));
        log.setSuccess(1);
        fillRequestInfo(log);
        operationLogMapper.insertLog(log);
    }

    private void fillRequestInfo(OperationLog log) {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            return;
        }
        HttpServletRequest request = servletAttributes.getRequest();
        log.setRequestMethod(abbreviate(request.getMethod(), 10));
        log.setRequestUri(abbreviate(request.getRequestURI(), 255));
        log.setRequestIp(abbreviate(resolveClientIp(request), 45));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwardedFor)) {
            return forwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(realIp)) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private String abbreviate(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() <= maxLength) {
            return trimmed;
        }
        return trimmed.substring(0, maxLength);
    }
}
