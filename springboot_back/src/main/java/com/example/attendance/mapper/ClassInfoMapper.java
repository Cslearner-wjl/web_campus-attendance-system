package com.example.attendance.mapper;

import com.example.attendance.dto.ClassQuery;
import com.example.attendance.entity.ClassInfo;
import com.example.attendance.vo.ClassMemberVO;
import com.example.attendance.vo.ClassVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ClassInfoMapper {

    ClassInfo selectById(@Param("id") Long id);

    List<ClassVO> selectPage(@Param("query") ClassQuery query,
                             @Param("currentUserId") Long currentUserId,
                             @Param("currentRoleCode") String currentRoleCode,
                             @Param("offset") int offset,
                             @Param("limit") int limit);

    long countPage(@Param("query") ClassQuery query,
                   @Param("currentUserId") Long currentUserId,
                   @Param("currentRoleCode") String currentRoleCode);

    int countByClassCode(@Param("classCode") String classCode, @Param("excludeId") Long excludeId);

    int insertClass(ClassInfo classInfo);

    int updateClass(ClassInfo classInfo);

    int updateClassStatus(@Param("id") Long id, @Param("status") Integer status);

    int countByTeacherIdAndClassId(@Param("teacherId") Long teacherId, @Param("classId") Long classId);

    int countActiveMember(@Param("classId") Long classId, @Param("studentId") Long studentId);

    Integer selectMemberStatus(@Param("classId") Long classId, @Param("studentId") Long studentId);

    List<ClassMemberVO> selectMembersByClassId(@Param("classId") Long classId);

    int insertMember(@Param("classId") Long classId, @Param("studentId") Long studentId);

    int enableMember(@Param("classId") Long classId, @Param("studentId") Long studentId);

    int disableMember(@Param("classId") Long classId, @Param("studentId") Long studentId);
}
