package com.example.attendance.service.impl;

import com.example.attendance.entity.AttendanceTask;
import com.example.attendance.entity.ClassInfo;
import com.example.attendance.exception.BusinessException;
import com.example.attendance.mapper.AttendanceRecordMapper;
import com.example.attendance.mapper.AttendanceTaskMapper;
import com.example.attendance.mapper.ClassInfoMapper;
import com.example.attendance.mapper.StatisticsMapper;
import com.example.attendance.service.PermissionService;
import com.example.attendance.service.StatisticsService;
import com.example.attendance.utils.LoginUser;
import com.example.attendance.utils.LoginUserContext;
import com.example.attendance.utils.RoleCheck;
import com.example.attendance.vo.ClassStatisticsVO;
import com.example.attendance.vo.StudentAttendanceDetailVO;
import com.example.attendance.vo.StudentStatisticsVO;
import com.example.attendance.vo.TaskChartVO;
import com.example.attendance.vo.TaskStatisticsVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatisticsServiceImpl implements StatisticsService {

    private static final String ADMIN = "ADMIN";
    private static final String TEACHER = "TEACHER";
    private static final String STUDENT = "STUDENT";
    private static final String NORMAL = "NORMAL";

    private final StatisticsMapper statisticsMapper;
    private final AttendanceTaskMapper attendanceTaskMapper;
    private final AttendanceRecordMapper attendanceRecordMapper;
    private final ClassInfoMapper classInfoMapper;
    private final PermissionService permissionService;

    public StatisticsServiceImpl(StatisticsMapper statisticsMapper,
                                 AttendanceTaskMapper attendanceTaskMapper,
                                 AttendanceRecordMapper attendanceRecordMapper,
                                 ClassInfoMapper classInfoMapper,
                                 PermissionService permissionService) {
        this.statisticsMapper = statisticsMapper;
        this.attendanceTaskMapper = attendanceTaskMapper;
        this.attendanceRecordMapper = attendanceRecordMapper;
        this.classInfoMapper = classInfoMapper;
        this.permissionService = permissionService;
    }

    @Override
    public TaskStatisticsVO getTaskStatistics(Long taskId) {
        AttendanceTask task = requireNormalTask(taskId);
        requireTaskStatisticsPermission(task);
        TaskStatisticsVO statistics = statisticsMapper.selectTaskStatistics(task.getId());
        if (statistics == null) {
            throw new BusinessException(404, "考勤任务统计不存在");
        }
        return statistics;
    }

    @Override
    public ClassStatisticsVO getClassStatistics(Long classId) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), ADMIN, TEACHER);
        requireClass(classId);
        permissionService.requireClassManagePermission(classId);
        ClassStatisticsVO statistics = statisticsMapper.selectClassStatistics(classId);
        if (statistics == null) {
            throw new BusinessException(404, "班级统计不存在");
        }
        return statistics;
    }

    @Override
    public StudentStatisticsVO getMyStatistics() {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), STUDENT);
        return loadStudentStatistics(loginUser.getUserId(), loginUser);
    }

    @Override
    public StudentStatisticsVO getStudentStatistics(Long studentId) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), ADMIN, TEACHER);
        if (studentId == null) {
            throw new BusinessException(400, "学生ID不能为空");
        }
        requireStudentStatisticsPermission(studentId, loginUser);
        return loadStudentStatistics(studentId, loginUser);
    }

    @Override
    public StudentStatisticsVO searchStudentStatistics(String keyword) {
        LoginUser loginUser = LoginUserContext.requireLoginUser();
        RoleCheck.requireAnyRole(loginUser.getRoleCode(), ADMIN, TEACHER);
        String trimmedKeyword = keyword == null ? "" : keyword.trim();
        if (trimmedKeyword.isEmpty()) {
            throw new BusinessException(400, "学生ID、学号或姓名不能为空");
        }
        Long studentId = statisticsMapper.selectStudentIdByKeyword(trimmedKeyword);
        if (studentId == null) {
            throw new BusinessException(404, "未找到匹配的学生");
        }
        requireStudentStatisticsPermission(studentId, loginUser);
        return loadStudentStatistics(studentId, loginUser);
    }

    @Override
    public TaskChartVO getTaskChart(Long taskId) {
        TaskStatisticsVO statistics = getTaskStatistics(taskId);
        TaskChartVO chart = new TaskChartVO();
        chart.setTaskId(statistics.getTaskId());
        chart.setTaskTitle(statistics.getTaskTitle());
        chart.setStatusItems(statisticsMapper.selectTaskStatusChart(statistics.getTaskId()));
        chart.setSignTypeItems(statisticsMapper.selectTaskSignTypeChart(statistics.getTaskId()));
        return chart;
    }

    private StudentStatisticsVO loadStudentStatistics(Long studentId, LoginUser loginUser) {
        StudentStatisticsVO statistics = statisticsMapper.selectStudentStatistics(
                studentId,
                loginUser.getUserId(),
                loginUser.getRoleCode()
        );
        if (statistics == null) {
            throw new BusinessException(404, "学生不存在或无统计数据权限");
        }
        List<StudentAttendanceDetailVO> details = statisticsMapper.selectStudentAttendanceDetails(
                studentId,
                loginUser.getUserId(),
                loginUser.getRoleCode()
        );
        statistics.setDetails(details);
        return statistics;
    }

    private void requireStudentStatisticsPermission(Long studentId, LoginUser loginUser) {
        if (TEACHER.equals(loginUser.getRoleCode())
                && statisticsMapper.countStudentRecordsInTeacherClasses(studentId, loginUser.getUserId()) == 0) {
            throw new BusinessException(403, "考勤管理员只能查看自己负责班级内的学生统计");
        }
    }

    private AttendanceTask requireNormalTask(Long taskId) {
        if (taskId == null) {
            throw new BusinessException(400, "任务ID不能为空");
        }
        AttendanceTask task = attendanceTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(404, "考勤任务不存在");
        }
        if (!NORMAL.equals(task.getStatus())) {
            throw new BusinessException(400, "已取消任务不参与正式统计");
        }
        return task;
    }

    private void requireTaskStatisticsPermission(AttendanceTask task) {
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
        throw new BusinessException(403, "无权限查看该统计数据");
    }

    private ClassInfo requireClass(Long classId) {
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
