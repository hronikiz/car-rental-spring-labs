package com.carrental.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " с id=" + id + " не найден(а)");
    }
}
