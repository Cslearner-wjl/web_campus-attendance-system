package com.example.attendance.service.impl;

import com.example.attendance.dto.AttendanceTaskCancelRequest;
import com.example.attendance.dto.AttendanceTaskCreateRequest;
import com.example.attendance.dto.AttendanceTaskQuery;
import com.example.attendance.dto.AttendanceTaskUpdateRequest;
import com.example.attendance.dto.SignRequest;
import com.example.attendance.entity.AttendanceTask;
import com.example.attendance.entity.ClassInfo;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.mapper.AttendanceRecordMapper;
import com.example.attendance.mapper.AttendanceTaskMapper;
import com.example.attendance.mapper.ClassInfoMapper;
import com.example.attendance.service.AttendanceTaskService;
import com.example.attendance.service.OperationLogService;
import com.example.attendance.service.PermissionService;
import com.example.attendance.utils.LoginUser;
import com.example.attendance.utils.LoginUserContext;
import com.example.attendance.utils.RoleCheck;
import com.example.attendance.vo.AttendanceRecordVO;
import com.example.attendance.vo.AttendanceTaskVO;
import com.example.attendance.vo.PageResult;
import com.example.attendance.vo.SettleResultVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttendanceTaskServiceImpl implements AttendanceTaskService {

    private static final String ADMIN = "ADMIN";
    private static final String TEACHER = "TEACHER";
    private static final String STUDENT = "STUDENT";
    private static final String NORMAL = "NORMAL";
    private static final String CANCELLED = "CANCELLED";
    private static final String PENDING = "PENDING";
    private static final String SIGNED = "SIGNED";
    private static final String TIMEOUT_UNSIGNED = "TIMEOUT_UNSIGNED";
    private static final String NOT_STARTED = "NOT_STARTED";
    private static final String IN_PROGRESS = "IN_PROGRESS";
    private static final String ENDED = "ENDED";
    private static final String MODULE = "考勤任务";

    private final AttendanceTaskMapper attendanceTaskMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final ClassInfoMapper classInfoMapper;
    private final PermissionService permissionService;
    private final OperationLogService operationLogService;

    public AttendanceTaskServiceImpl(AttendanceTaskMapper attendanceTaskMapper,
                                     AttendanceRecordMapper attendanceRecordMapper,
                                     ClassInfoMapper classInfoMapper,
                                     PermissionService permissionService,
                                     OperationLogService operationLogService) {
        this.attendanceTaskMapper = attendanceTaskMapper;
        this.attendanceRecordMapper = attendanceRecordMapper;
        this.classInfoMapper = classInfoMapper;
        this.permissionService = permissionService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public AttendanceTaskVO createTask(AttendanceTaskCreateRequest request) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), ADMIN, TEACHER);
        validateTimeRange(request.getStartTime(), request.getEndTime());

        ClassInfo classInfo = requireEnabledClass(request.getClassId());
        permissionService.requireClassManagePermission(classInfo.getId());
        List<Long> studentIds = attendanceTaskMapper.selectActiveStudentIdsByClassId(classInfo.getId());
        if (studentIds.isEmpty()) {
            throw new BusinessException(400, "班级中没有可生成考勤记录的学生");
        }

        AttendanceTask task = new AttendanceTask();
        task.setClassId(classInfo.getId());
        task.setTitle(trimToNull(request.getTitle()));
        task.setDescription(trimToNull(request.getDescription()));
        task.setStartTime(request.getStartTime());
        task.setEndTime(request.getEndTime());
        task.setCreatedBy(loginUser.getUserId());
        attendanceTaskMapper.insertTask(task);
        attendanceRecordMapper.batchInsertPendingRecords(task.getId(), studentIds);
        operationLogService.log(MODULE, "CREATE_TASK", "创建考勤任务，taskId=" + task.getId()
                + ", classId=" + task.getClassId() + ", recordCount=" + studentIds.size());
        return fillDisplayStatus(requireTaskVO(task.getId()));
    }

    @Override
    public PageResult<AttendanceTaskVO> listTasks(AttendanceTaskQuery query) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        int pageNum = safePageNum(query);
        int pageSize = safePageSize(query);
        long total = attendanceTaskMapper.countPage(query, loginUser.getUserId(), loginUser.getRoleCode());
        List<AttendanceTaskVO> list = attendanceTaskMapper.selectPage(
                query,
                loginUser.getUserId(),
                loginUser.getRoleCode(),
                (pageNum - 1) * pageSize,
                pageSize
        );
        list.forEach(this::fillDisplayStatus);
        return PageResult.of(total, pageNum, pageSize, list);
    }

    @Override
    public AttendanceTaskVO getTask(Long id) {
        AttendanceTask task = requireTask(id);
        requireTaskViewPermission(task);
        return fillDisplayStatus(requireTaskVO(task.getId()));
    }

    @Override
    @Transactional
    public AttendanceTaskVO updateTask(Long id, AttendanceTaskUpdateRequest request) {
        AttendanceTask task = requireTask(id);
        requireTaskManagePermission(task);
        validateTimeRange(request.getStartTime(), request.getEndTime());
        String displayStatus = computeDisplayStatus(task);
        if (!NORMAL.equals(task.getStatus()) || !NOT_STARTED.equals(displayStatus)) {
            throw new BusinessException(400, "只有未开始且未取消的任务可以修改");
        }
        task.setTitle(trimToNull(request.getTitle()));
        task.setDescription(trimToNull(request.getDescription()));
        task.setStartTime(request.getStartTime());
        task.setEndTime(request.getEndTime());
        attendanceTaskMapper.updateTask(task);
        operationLogService.log(MODULE, "UPDATE_TASK", "编辑考勤任务，taskId=" + task.getId()
                + ", classId=" + task.getClassId() + ", title=" + task.getTitle());
        return fillDisplayStatus(requireTaskVO(task.getId()));
    }

    @Override
    @Transactional
    public void cancelTask(Long id, AttendanceTaskCancelRequest request) {
        AttendanceTask task = requireTask(id);
        requireTaskManagePermission(task);
        if (CANCELLED.equals(task.getStatus())) {
            throw new BusinessException(400, "任务已取消");
        }
        String reason = request == null ? null : trimToNull(request.getCancelReason());
        attendanceTaskMapper.cancelTask(id, reason);
        operationLogService.log(MODULE, "CANCEL_TASK", "取消考勤任务，taskId=" + task.getId()
                + ", classId=" + task.getClassId() + ", reason=" + reason);
    }

    @Override
    public List<AttendanceRecordVO> listTaskRecords(Long taskId) {
        AttendanceTask task = requireTask(taskId);
        requireTaskViewPermission(task);
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        Long studentId = STUDENT.equals(loginUser.getRoleCode()) ? loginUser.getUserId() : null;
        return attendanceRecordMapper.selectByTaskId(task.getId(), studentId);
    }

    @Override
    @Transactional
    public AttendanceRecordVO signTask(Long taskId, SignRequest request, String signIp, String userAgent) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), STUDENT);
        AttendanceTask task = requireTask(taskId);
        if (!NORMAL.equals(task.getStatus())) {
            throw new BusinessException(400, "已取消任务不能签到");
        }
        AttendanceRecordVO record = attendanceRecordMapper.selectByTaskIdAndStudentId(task.getId(), loginUser.getUserId());
        if (record == null) {
            throw new BusinessException(403, "当前学生不属于该考勤任务");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(task.getStartTime())) {
            throw new BusinessException(400, "任务未开始");
        }
        if (now.isAfter(task.getEndTime())) {
            throw new BusinessException(400, "已超过签到时间");
        }
        if (SIGNED.equals(record.getStatus())) {
            throw new BusinessException(400, "不能重复签到");
        }
        if (TIMEOUT_UNSIGNED.equals(record.getStatus())) {
            throw new BusinessException(400, "超时未签到记录不能普通签到");
        }
        if (!PENDING.equals(record.getStatus())) {
            throw new BusinessException(400, "当前记录状态不允许签到");
        }

        String signLocation = request == null ? null : trimToNull(request.getSignLocation());
        String signDevice = request == null ? null : trimToNull(request.getSignDevice());
        if (!StringUtils.hasText(signDevice)) {
            signDevice = abbreviate(userAgent, 100);
        }
        int updated = attendanceRecordMapper.signPendingRecord(record.getId(), abbreviate(signIp, 45), signLocation, signDevice);
        if (updated != 1) {
            throw new BusinessException(400, "不能重复签到");
        }
        operationLogService.log(MODULE, "SIGN_TASK", "学生签到，taskId=" + task.getId()
                + ", recordId=" + record.getId() + ", studentId=" + loginUser.getUserId());
        return attendanceRecordMapper.selectById(record.getId());
    }

    @Override
    @Transactional
    public SettleResultVO settleTask(Long taskId) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), ADMIN, TEACHER);
        AttendanceTask task = requireTask(taskId);
        if (!NORMAL.equals(task.getStatus())) {
            throw new BusinessException(400, "已取消任务不能结算");
        }
        if (TEACHER.equals(loginUser.getRoleCode())) {
            permissionService.requireClassManagePermission(task.getClassId());
        }
        if (!LocalDateTime.now().isAfter(task.getEndTime())) {
            throw new BusinessException(400, "任务尚未结束，不能结算");
        }
        int settledCount = attendanceRecordMapper.settleTimeoutUnsigned(task.getId());
        operationLogService.log(MODULE, "SETTLE_TASK", "结算考勤任务，taskId=" + task.getId()
                + ", classId=" + task.getClassId() + ", settledCount=" + settledCount);
        return new SettleResultVO(task.getId(), settledCount);
    }

    private void requireTaskViewPermission(AttendanceTask task) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        String roleCode = loginUser.getRoleCode();
        if (ADMIN.equals(roleCode)) {
            return;
        }
        if (TEACHER.equals(roleCode)
                && classInfoMapper.countByTeacherIdAndClassId(loginUser.getUserId(), task.getClassId()) > 0) {
            return;
        }
        if (STUDENT.equals(roleCode)
                && attendanceRecordMapper.countByTaskIdAndStudentId(task.getId(), loginUser.getUserId()) > 0) {
            return;
        }
        throw new BusinessException(403, "无权限访问该考勤任务");
    }

    private void requireTaskManagePermission(AttendanceTask task) {
        permissionService.requireClassManagePermission(task.getClassId());
    }

    private AttendanceTask requireTask(Long id) {
        if (id == null) {
            throw new BusinessException(400, "任务ID不能为空");
        }
        AttendanceTask task = attendanceTaskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(404, "考勤任务不存在");
        }
        return task;
    }

    private AttendanceTaskVO requireTaskVO(Long id) {
        AttendanceTaskVO vo = attendanceTaskMapper.selectDetailById(id);
        if (vo == null) {
            throw new BusinessException(404, "考勤任务不存在");
        }
        return vo;
    }

    private ClassInfo requireEnabledClass(Long classId) {
        if (classId == null) {
            throw new BusinessException(400, "班级ID不能为空");
        }
        ClassInfo classInfo = classInfoMapper.selectById(classId);
        if (classInfo == null) {
            throw new BusinessException(404, "班级不存在");
        }
        if (classInfo.getStatus() == null || classInfo.getStatus() != 1) {
            throw new BusinessException(400, "班级已停用");
        }
        return classInfo;
    }

    private void validateTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            throw new BusinessException(400, "开始时间和结束时间不能为空");
        }
        if (!startTime.isBefore(endTime)) {
            throw new BusinessException(400, "结束时间必须晚于开始时间");
        }
    }

    private AttendanceTaskVO fillDisplayStatus(AttendanceTaskVO vo) {
        vo.setDisplayStatus(computeDisplayStatus(vo.getStatus(), vo.getStartTime(), vo.getEndTime()));
        return vo;
    }

    private String computeDisplayStatus(AttendanceTask task) {
        return computeDisplayStatus(task.getStatus(), task.getStartTime(), task.getEndTime());
    }

    private String computeDisplayStatus(String status, LocalDateTime startTime, LocalDateTime endTime) {
        if (CANCELLED.equals(status)) {
            return CANCELLED;
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(startTime)) {
            return NOT_STARTED;
        }
        if (!now.isAfter(endTime)) {
            return IN_PROGRESS;
        }
        return ENDED;
    }

    private int safePageNum(AttendanceTaskQuery query) {
        Integer pageNum = query == null ? null : query.getPageNum();
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    private int safePageSize(AttendanceTaskQuery query) {
        Integer pageSize = query == null ? null : query.getPageSize();
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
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
