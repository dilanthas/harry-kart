package se.atg.service.harrykart.java.validation;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import se.atg.service.harrykart.java.domain.HarryKartResponseMapper;
import se.atg.service.harrykart.java.generated.ErrorResponseType;

import java.util.List;

@RestControllerAdvice
public class HarryKartExceptionHandler {

    private final HarryKartResponseMapper harryKartResponseMapper;

    public HarryKartExceptionHandler(HarryKartResponseMapper harryKartResponseMapper) {
        this.harryKartResponseMapper = harryKartResponseMapper;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseType> handleUnreadableRequest() {
        return badRequest(List.of("Provide an XML request body starting with <harryKart>."));
    }

    @ExceptionHandler(HarryKartValidationException.class)
    public ResponseEntity<ErrorResponseType> handleValidationException(HarryKartValidationException exception) {
        return badRequest(exception.getErrors());
    }

    private ResponseEntity<ErrorResponseType> badRequest(List<String> errors) {
        return ResponseEntity.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(harryKartResponseMapper.toErrorResponse(errors));
    }
}
