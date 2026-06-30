package com.example.attendance.mapper;

import com.example.attendance.vo.AttendanceRecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AttendanceRecordMapper {

    int batchInsertPendingRecords(@Param("taskId") Long taskId, @Param("studentIds") List<Long> studentIds);

    int countByTaskIdAndStudentId(@Param("taskId") Long taskId, @Param("studentId") Long studentId);

    AttendanceRecordVO selectByTaskIdAndStudentId(@Param("taskId") Long taskId, @Param("studentId") Long studentId);

    AttendanceRecordVO selectById(@Param("id") Long id);

    List<AttendanceRecordVO> selectByTaskId(@Param("taskId") Long taskId, @Param("studentId") Long studentId);

    int signPendingRecord(@Param("id") Long id,
                          @Param("signIp") String signIp,
                          @Param("signLocation") String signLocation,
                          @Param("signDevice") String signDevice);

    int settleTimeoutUnsigned(@Param("taskId") Long taskId);

    int approveMakeupRecord(@Param("id") Long id);
}
