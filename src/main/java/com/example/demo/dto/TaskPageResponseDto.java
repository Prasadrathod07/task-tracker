package com.example.demo.dto;

import java.util.List;

// one page of tasks for GET /tasks, with the page details the client needs
public class TaskPageResponseDto {
    private final List<TaskResponseDto> items;
    private final int page;
    private final int size;
    private final long totalElements;
    private final int totalPages;

    public TaskPageResponseDto(List<TaskResponseDto> items, int page, int size, long totalElements, int totalPages) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
    }

    public List<TaskResponseDto> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalElements() {
        return totalElements;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
