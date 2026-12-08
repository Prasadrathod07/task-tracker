package com.example.demo.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "task")
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private Status status = Status.TODO;

    @Enumerated(EnumType.STRING)
    private Priority priority = Priority.MEDIUM;

    private LocalDate dueDate;

    // filled by MySQL, only used for sorting
    @Column(insertable = false, updatable = false)
    private boolean dueDateMissing;

    private int projectId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum Status{
        TODO , IN_PROGRESS , BLOCKED , DONE;

        // allowed status changes, same status is not allowed
        public boolean canMoveTo(Status next) {
            return switch (this) {
                case TODO -> next == IN_PROGRESS;
                case IN_PROGRESS -> next == TODO || next == BLOCKED || next == DONE;
                case BLOCKED -> next == IN_PROGRESS;
                case DONE -> false;
            };
        }
    }
    public enum Priority{
        LOW , MEDIUM , HIGH
    }

    public Task(){};

    public Task(int id, String title, String description, Status status, Priority priority, int projectId, LocalDate deuDate, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.projectId = projectId;
        this.dueDate = deuDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getId() {
        return id;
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

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate deuDate) {
        this.dueDate = deuDate;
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
