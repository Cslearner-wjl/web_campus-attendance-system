package com.example.attendance.controller;

import com.example.attendance.config.RequireRole;
import com.example.attendance.entity.SysRole;
import com.example.attendance.service.RoleService;
import com.example.attendance.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequireRole("ADMIN")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @GetMapping
    public Result<List<SysRole>> listRoles() {
        return Result.success(roleService.listRoles());
    }
}
