package com.example.attendance.controller;

import com.example.attendance.config.RequireRole;
import com.example.attendance.dto.MakeupApplicationCreateRequest;
import com.example.attendance.dto.MakeupApplicationQuery;
import com.example.attendance.dto.MakeupAuditRequest;
import com.example.attendance.service.MakeupApplicationService;
import com.example.attendance.vo.MakeupApplicationVO;
import com.example.attendance.vo.PageResult;
import com.example.attendance.vo.Result;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/makeup/applications")
public class MakeupApplicationController {

    private final MakeupApplicationService makeupApplicationService;

    public MakeupApplicationController(MakeupApplicationService makeupApplicationService) {
        this.makeupApplicationService = makeupApplicationService;
    }

    @RequireRole("STUDENT")
    @PostMapping
    public Result<MakeupApplicationVO> submitApplication(@Valid @RequestBody MakeupApplicationCreateRequest request) {
        return Result.success(makeupApplicationService.submitApplication(request));
    }

    @GetMapping
    public Result<PageResult<MakeupApplicationVO>> listApplications(MakeupApplicationQuery query) {
        return Result.success(makeupApplicationService.listApplications(query));
    }

    @GetMapping("/{id}")
    public Result<MakeupApplicationVO> getApplication(@PathVariable Long id) {
        return Result.success(makeupApplicationService.getApplication(id));
    }

    @RequireRole("TEACHER")
    @PutMapping("/{id}/teacher-audit")
    public Result<MakeupApplicationVO> teacherAudit(@PathVariable Long id,
                                                    @Valid @RequestBody MakeupAuditRequest request) {
        return Result.success(makeupApplicationService.teacherAudit(id, request));
    }

    @RequireRole("ADMIN")
    @PutMapping("/{id}/admin-audit")
    public Result<MakeupApplicationVO> adminAudit(@PathVariable Long id,
                                                  @Valid @RequestBody MakeupAuditRequest request) {
        return Result.success(makeupApplicationService.adminAudit(id, request));
    }
}
