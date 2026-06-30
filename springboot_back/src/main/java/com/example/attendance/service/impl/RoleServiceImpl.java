package com.example.attendance.service.impl;

import com.example.attendance.entity.SysRole;
import com.example.attendance.mapper.SysRoleMapper;
import com.example.attendance.service.RoleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    private final SysRoleMapper sysRoleMapper;

    public RoleServiceImpl(SysRoleMapper sysRoleMapper) {
        this.sysRoleMapper = sysRoleMapper;
    }

    @Override
    public List<SysRole> listRoles() {
        return sysRoleMapper.selectAll();
    }

    @Override
    public int countRoles() {
        return sysRoleMapper.countAll();
    }
}
