package com.example.attendance.service;

import com.example.attendance.vo.ClassStatisticsVO;
import com.example.attendance.vo.StudentStatisticsVO;
import com.example.attendance.vo.TaskChartVO;
import com.example.attendance.vo.TaskStatisticsVO;

public interface StatisticsService {

    TaskStatisticsVO getTaskStatistics(Long taskId);

    ClassStatisticsVO getClassStatistics(Long classId);

    StudentStatisticsVO getMyStatistics();

    StudentStatisticsVO getStudentStatistics(Long studentId);

    StudentStatisticsVO searchStudentStatistics(String keyword);

    TaskChartVO getTaskChart(Long taskId);
}
