package com.example.attendance.service.impl;

import com.example.attendance.dto.ClassCreateRequest;
import com.example.attendance.dto.ClassMemberAddRequest;
import com.example.attendance.dto.ClassQuery;
import com.example.attendance.dto.ClassUpdateRequest;
import com.example.attendance.entity.ClassInfo;
import com.example.attendance.entity.SysUser;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.mapper.ClassInfoMapper;
import com.example.attendance.mapper.SysUserMapper;
import com.example.attendance.service.ClassService;
import com.example.attendance.service.OperationLogService;
import com.example.attendance.service.PermissionService;
import com.example.attendance.utils.LoginUser;
import com.example.attendance.utils.LoginUserContext;
import com.example.attendance.utils.RoleCheck;
import com.example.attendance.vo.ClassMemberVO;
import com.example.attendance.vo.ClassVO;
import com.example.attendance.vo.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ClassServiceImpl implements ClassService {

    private static final String ADMIN = "ADMIN";
    private static final String TEACHER = "TEACHER";
    private static final String STUDENT = "STUDENT";
    private static final String MODULE = "班级管理";

    private final ClassInfoMapper classInfoMapper;
    private final SysUserMapper sysUserMapper;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;

    public ClassServiceImpl(ClassInfoMapper classInfoMapper,
                            SysUserMapper sysUserMapper,
                            PermissionService permissionService,
                            OperationLogService operationLogService) {
        this.classInfoMapper = classInfoMapper;
        this.sysUserMapper = sysUserMapper;
        this.permissionService = permissionService;
        this.operationLogService = operationLogService;
    }

    @Override
    public PageResult<ClassVO> listClasses(ClassQuery query) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), ADMIN, TEACHER);
        int pageNum = safePageNum(query);
        int pageSize = safePageSize(query);
        long total = classInfoMapper.countPage(query, loginUser.getUserId(), loginUser.getRoleCode());
        List<ClassVO> list = classInfoMapper.selectPage(
                query,
                loginUser.getUserId(),
                loginUser.getRoleCode(),
                (pageNum - 1) * pageSize,
                pageSize
        );
        return PageResult.of(total, pageNum, pageSize, list);
    }

    @Override
    @Transactional
    public ClassVO createClass(ClassCreateRequest request) {
        validateClassRequest(null, request.getClassCode(), request.getTeacherId(), request.getStatus());
        ClassInfo classInfo = new ClassInfo();
        classInfo.setClassName(trimToNull(request.getClassName()));
        classInfo.setClassCode(trimToNull(request.getClassCode()));
        classInfo.setTeacherId(request.getTeacherId());
        classInfo.setDescription(trimToNull(request.getDescription()));
        classInfo.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        classInfoMapper.insertClass(classInfo);
        operationLogService.log(MODULE, "CREATE_CLASS", "新增班级，classId=" + classInfo.getId()
                + ", classCode=" + classInfo.getClassCode() + ", teacherId=" + classInfo.getTeacherId());
        return getClassVO(classInfo.getId());
    }

    @Override
    @Transactional
    public ClassVO updateClass(Long id, ClassUpdateRequest request) {
        ClassInfo existing = requireClass(id);
        validateClassRequest(id, request.getClassCode(), request.getTeacherId(), request.getStatus());
        ClassInfo classInfo = new ClassInfo();
        classInfo.setId(id);
        classInfo.setClassName(trimToNull(request.getClassName()));
        classInfo.setClassCode(trimToNull(request.getClassCode()));
        classInfo.setTeacherId(request.getTeacherId());
        classInfo.setDescription(trimToNull(request.getDescription()));
        classInfo.setStatus(request.getStatus() == null ? 1 : request.getStatus());
        classInfoMapper.updateClass(classInfo);
        operationLogService.log(MODULE, "UPDATE_CLASS", "编辑班级，classId=" + id
                + ", oldClassCode=" + existing.getClassCode() + ", classCode=" + classInfo.getClassCode()
                + ", teacherId=" + classInfo.getTeacherId());
        return getClassVO(id);
    }

    @Override
    @Transactional
    public void disableClass(Long id) {
        ClassInfo existing = requireClass(id);
        classInfoMapper.updateClassStatus(id, 0);
        operationLogService.log(MODULE, "DISABLE_CLASS", "停用班级，classId=" + id
                + ", classCode=" + existing.getClassCode());
    }

    @Override
    public List<ClassMemberVO> listMembers(Long classId) {
        permissionService.requireClassManagePermission(classId);
        return classInfoMapper.selectMembersByClassId(classId);
    }

    @Override
    @Transactional
    public void addMember(Long classId, ClassMemberAddRequest request) {
        ClassInfo classInfo = requireClass(classId);
        if (classInfo.getStatus() == null || classInfo.getStatus() != 1) {
            throw new BusinessException(400, "停用班级不能添加成员");
        }
        permissionService.requireClassManagePermission(classId);
        SysUser student = requireStudent(request.getStudentId());
        Integer memberStatus = classInfoMapper.selectMemberStatus(classId, student.getId());
        if (memberStatus == null) {
            classInfoMapper.insertMember(classId, student.getId());
            operationLogService.log(MODULE, "ADD_CLASS_MEMBER", "添加班级成员，classId=" + classId
                    + ", studentId=" + student.getId());
            return;
        }
        if (memberStatus == 1) {
            throw new BusinessException(400, "该学生已在班级中");
        }
        classInfoMapper.enableMember(classId, student.getId());
        operationLogService.log(MODULE, "ENABLE_CLASS_MEMBER", "恢复班级成员，classId=" + classId
                + ", studentId=" + student.getId());
    }

    @Override
    @Transactional
    public void removeMember(Long classId, Long studentId) {
        permissionService.requireClassManagePermission(classId);
        requireStudent(studentId);
        if (classInfoMapper.countActiveMember(classId, studentId) == 0) {
            throw new BusinessException(400, "该学生不在班级中");
        }
        classInfoMapper.disableMember(classId, studentId);
        operationLogService.log(MODULE, "REMOVE_CLASS_MEMBER", "移除班级成员，classId=" + classId
                + ", studentId=" + studentId);
    }

    private void validateClassRequest(Long excludeId, String classCode, Long teacherId, Integer status) {
        if (!StringUtils.hasText(classCode)) {
            throw new BusinessException(400, "班级编号不能为空");
        }
        validateStatus(status == null ? 1 : status);
        if (classInfoMapper.countByClassCode(trimToNull(classCode), excludeId) > 0) {
            throw new BusinessException(400, "班级编号已存在");
        }
        SysUser teacher = sysUserMapper.selectByIdWithRole(teacherId);
        if (teacher == null || !TEACHER.equals(teacher.getRoleCode())) {
            throw new BusinessException(400, "负责教师必须是考勤管理员账号");
        }
        if (teacher.getStatus() == null || teacher.getStatus() != 1) {
            throw new BusinessException(400, "负责教师账号已禁用");
        }
    }

    private SysUser requireStudent(Long studentId) {
        if (studentId == null) {
            throw new BusinessException(400, "学生ID不能为空");
        }
        SysUser student = sysUserMapper.selectByIdWithRole(studentId);
        if (student == null || !STUDENT.equals(student.getRoleCode())) {
            throw new BusinessException(400, "班级成员必须是学生账号");
        }
        if (student.getStatus() == null || student.getStatus() != 1) {
            throw new BusinessException(400, "学生账号已禁用");
        }
        return student;
    }

    private ClassInfo requireClass(Long id) {
        if (id == null) {
            throw new BusinessException(400, "班级ID不能为空");
        }
        ClassInfo classInfo = classInfoMapper.selectById(id);
        if (classInfo == null) {
            throw new BusinessException(404, "班级不存在");
        }
        return classInfo;
    }

    private ClassVO getClassVO(Long id) {
        ClassQuery query = new ClassQuery();
        query.setPageNum(1);
        query.setPageSize(1);
        List<ClassVO> list = classInfoMapper.selectPage(query, null, ADMIN, 0, 1000).stream()
                .filter(item -> id.equals(item.getId()))
                .toList();
        if (list.isEmpty()) {
            throw new BusinessException(404, "班级不存在");
        }
        return list.get(0);
    }

    private void validateStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(400, "状态只能为0或1");
        }
    }

    private int safePageNum(ClassQuery query) {
        Integer pageNum = query == null ? null : query.getPageNum();
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    private int safePageSize(ClassQuery query) {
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
