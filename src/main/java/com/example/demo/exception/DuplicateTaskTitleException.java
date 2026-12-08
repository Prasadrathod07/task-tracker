package com.example.demo.exception;

public class DuplicateTaskTitleException extends RuntimeException {

    public DuplicateTaskTitleException() {
        super("A task with this title already exists in this project");
    }
}