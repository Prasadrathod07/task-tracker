package com.example.demo.dto;

import com.example.demo.entity.Task;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TaskRequestDto {
    private String title;
    private int projectId;
    private String description;

    @Enumerated(EnumType.STRING)
    private Task.Status status = Task.Status.TODO;

    @Enumerated(EnumType.STRING)
    private Task.Priority priority = Task.Priority.MEDIUM;

    private LocalDate dueDate;


    public enum Status{
        TODO , IN_PROGRESS , BLOCKED , DONE
    }
    public enum Priority{
        LOW , MEDIUM , HIGH
    }

    public TaskRequestDto(String title, int projectId, String description, Task.Status status, Task.Priority priority, LocalDate dueDate) {
        this.title = title;
        this.projectId = projectId;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Task.Status getStatus() {
        return status;
    }

    public void setStatus(Task.Status status) {
        this.status = status;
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
