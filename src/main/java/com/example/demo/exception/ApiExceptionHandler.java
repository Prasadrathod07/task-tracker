package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler{

    // 400 - wrong or missing data in the request
    @ExceptionHandler(InvalidTaskRequestException.class)
    public ResponseEntity<Map<String , String>> handlerInvalidTaskRequest(
            InvalidTaskRequestException exception
    ) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", exception.getMessage()));
    }

    // 404 - no task with the given id
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<Map<String , String>> taskNotFound(
            TaskNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message" , exception.getMessage()));
    }

    // 409 - same title already exists in this project
    @ExceptionHandler(DuplicateTaskTitleException.class)
    public ResponseEntity<Map<String , String>> duplicateTaskTitle(
            DuplicateTaskTitleException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message" , exception.getMessage()));
    }
}
