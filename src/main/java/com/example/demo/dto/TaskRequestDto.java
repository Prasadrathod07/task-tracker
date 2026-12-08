package com.example.demo.dto;

import com.example.demo.entity.Task;

import java.time.LocalDate;

// body for POST and PUT /tasks, status is not here because the client cannot set it
public class TaskRequestDto {
    private String title;
    private Integer projectId;
    private String description;
    private Task.Priority priority;
    private LocalDate dueDate;

    public TaskRequestDto(String title, Integer projectId, String description, Task.Priority priority, LocalDate dueDate) {
        this.title = title;
        this.projectId = projectId;
        this.description = description;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getProjectId() {
        return projectId;
    }

    public void setProjectId(Integer projectId) {
        this.projectId = projectId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Task.Priority getPriority() {
        return priority;
    }

    public void setPriority(Task.Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
