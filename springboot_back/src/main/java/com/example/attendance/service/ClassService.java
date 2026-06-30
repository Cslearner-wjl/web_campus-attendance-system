package com.example.attendance.service;

import com.example.attendance.dto.ClassCreateRequest;
import com.example.attendance.dto.ClassMemberAddRequest;
import com.example.attendance.dto.ClassQuery;
import com.example.attendance.dto.ClassUpdateRequest;
import com.example.attendance.vo.ClassMemberVO;
import com.example.attendance.vo.ClassVO;
import com.example.attendance.vo.PageResult;

import java.util.List;

public interface ClassService {

    PageResult<ClassVO> listClasses(ClassQuery query);

    ClassVO createClass(ClassCreateRequest request);

    ClassVO updateClass(Long id, ClassUpdateRequest request);

    void disableClass(Long id);

    List<ClassMemberVO> listMembers(Long classId);

    void addMember(Long classId, ClassMemberAddRequest request);

    void removeMember(Long classId, Long studentId);
}
