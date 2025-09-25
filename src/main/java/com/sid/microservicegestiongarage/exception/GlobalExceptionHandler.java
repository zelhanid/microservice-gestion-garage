package com.sid.microservicegestiongarage.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFound(NotFoundException ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.builder().status(404).error("NOT_FOUND").message(ex.getMessage()).details(List.of()).build());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> business(BusinessException ex){
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiError.builder().status(422).error("BUSINESS_RULE").message(ex.getMessage()).details(List.of()).build());
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> validation(MethodArgumentNotValidException ex){
        List<String> details = ex.getBindingResult().getFieldErrors()
                .stream().map(fe -> fe.getField()+": "+fe.getDefaultMessage()).toList();
        return ResponseEntity.badRequest()
                .body(ApiError.builder().status(400).error("VALIDATION_ERROR").message("Invalid payload").details(details).build());
    }
}
