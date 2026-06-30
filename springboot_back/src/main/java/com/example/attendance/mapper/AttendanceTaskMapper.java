package com.example.attendance.mapper;

import com.example.attendance.dto.AttendanceTaskQuery;
import com.example.attendance.entity.AttendanceTask;
import com.example.attendance.vo.AttendanceTaskVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AttendanceTaskMapper {

    AttendanceTask selectById(@Param("id") Long id);

    AttendanceTaskVO selectDetailById(@Param("id") Long id);

    List<AttendanceTaskVO> selectPage(@Param("query") AttendanceTaskQuery query,
                                      @Param("currentUserId") Long currentUserId,
                                      @Param("currentRoleCode") String currentRoleCode,
                                      @Param("offset") int offset,
                                      @Param("limit") int limit);

    long countPage(@Param("query") AttendanceTaskQuery query,
                   @Param("currentUserId") Long currentUserId,
                   @Param("currentRoleCode") String currentRoleCode);

    int insertTask(AttendanceTask task);

    int updateTask(AttendanceTask task);

    int cancelTask(@Param("id") Long id,
                   @Param("cancelReason") String cancelReason);

    List<Long> selectActiveStudentIdsByClassId(@Param("classId") Long classId);
}
