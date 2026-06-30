package com.example.attendance.service;

import com.example.attendance.dto.MakeupApplicationCreateRequest;
import com.example.attendance.dto.MakeupApplicationQuery;
import com.example.attendance.dto.MakeupAuditRequest;
import com.example.attendance.vo.MakeupApplicationVO;
import com.example.attendance.vo.PageResult;

public interface MakeupApplicationService {

    MakeupApplicationVO submitApplication(MakeupApplicationCreateRequest request);

    PageResult<MakeupApplicationVO> listApplications(MakeupApplicationQuery query);

    MakeupApplicationVO getApplication(Long id);

    MakeupApplicationVO teacherAudit(Long id, MakeupAuditRequest request);

    MakeupApplicationVO adminAudit(Long id, MakeupAuditRequest request);
}
