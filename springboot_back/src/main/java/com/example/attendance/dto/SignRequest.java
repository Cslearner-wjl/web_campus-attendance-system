package com.example.attendance.dto;

import jakarta.validation.constraints.Size;

public class SignRequest {

    @Size(max = 255, message = "长度不能超过255")
    private String signLocation;

    @Size(max = 100, message = "长度不能超过100")
    private String signDevice;

    public String getSignLocation() {
        return signLocation;
    }

    public void setSignLocation(String signLocation) {
        this.signLocation = signLocation;
    }

    public String getSignDevice() {
        return signDevice;
    }

    public void setSignDevice(String signDevice) {
        this.signDevice = signDevice;
    }
}
