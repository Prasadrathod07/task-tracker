package com.example.demo.dto;

import com.example.demo.entity.Task;

// body for PATCH /tasks/{id}, only the new status
public class StatusUpdateRequestDto {
    private Task.Status status;

    public Task.Status getStatus() {
        return status;
    }

    public void setStatus(Task.Status status) {
        this.status = status;
    }
}
