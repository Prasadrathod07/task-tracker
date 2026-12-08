package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler{

    // wrong or missing data in the request
    @ExceptionHandler(InvalidTaskRequestException.class)
    public ResponseEntity<Map<String , String>> handlerInvalidTaskRequest(
            InvalidTaskRequestException exception
    ) {
        return ResponseEntity.badRequest()
                .body(Map.of("message", exception.getMessage()));
    }

    // wrong value in URL, like status=DOING or page=abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String , String>> wrongParameterType(
            MethodArgumentTypeMismatchException exception) {
        String message = "Invalid value '" + exception.getValue() + "' for '" + exception.getName() + "'";

        // for status, also show the allowed values
        Class<?> type = exception.getRequiredType();
        if (type != null && type.isEnum()) {
            message = message + ". Allowed: " + Arrays.toString(type.getEnumConstants());
        }

        return ResponseEntity.badRequest()
                .body(Map.of("message" , message));
    }

    // body is missing, not JSON, or has a wrong value like "status": "DOING"
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String , String>> unreadableBody(
            HttpMessageNotReadableException exception) {
        String message = "Request body is missing or invalid";

        // wrong value in a field: say which field
        if (exception.getCause() instanceof InvalidFormatException wrongValue
                && !wrongValue.getPath().isEmpty()) {
            String field = wrongValue.getPath().getLast().getPropertyName();
            message = "Invalid value '" + wrongValue.getValue() + "' for '" + field + "'";

            // for status or priority, also show the allowed values
            Class<?> type = wrongValue.getTargetType();
            if (type != null && type.isEnum()) {
                message = message + ". Allowed: " + Arrays.toString(type.getEnumConstants());
            }
        }

        return ResponseEntity.badRequest()
                .body(Map.of("message" , message));
    }

    // no task with the given id
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<Map<String , String>> taskNotFound(
            TaskNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message" , exception.getMessage()));
    }

    // same title already exists in this project
    @ExceptionHandler(DuplicateTaskTitleException.class)
    public ResponseEntity<Map<String , String>> duplicateTaskTitle(
            DuplicateTaskTitleException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message" , exception.getMessage()));
    }

    // task rule stops this action, like DONE to TODO
    @ExceptionHandler(ActionNotAllowedException.class)
    public ResponseEntity<Map<String , String>> actionNotAllowed(
            ActionNotAllowedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message" , exception.getMessage()));
    }
}
