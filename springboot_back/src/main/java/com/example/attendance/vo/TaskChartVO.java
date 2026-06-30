package com.example.attendance.vo;

import java.util.List;

public class TaskChartVO {

    private Long taskId;
    private String taskTitle;
    private List<ChartItemVO> statusItems;
    private List<ChartItemVO> signTypeItems;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public List<ChartItemVO> getStatusItems() {
        return statusItems;
    }

    public void setStatusItems(List<ChartItemVO> statusItems) {
        this.statusItems = statusItems;
    }

    public List<ChartItemVO> getSignTypeItems() {
        return signTypeItems;
    }

    public void setSignTypeItems(List<ChartItemVO> signTypeItems) {
        this.signTypeItems = signTypeItems;
    }
}
