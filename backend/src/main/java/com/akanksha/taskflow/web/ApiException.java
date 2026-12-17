package com.akanksha.taskflow.web;

import org.springframework.http.HttpStatus;

/** An error the API reports on purpose, with the status the caller should see. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
