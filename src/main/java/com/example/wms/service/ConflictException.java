package com.example.wms.service;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
