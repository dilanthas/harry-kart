package se.atg.service.harrykart.java.validation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class HarryKartExceptionHandler {

    @ExceptionHandler(HarryKartValidationException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(HarryKartValidationException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("errors", exception.getErrors()));
    }
}
