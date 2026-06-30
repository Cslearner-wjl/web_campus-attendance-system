package com.example.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MakeupApplicationCreateRequest {

    @NotNull(message = "不能为空")
    private Long recordId;

    @NotBlank(message = "不能为空")
    @Size(max = 500, message = "长度不能超过500")
    private String applicationReason;

    @Size(max = 255, message = "长度不能超过255")
    private String proofUrl;

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public String getApplicationReason() {
        return applicationReason;
    }

    public void setApplicationReason(String applicationReason) {
        this.applicationReason = applicationReason;
    }

    public String getProofUrl() {
        return proofUrl;
    }

    public void setProofUrl(String proofUrl) {
        this.proofUrl = proofUrl;
    }
}
