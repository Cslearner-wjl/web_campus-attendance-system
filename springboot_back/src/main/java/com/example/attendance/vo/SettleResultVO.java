package com.example.attendance.vo;

public class SettleResultVO {

    private Long taskId;
    private int settledCount;

    public SettleResultVO() {
    }

    public SettleResultVO(Long taskId, int settledCount) {
        this.taskId = taskId;
        this.settledCount = settledCount;
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public int getSettledCount() {
        return settledCount;
    }

    public void setSettledCount(int settledCount) {
        this.settledCount = settledCount;
    }
}
