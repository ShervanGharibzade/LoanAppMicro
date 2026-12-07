package org.fl.walletservice.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler{

    @ExceptionHandler({UserAlreadyHaveWalletException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Map<String,String>>handleConflict(Exception ex){
        return body(HttpStatus.CONFLICT, ex instanceof UserAlreadyHaveWalletException
                ? ex.getMessage() : "A conflicting record already exists");
    }


    private static ResponseEntity<Map<String, String>> body(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
