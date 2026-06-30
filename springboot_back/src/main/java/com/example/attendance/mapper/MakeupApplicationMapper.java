package com.example.attendance.mapper;

import com.example.attendance.dto.MakeupApplicationQuery;
import com.example.attendance.entity.MakeupApplication;
import com.example.attendance.vo.MakeupApplicationVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MakeupApplicationMapper {

    int insertApplication(MakeupApplication application);

    int countByRecordIdAndStudentId(@Param("recordId") Long recordId, @Param("studentId") Long studentId);

    MakeupApplicationVO selectById(@Param("id") Long id);

    List<MakeupApplicationVO> selectPage(@Param("query") MakeupApplicationQuery query,
                                         @Param("currentUserId") Long currentUserId,
                                         @Param("currentRoleCode") String currentRoleCode,
                                         @Param("offset") int offset,
                                         @Param("limit") int limit);

    long countPage(@Param("query") MakeupApplicationQuery query,
                   @Param("currentUserId") Long currentUserId,
                   @Param("currentRoleCode") String currentRoleCode);

    int approveByTeacher(@Param("id") Long id,
                         @Param("teacherAuditorId") Long teacherAuditorId,
                         @Param("teacherAuditRemark") String teacherAuditRemark);

    int rejectByTeacher(@Param("id") Long id,
                        @Param("teacherAuditorId") Long teacherAuditorId,
                        @Param("teacherAuditRemark") String teacherAuditRemark,
                        @Param("rejectReason") String rejectReason);

    int approveByAdmin(@Param("id") Long id,
                       @Param("adminAuditorId") Long adminAuditorId,
                       @Param("adminAuditRemark") String adminAuditRemark);

    int rejectByAdmin(@Param("id") Long id,
                      @Param("adminAuditorId") Long adminAuditorId,
                      @Param("adminAuditRemark") String adminAuditRemark,
                      @Param("rejectReason") String rejectReason);
}
