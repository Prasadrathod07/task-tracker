package com.example.demo.dto;

import com.example.demo.entity.Task;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TaskResponseDto {
    private int id;

    private String projectName;
    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private Task.Status status = Task.Status.TODO;

    @Enumerated(EnumType.STRING)
    private Task.Priority priority = Task.Priority.MEDIUM;

    private LocalDate dueDate;
    private int projectId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum Status{
        TODO , IN_PROGRESS , BLOCKED , DONE
    }
    public enum Priority{
        LOW , MEDIUM , HIGH
    }


    public TaskResponseDto(int id,String projectName, String title, String description, Task.Status status, Task.Priority priority, LocalDate dueDate, int projectId, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.projectName = projectName;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
        this.projectId = projectId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public int getProjectId() {
        return projectId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
