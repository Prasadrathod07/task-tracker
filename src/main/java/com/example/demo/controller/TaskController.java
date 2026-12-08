package com.example.demo.controller;

import com.example.demo.dto.TaskRequestDto;
import com.example.demo.dto.TaskResponseDto;
import com.example.demo.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    TaskController(TaskService taskService){
        this.taskService= taskService;
    }

    // POST /api/v1/tasks - create a task, returns 201
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponseDto createTask(@RequestBody TaskRequestDto request) {
        return taskService.createTask(request);
    }

    // GET /api/v1/tasks/{id} - one task with projectName, returns 200 or 404
    @GetMapping("/{id}")
    public TaskResponseDto getTaskById(@PathVariable("id") Integer id){
        return taskService.getTaskById(id);
    }


}
