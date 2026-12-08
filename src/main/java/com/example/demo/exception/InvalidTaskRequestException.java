package com.example.demo.exception;

public class InvalidTaskRequestException extends RuntimeException{

    public InvalidTaskRequestException(String message){
        super (message);
    }

}
