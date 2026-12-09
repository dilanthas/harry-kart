package se.atg.service.harrykart.java.validation;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import se.atg.service.harrykart.java.domain.HarryKartResponseMapper;
import se.atg.service.harrykart.java.generated.ErrorResponseType;

@RestControllerAdvice
public class HarryKartExceptionHandler {

    private final HarryKartResponseMapper harryKartResponseMapper;

    public HarryKartExceptionHandler(HarryKartResponseMapper harryKartResponseMapper) {
        this.harryKartResponseMapper = harryKartResponseMapper;
    }

    @ExceptionHandler(HarryKartValidationException.class)
    public ResponseEntity<ErrorResponseType> handleValidationException(HarryKartValidationException exception) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(harryKartResponseMapper.toErrorResponse(exception.getErrors()));
    }
}
