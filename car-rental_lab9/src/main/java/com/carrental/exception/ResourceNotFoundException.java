package com.carrental.exception;


/** Нужная запись не найдена. В REST-лабораторных будет превращаться в HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " с id=" + id + " не найден(а)");
    }
}
