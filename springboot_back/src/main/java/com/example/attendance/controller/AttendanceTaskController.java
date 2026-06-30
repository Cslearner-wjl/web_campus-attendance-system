package com.example.attendance.controller;

import com.example.attendance.config.RequireRole;
import com.example.attendance.dto.AttendanceTaskCancelRequest;
import com.example.attendance.dto.AttendanceTaskCreateRequest;
import com.example.attendance.dto.AttendanceTaskQuery;
import com.example.attendance.dto.AttendanceTaskUpdateRequest;
import com.example.attendance.dto.SignRequest;
import com.example.attendance.service.AttendanceTaskService;
import com.example.attendance.vo.AttendanceRecordVO;
import com.example.attendance.vo.AttendanceTaskVO;
import com.example.attendance.vo.PageResult;
import com.example.attendance.vo.Result;
import com.example.attendance.vo.SettleResultVO;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/attendance/tasks")
public class AttendanceTaskController {

    private final AttendanceTaskService attendanceTaskService;

    public AttendanceTaskController(AttendanceTaskService attendanceTaskService) {
        this.attendanceTaskService = attendanceTaskService;
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping
    public Result<AttendanceTaskVO> createTask(@Valid @RequestBody AttendanceTaskCreateRequest request) {
        return Result.success(attendanceTaskService.createTask(request));
    }

    @GetMapping
    public Result<PageResult<AttendanceTaskVO>> listTasks(AttendanceTaskQuery query) {
        return Result.success(attendanceTaskService.listTasks(query));
    }

    @GetMapping("/{id}")
    public Result<AttendanceTaskVO> getTask(@PathVariable Long id) {
        return Result.success(attendanceTaskService.getTask(id));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}")
    public Result<AttendanceTaskVO> updateTask(@PathVariable Long id,
                                               @Valid @RequestBody AttendanceTaskUpdateRequest request) {
        return Result.success(attendanceTaskService.updateTask(id, request));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelTask(@PathVariable Long id,
                                   @Valid @RequestBody(required = false) AttendanceTaskCancelRequest request) {
        attendanceTaskService.cancelTask(id, request);
        return Result.success();
    }

    @GetMapping("/{id}/records")
    public Result<List<AttendanceRecordVO>> listTaskRecords(@PathVariable Long id) {
        return Result.success(attendanceTaskService.listTaskRecords(id));
    }

    @RequireRole("STUDENT")
    @PostMapping("/{id}/sign")
    public Result<AttendanceRecordVO> sign(@PathVariable Long id,
                                           @Valid @RequestBody(required = false) SignRequest request,
                                           HttpServletRequest servletRequest) {
        return Result.success(attendanceTaskService.signTask(
                id,
                request,
                resolveClientIp(servletRequest),
                servletRequest.getHeader("User-Agent")
        ));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping("/{id}/settle")
    public Result<SettleResultVO> settle(@PathVariable Long id) {
        return Result.success(attendanceTaskService.settleTask(id));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}
