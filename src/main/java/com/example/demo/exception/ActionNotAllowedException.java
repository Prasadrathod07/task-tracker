package com.example.demo.exception;

// task rule stops this action, like DONE to TODO
public class ActionNotAllowedException extends RuntimeException {

    public ActionNotAllowedException(String message) {
        super(message);
    }
}
