package com.example.attendance.controller;

import com.example.attendance.config.RequireRole;
import com.example.attendance.service.StatisticsService;
import com.example.attendance.vo.ClassStatisticsVO;
import com.example.attendance.vo.Result;
import com.example.attendance.vo.StudentStatisticsVO;
import com.example.attendance.vo.TaskChartVO;
import com.example.attendance.vo.TaskStatisticsVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/tasks/{taskId}")
    public Result<TaskStatisticsVO> getTaskStatistics(@PathVariable Long taskId) {
        return Result.success(statisticsService.getTaskStatistics(taskId));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @GetMapping("/classes/{classId}")
    public Result<ClassStatisticsVO> getClassStatistics(@PathVariable Long classId) {
        return Result.success(statisticsService.getClassStatistics(classId));
    }

    @RequireRole("STUDENT")
    @GetMapping("/students/me")
    public Result<StudentStatisticsVO> getMyStatistics() {
        return Result.success(statisticsService.getMyStatistics());
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @GetMapping("/students/{studentId}")
    public Result<StudentStatisticsVO> getStudentStatistics(@PathVariable Long studentId) {
        return Result.success(statisticsService.getStudentStatistics(studentId));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @GetMapping("/students/search")
    public Result<StudentStatisticsVO> searchStudentStatistics(@RequestParam String keyword) {
        return Result.success(statisticsService.searchStudentStatistics(keyword));
    }

    @GetMapping("/tasks/{taskId}/chart")
    public Result<TaskChartVO> getTaskChart(@PathVariable Long taskId) {
        return Result.success(statisticsService.getTaskChart(taskId));
    }
}
