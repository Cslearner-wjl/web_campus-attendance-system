package com.example.attendance.controller;

import com.example.attendance.config.RequireRole;
import com.example.attendance.dto.ClassCreateRequest;
import com.example.attendance.dto.ClassMemberAddRequest;
import com.example.attendance.dto.ClassQuery;
import com.example.attendance.dto.ClassUpdateRequest;
import com.example.attendance.service.ClassService;
import com.example.attendance.vo.ClassMemberVO;
import com.example.attendance.vo.ClassVO;
import com.example.attendance.vo.PageResult;
import com.example.attendance.vo.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class ClassController {

    private final ClassService classService;

    public ClassController(ClassService classService) {
        this.classService = classService;
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @GetMapping
    public Result<PageResult<ClassVO>> listClasses(ClassQuery query) {
        return Result.success(classService.listClasses(query));
    }

    @RequireRole("ADMIN")
    @PostMapping
    public Result<ClassVO> createClass(@Valid @RequestBody ClassCreateRequest request) {
        return Result.success(classService.createClass(request));
    }

    @RequireRole("ADMIN")
    @PutMapping("/{id}")
    public Result<ClassVO> updateClass(@PathVariable Long id, @Valid @RequestBody ClassUpdateRequest request) {
        return Result.success(classService.updateClass(id, request));
    }

    @RequireRole("ADMIN")
    @DeleteMapping("/{id}")
    public Result<Void> disableClass(@PathVariable Long id) {
        classService.disableClass(id);
        return Result.success();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @GetMapping("/{id}/members")
    public Result<List<ClassMemberVO>> listMembers(@PathVariable Long id) {
        return Result.success(classService.listMembers(id));
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @PostMapping("/{id}/members")
    public Result<Void> addMember(@PathVariable Long id, @Valid @RequestBody ClassMemberAddRequest request) {
        classService.addMember(id, request);
        return Result.success();
    }

    @RequireRole({"ADMIN", "TEACHER"})
    @DeleteMapping("/{id}/members/{studentId}")
    public Result<Void> removeMember(@PathVariable Long id, @PathVariable Long studentId) {
        classService.removeMember(id, studentId);
        return Result.success();
    }
}
