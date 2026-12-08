package com.example.demo.controller;

import com.example.demo.dto.StatusUpdateRequestDto;
import com.example.demo.dto.TaskPageResponseDto;
import com.example.demo.dto.TaskRequestDto;
import com.example.demo.dto.TaskResponseDto;
import com.example.demo.entity.Task;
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

    // create a task
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponseDto createTask(@RequestBody TaskRequestDto request) {
        return taskService.createTask(request);
    }

    //  one task with projectName
    @GetMapping("/{id}")
    public TaskResponseDto getTaskById(@PathVariable("id") Integer id){
        return taskService.getTaskById(id);
    }

    // tasks page with filters
    @GetMapping
    public TaskPageResponseDto getTasks(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) Task.Status status,
            @RequestParam(name = "projectId", required = false) Integer projectId) {
        return taskService.getTasks(page, size, status, projectId);
    }

    // edit a task, status does not change
    @PutMapping("/{id}")
    public TaskResponseDto updateTask(@PathVariable("id") Integer id,
                                      @RequestBody TaskRequestDto request) {
        return taskService.updateTask(id, request);
    }

    // change only the status
    @PatchMapping("/{id}")
    public TaskResponseDto updateStatus(@PathVariable("id") Integer id,
                                        @RequestBody StatusUpdateRequestDto request) {
        return taskService.updateStatus(id, request);
    }

    // delete a task, no body in response
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable("id") Integer id) {
        taskService.deleteTask(id);
    }
}
