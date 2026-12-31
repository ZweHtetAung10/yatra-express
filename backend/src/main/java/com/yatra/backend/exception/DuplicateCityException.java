package com.yatra.backend.exception;

public class DuplicateCityException extends RuntimeException {

    public DuplicateCityException(String message) {
        super(message);
    }
}