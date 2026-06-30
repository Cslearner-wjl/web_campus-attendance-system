package com.example.attendance.mapper;

import com.example.attendance.vo.ChartItemVO;
import com.example.attendance.vo.ClassStatisticsVO;
import com.example.attendance.vo.StudentAttendanceDetailVO;
import com.example.attendance.vo.StudentStatisticsVO;
import com.example.attendance.vo.TaskStatisticsVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StatisticsMapper {

    TaskStatisticsVO selectTaskStatistics(@Param("taskId") Long taskId);

    ClassStatisticsVO selectClassStatistics(@Param("classId") Long classId);

    StudentStatisticsVO selectStudentStatistics(@Param("studentId") Long studentId,
                                                @Param("currentUserId") Long currentUserId,
                                                @Param("currentRoleCode") String currentRoleCode);

    Long selectStudentIdByKeyword(@Param("keyword") String keyword);

    List<StudentAttendanceDetailVO> selectStudentAttendanceDetails(@Param("studentId") Long studentId,
                                                                   @Param("currentUserId") Long currentUserId,
                                                                   @Param("currentRoleCode") String currentRoleCode);

    List<ChartItemVO> selectTaskStatusChart(@Param("taskId") Long taskId);

    List<ChartItemVO> selectTaskSignTypeChart(@Param("taskId") Long taskId);

    int countStudentRecordsInTeacherClasses(@Param("studentId") Long studentId,
                                            @Param("teacherId") Long teacherId);
}
