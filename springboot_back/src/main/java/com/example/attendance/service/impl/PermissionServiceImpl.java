package com.example.attendance.service.impl;

import com.example.attendance.entity.ClassInfo;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.mapper.ClassInfoMapper;
import com.example.attendance.service.PermissionService;
import com.example.attendance.utils.LoginUser;
import com.example.attendance.utils.LoginUserContext;
import com.example.attendance.utils.RoleCheck;
import org.springframework.stereotype.Service;

@Service
public class PermissionServiceImpl implements PermissionService {

    private static final String ADMIN = "ADMIN";
    private static final String TEACHER = "TEACHER";
    private static final String STUDENT = "STUDENT";

    private final ClassInfoMapper classInfoMapper;

    public PermissionServiceImpl(ClassInfoMapper classInfoMapper) {
        this.classInfoMapper = classInfoMapper;
    }

    @Override
    public void requireAdmin() {
        requireAnyRole(ADMIN);
    }

    @Override
    public void requireAnyRole(String... roles) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), roles);
    }

    @Override
    public void requireClassManagePermission(Long classId) {
        ClassInfo classInfo = requireExistingClass(classId);
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        String roleCode = loginUser.getRoleCode();
        if (ADMIN.equals(roleCode)) {
            return;
        }
        if (TEACHER.equals(roleCode)
                && classInfoMapper.countByTeacherIdAndClassId(loginUser.getUserId(), classInfo.getId()) > 0) {
            return;
        }
        throw new BusinessException(403, "无权限管理该班级");
    }

    @Override
    public void requireClassViewPermission(Long classId) {
        ClassInfo classInfo = requireExistingClass(classId);
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        String roleCode = loginUser.getRoleCode();
        if (ADMIN.equals(roleCode)) {
            return;
        }
        if (TEACHER.equals(roleCode)
                && classInfoMapper.countByTeacherIdAndClassId(loginUser.getUserId(), classInfo.getId()) > 0) {
            return;
        }
        if (STUDENT.equals(roleCode)
                && classInfoMapper.countActiveMember(classInfo.getId(), loginUser.getUserId()) > 0) {
            return;
        }
        throw new BusinessException(403, "无权限查看该班级");
    }

    @Override
    public void requireStudentSelf(Long studentId) {
        if (studentId == null) {
            throw new BusinessException(400, "学生ID不能为空");
        }
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        if (!STUDENT.equals(loginUser.getRoleCode())) {
            throw new BusinessException(403, "该接口仅学生可访问");
        }
        if (!studentId.equals(loginUser.getUserId())) {
            throw new BusinessException(403, "学生只能访问自己的数据");
        }
    }

    private ClassInfo requireExistingClass(Long classId) {
        if (classId == null) {
            throw new BusinessException(400, "班级ID不能为空");
        }
        ClassInfo classInfo = classInfoMapper.selectById(classId);
        if (classInfo == null) {
            throw new BusinessException(404, "班级不存在");
        }
        return classInfo;
    }
}
