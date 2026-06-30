package com.example.attendance.service;

import com.example.attendance.dto.AttendanceTaskCancelRequest;
import com.example.attendance.dto.AttendanceTaskCreateRequest;
import com.example.attendance.dto.AttendanceTaskQuery;
import com.example.attendance.dto.AttendanceTaskUpdateRequest;
import com.example.attendance.dto.SignRequest;
import com.example.attendance.vo.AttendanceRecordVO;
import com.example.attendance.vo.AttendanceTaskVO;
import com.example.attendance.vo.PageResult;
import com.example.attendance.vo.SettleResultVO;

import java.util.List;

public interface AttendanceTaskService {

    AttendanceTaskVO createTask(AttendanceTaskCreateRequest request);

    PageResult<AttendanceTaskVO> listTasks(AttendanceTaskQuery query);

    AttendanceTaskVO getTask(Long id);

    AttendanceTaskVO updateTask(Long id, AttendanceTaskUpdateRequest request);

    void cancelTask(Long id, AttendanceTaskCancelRequest request);

    List<AttendanceRecordVO> listTaskRecords(Long taskId);

    AttendanceRecordVO signTask(Long taskId, SignRequest request, String signIp, String userAgent);

    SettleResultVO settleTask(Long taskId);
}
