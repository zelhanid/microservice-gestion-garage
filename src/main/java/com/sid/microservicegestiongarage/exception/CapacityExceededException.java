package com.sid.microservicegestiongarage.exception;

public class CapacityExceededException extends BusinessException {
    public CapacityExceededException(String msg) { super(msg); }
}