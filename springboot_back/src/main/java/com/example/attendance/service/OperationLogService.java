package com.example.attendance.service;

public interface OperationLogService {

    void log(String module, String operationType, String content);
}
