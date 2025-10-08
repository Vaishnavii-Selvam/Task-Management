package com.TaskManagement.TaskManagement.exceptions;

import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(String message) {
        super(message);
    }

    public TaskNotFoundException(String message,Throwable cause) {
        super(message,cause);
    }
}
