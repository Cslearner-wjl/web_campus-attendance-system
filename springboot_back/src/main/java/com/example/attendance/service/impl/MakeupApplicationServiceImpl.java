package com.example.attendance.service.impl;

import com.example.attendance.dto.MakeupApplicationCreateRequest;
import com.example.attendance.dto.MakeupApplicationQuery;
import com.example.attendance.dto.MakeupAuditRequest;
import com.example.attendance.entity.AttendanceTask;
import com.example.attendance.entity.MakeupApplication;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.mapper.AttendanceRecordMapper;
import com.example.attendance.mapper.AttendanceTaskMapper;
import com.example.attendance.mapper.ClassInfoMapper;
import com.example.attendance.mapper.MakeupApplicationMapper;
import com.example.attendance.service.MakeupApplicationService;
import com.example.attendance.service.OperationLogService;
import com.example.attendance.utils.LoginUser;
import com.example.attendance.utils.LoginUserContext;
import com.example.attendance.utils.RoleCheck;
import com.example.attendance.vo.AttendanceRecordVO;
import com.example.attendance.vo.MakeupApplicationVO;
import com.example.attendance.vo.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Service
public class MakeupApplicationServiceImpl implements MakeupApplicationService {

    private static final String ADMIN = "ADMIN";
    private static final String TEACHER = "TEACHER";
    private static final String STUDENT = "STUDENT";
    private static final String NORMAL = "NORMAL";
    private static final String TIMEOUT_UNSIGNED = "TIMEOUT_UNSIGNED";
    private static final String TEACHER_PENDING = "TEACHER_PENDING";
    private static final String ADMIN_PENDING = "ADMIN_PENDING";
    private static final String MODULE = "补签管理";
    private static final Set<String> AUDIT_STATUSES = Set.of(
            "TEACHER_PENDING",
            "TEACHER_APPROVED",
            "TEACHER_REJECTED",
            "ADMIN_PENDING",
            "ADMIN_APPROVED",
            "ADMIN_REJECTED"
    );

    private final MakeupApplicationMapper makeupApplicationMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final AttendanceTaskMapper attendanceTaskMapper;
    private final ClassInfoMapper classInfoMapper;
    private final OperationLogService operationLogService;

    public MakeupApplicationServiceImpl(MakeupApplicationMapper makeupApplicationMapper,
                                        AttendanceRecordMapper attendanceRecordMapper,
                                        AttendanceTaskMapper attendanceTaskMapper,
                                        ClassInfoMapper classInfoMapper,
                                        OperationLogService operationLogService) {
        this.makeupApplicationMapper = makeupApplicationMapper;
        this.attendanceRecordMapper = attendanceRecordMapper;
        this.attendanceTaskMapper = attendanceTaskMapper;
        this.classInfoMapper = classInfoMapper;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public MakeupApplicationVO submitApplication(MakeupApplicationCreateRequest request) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), STUDENT);
        AttendanceRecordVO record = requireRecord(request.getRecordId());
        if (!loginUser.getUserId().equals(record.getStudentId())) {
            throw new BusinessException(403, "学生只能为自己的考勤记录提交补签");
        }
        if (!TIMEOUT_UNSIGNED.equals(record.getStatus())) {
            throw new BusinessException(400, "只有超时未签到记录可以申请补签");
        }
        AttendanceTask task = requireTask(record.getTaskId());
        if (!NORMAL.equals(task.getStatus())) {
            throw new BusinessException(400, "已取消任务不能提交补签");
        }
        if (makeupApplicationMapper.countByRecordIdAndStudentId(record.getId(), loginUser.getUserId()) > 0) {
            throw new BusinessException(400, "该考勤记录已提交过补签申请");
        }

        MakeupApplication application = new MakeupApplication();
        application.setRecordId(record.getId());
        application.setTaskId(record.getTaskId());
        application.setStudentId(loginUser.getUserId());
        application.setApplicationReason(requireText(request.getApplicationReason(), "补签原因不能为空", 500));
        application.setProofUrl(trimAndLimit(request.getProofUrl(), 255));
        makeupApplicationMapper.insertApplication(application);
        operationLogService.log(MODULE, "SUBMIT_MAKEUP", "提交补签申请，applicationId=" + application.getId()
                + ", recordId=" + record.getId() + ", taskId=" + record.getTaskId());
        return requireApplicationVO(application.getId());
    }

    @Override
    public PageResult<MakeupApplicationVO> listApplications(MakeupApplicationQuery query) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        validateQuery(query);
        int pageNum = safePageNum(query);
        int pageSize = safePageSize(query);
        long total = makeupApplicationMapper.countPage(query, loginUser.getUserId(), loginUser.getRoleCode());
        List<MakeupApplicationVO> list = makeupApplicationMapper.selectPage(
                query,
                loginUser.getUserId(),
                loginUser.getRoleCode(),
                (pageNum - 1) * pageSize,
                pageSize
        );
        return PageResult.of(total, pageNum, pageSize, list);
    }

    @Override
    public MakeupApplicationVO getApplication(Long id) {
        MakeupApplicationVO application = requireApplicationVO(id);
        requireApplicationViewPermission(application);
        return application;
    }

    @Override
    @Transactional
    public MakeupApplicationVO teacherAudit(Long id, MakeupAuditRequest request) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), TEACHER);
        MakeupApplicationVO application = requireApplicationVO(id);
        requireTeacherManagePermission(application.getClassId());
        if (!TEACHER_PENDING.equals(application.getAuditStatus())) {
            throw new BusinessException(400, "只有考勤管理员待审的申请可以初审");
        }

        String remark = trimAndLimit(request.getAuditRemark(), 255);
        if (Boolean.TRUE.equals(request.getApproved())) {
            int updated = makeupApplicationMapper.approveByTeacher(id, loginUser.getUserId(), remark);
            ensureUpdated(updated, "补签申请状态已变化，请刷新后重试");
            operationLogService.log(MODULE, "TEACHER_APPROVE_MAKEUP", "初审通过补签申请，applicationId=" + id);
        } else {
            String rejectReason = resolveRejectReason(request);
            int updated = makeupApplicationMapper.rejectByTeacher(id, loginUser.getUserId(), remark, rejectReason);
            ensureUpdated(updated, "补签申请状态已变化，请刷新后重试");
            operationLogService.log(MODULE, "TEACHER_REJECT_MAKEUP", "初审驳回补签申请，applicationId=" + id);
        }
        return requireApplicationVO(id);
    }

    @Override
    @Transactional
    public MakeupApplicationVO adminAudit(Long id, MakeupAuditRequest request) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), ADMIN);
        MakeupApplicationVO application = requireApplicationVO(id);
        if (!ADMIN_PENDING.equals(application.getAuditStatus())) {
            throw new BusinessException(400, "只有系统管理员待复核的申请可以复核");
        }

        String remark = trimAndLimit(request.getAuditRemark(), 255);
        if (Boolean.TRUE.equals(request.getApproved())) {
            int applicationUpdated = makeupApplicationMapper.approveByAdmin(id, loginUser.getUserId(), remark);
            ensureUpdated(applicationUpdated, "补签申请状态已变化，请刷新后重试");
            int recordUpdated = attendanceRecordMapper.approveMakeupRecord(application.getRecordId());
            ensureUpdated(recordUpdated, "考勤记录状态不允许补签通过");
            operationLogService.log(MODULE, "ADMIN_APPROVE_MAKEUP", "复核通过补签申请，applicationId=" + id
                    + ", recordId=" + application.getRecordId());
        } else {
            String rejectReason = resolveRejectReason(request);
            int updated = makeupApplicationMapper.rejectByAdmin(id, loginUser.getUserId(), remark, rejectReason);
            ensureUpdated(updated, "补签申请状态已变化，请刷新后重试");
            operationLogService.log(MODULE, "ADMIN_REJECT_MAKEUP", "复核驳回补签申请，applicationId=" + id);
        }
        return requireApplicationVO(id);
    }

    private AttendanceRecordVO requireRecord(Long recordId) {
        if (recordId == null) {
            throw new BusinessException(400, "考勤记录ID不能为空");
        }
        AttendanceRecordVO record = attendanceRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException(404, "考勤记录不存在");
        }
        return record;
    }

    private AttendanceTask requireTask(Long taskId) {
        AttendanceTask task = attendanceTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(404, "考勤任务不存在");
        }
        return task;
    }

    private MakeupApplicationVO requireApplicationVO(Long id) {
        if (id == null) {
            throw new BusinessException(400, "补签申请ID不能为空");
        }
        MakeupApplicationVO application = makeupApplicationMapper.selectById(id);
        if (application == null) {
            throw new BusinessException(404, "补签申请不存在");
        }
        return application;
    }

    private void requireApplicationViewPermission(MakeupApplicationVO application) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        if (ADMIN.equals(loginUser.getRoleCode())) {
            return;
        }
        if (TEACHER.equals(loginUser.getRoleCode())) {
            requireTeacherManagePermission(application.getClassId());
            return;
        }
        if (STUDENT.equals(loginUser.getRoleCode()) && loginUser.getUserId().equals(application.getStudentId())) {
            return;
        }
        throw new BusinessException(403, "无权限访问该补签申请");
    }

    private void requireTeacherManagePermission(Long classId) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        if (classInfoMapper.countByTeacherIdAndClassId(loginUser.getUserId(), classId) == 0) {
            throw new BusinessException(403, "考勤管理员只能审核自己负责班级的补签申请");
        }
    }

    private void validateQuery(MakeupApplicationQuery query) {
        if (query == null || !StringUtils.hasText(query.getAuditStatus())) {
            return;
        }
        if (!AUDIT_STATUSES.contains(query.getAuditStatus().trim())) {
            throw new BusinessException(400, "补签审核状态不合法");
        }
        query.setAuditStatus(query.getAuditStatus().trim());
    }

    private String resolveRejectReason(MakeupAuditRequest request) {
        String rejectReason = trimAndLimit(request.getRejectReason(), 255);
        if (!StringUtils.hasText(rejectReason)) {
            rejectReason = trimAndLimit(request.getAuditRemark(), 255);
        }
        if (!StringUtils.hasText(rejectReason)) {
            throw new BusinessException(400, "驳回时必须填写驳回原因");
        }
        return rejectReason;
    }

    private String requireText(String value, String message, int maxLength) {
        String result = trimAndLimit(value, maxLength);
        if (!StringUtils.hasText(result)) {
            throw new BusinessException(400, message);
        }
        return result;
    }

    private String trimAndLimit(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() <= maxLength) {
            return trimmed;
        }
        return trimmed.substring(0, maxLength);
    }

    private int safePageNum(MakeupApplicationQuery query) {
        Integer pageNum = query == null ? null : query.getPageNum();
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    private int safePageSize(MakeupApplicationQuery query) {
        Integer pageSize = query == null ? null : query.getPageSize();
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
    }

    private void ensureUpdated(int updated, String message) {
        if (updated != 1) {
            throw new BusinessException(400, message);
        }
    }

}
