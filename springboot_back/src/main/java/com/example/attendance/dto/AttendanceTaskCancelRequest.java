package com.example.attendance.dto;

import jakarta.validation.constraints.Size;

public class AttendanceTaskCancelRequest {

    @Size(max = 255, message = "长度不能超过255")
    private String cancelReason;

    public String getCancelReason() {
        return cancelReason;
    }

    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }
}
