package com.example.attendance.service.impl;

import com.example.attendance.dto.UserCreateRequest;
import com.example.attendance.dto.UserQuery;
import com.example.attendance.dto.UserStatusRequest;
import com.example.attendance.dto.UserUpdateRequest;
import com.example.attendance.entity.SysRole;
import com.example.attendance.entity.SysUser;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.mapper.SysRoleMapper;
import com.example.attendance.mapper.SysUserMapper;
import com.example.attendance.service.OperationLogService;
import com.example.attendance.service.UserService;
import com.example.attendance.utils.LoginUserContext;
import com.example.attendance.vo.PageResult;
import com.example.attendance.vo.UserVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final String STUDENT = "STUDENT";
    private static final String MODULE = "用户管理";

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final OperationLogService operationLogService;

    public UserServiceImpl(SysUserMapper sysUserMapper,
                           SysRoleMapper sysRoleMapper,
                           OperationLogService operationLogService) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    public PageResult<UserVO> listUsers(UserQuery query) {
        int pageNum = safePageNum(query);
        int pageSize = safePageSize(query);
        long total = sysUserMapper.countPage(query);
        List<UserVO> list = sysUserMapper.selectPage(query, (pageNum - 1) * pageSize, pageSize);
        return PageResult.of(total, pageNum, pageSize, list);
    }

    @Override
    public UserVO getUser(Long id) {
        SysUser user = requireUser(id);
        return toVO(user);
    }

    @Override
    @Transactional
    public UserVO createUser(UserCreateRequest request) {
        SysRole role = validateUserRequest(null, request.getUsername(), request.getStudentNo(), request.getRoleId(), request.getStatus());
        SysUser user = new SysUser();
        user.setUsername(trimToNull(request.getUsername()));
        user.setPassword(request.getPassword());
        user.setRealName(trimToNull(request.getRealName()));
        user.setRoleId(request.getRoleId());
        user.setStudentNo(STUDENT.equals(role.getRoleCode()) ? trimToNull(request.getStudentNo()) : null);
        user.setPhone(trimToNull(request.getPhone()));
        user.setEmail(trimToNull(request.getEmail()));
        user.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        sysUserMapper.insertUser(user);
        operationLogService.log(MODULE, "CREATE_USER", "新增用户，userId=" + user.getId()
                + ", username=" + user.getUsername() + ", roleCode=" + role.getRoleCode());
        return getUser(user.getId());
    }

    @Override
    @Transactional
    public UserVO updateUser(Long id, UserUpdateRequest request) {
        SysUser existing = requireUser(id);
        SysRole role = validateUserRequest(id, request.getUsername(), request.getStudentNo(), request.getRoleId(), request.getStatus());
        SysUser user = new SysUser();
        user.setId(id);
        user.setUsername(trimToNull(request.getUsername()));
        user.setPassword(trimToNull(request.getPassword()));
        user.setRealName(trimToNull(request.getRealName()));
        user.setRoleId(request.getRoleId());
        user.setStudentNo(STUDENT.equals(role.getRoleCode()) ? trimToNull(request.getStudentNo()) : null);
        user.setPhone(trimToNull(request.getPhone()));
        user.setEmail(trimToNull(request.getEmail()));
        user.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        sysUserMapper.updateUser(user);
        operationLogService.log(MODULE, "UPDATE_USER", "编辑用户，userId=" + id
                + ", oldUsername=" + existing.getUsername() + ", username=" + user.getUsername()
                + ", roleCode=" + role.getRoleCode());
        return getUser(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, UserStatusRequest request) {
        SysUser existing = requireUser(id);
        validateStatus(request.getStatus());
        if (LoginUserContext.requireUserId().equals(id) && request.getStatus() == 0) {
            throw new BusinessException(400, "不能禁用当前登录账号");
        }
        sysUserMapper.updateStatus(id, request.getStatus());
        operationLogService.log(MODULE, "UPDATE_USER_STATUS", "更新用户状态，userId=" + id
                + ", username=" + existing.getUsername() + ", status=" + request.getStatus());
    }

    private SysRole validateUserRequest(Long excludeId, String username, String studentNo, Long roleId, Integer status) {
        if (!StringUtils.hasText(username)) {
            throw new BusinessException(400, "用户名不能为空");
        }
        validateStatus(status == null ? 1 : status);
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException(400, "角色不存在");
        }
        if (sysUserMapper.countByUsername(trimToNull(username), excludeId) > 0) {
            throw new BusinessException(400, "用户名已存在");
        }
        if (STUDENT.equals(role.getRoleCode()) && !StringUtils.hasText(studentNo)) {
            throw new BusinessException(400, "学生账号必须填写学号");
        }
        String normalizedStudentNo = trimToNull(studentNo);
        if (StringUtils.hasText(normalizedStudentNo)
                && sysUserMapper.countByStudentNo(normalizedStudentNo, excludeId) > 0) {
            throw new BusinessException(400, "学号已存在");
        }
        return role;
    }

    private void validateStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(400, "状态只能为0或1");
        }
    }

    private SysUser requireUser(Long id) {
        if (id == null) {
            throw new BusinessException(400, "用户ID不能为空");
        }
        SysUser user = sysUserMapper.selectByIdWithRole(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        return user;
    }

    private UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setRoleId(user.getRoleId());
        vo.setRoleCode(user.getRoleCode());
        vo.setRoleName(user.getRoleName());
        vo.setStudentNo(user.getStudentNo());
        vo.setPhone(user.getPhone());
        vo.setEmail(user.getEmail());
        vo.setStatus(user.getStatus());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());
        vo.setUpdateTime(user.getUpdateTime());
        return vo;
    }

    private int safePageNum(UserQuery query) {
        Integer pageNum = query == null ? null : query.getPageNum();
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    private int safePageSize(UserQuery query) {
        Integer pageSize = query == null ? null : query.getPageSize();
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
