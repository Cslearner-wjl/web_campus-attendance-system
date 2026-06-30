package com.example.attendance.mapper;

import com.example.attendance.entity.SysRole;

import java.util.List;

public interface SysRoleMapper {

    SysRole selectById(Long id);

    List<SysRole> selectAll();

    int countAll();
}
