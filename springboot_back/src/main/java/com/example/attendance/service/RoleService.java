package com.example.attendance.service;

import com.example.attendance.entity.SysRole;

import java.util.List;

public interface RoleService {

    List<SysRole> listRoles();

    int countRoles();
}
