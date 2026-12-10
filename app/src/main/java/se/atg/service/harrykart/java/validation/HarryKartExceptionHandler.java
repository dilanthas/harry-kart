package se.atg.service.harrykart.java.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import se.atg.service.harrykart.java.domain.HarryKartResponseMapper;
import se.atg.service.harrykart.java.generated.ErrorResponseType;

import java.util.List;
import java.util.Objects;

@RestControllerAdvice
public class HarryKartExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(HarryKartExceptionHandler.class);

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

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseType> handleUnexpectedError(Exception exception) {
        if (exception instanceof ErrorResponse errorResponse) {
            return ResponseEntity.status(errorResponse.getStatusCode())
                    .headers(errorResponse.getHeaders())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(harryKartResponseMapper.toErrorResponse(List.of(Objects.requireNonNull(errorResponse.getBody().getDetail()))));
        }

        log.error("Unexpected error handling request", exception);
        return ResponseEntity.internalServerError()
                .contentType(MediaType.APPLICATION_JSON)
                .body(harryKartResponseMapper.toErrorResponse(List.of("An unexpected error occurred.")));
    }

    private ResponseEntity<ErrorResponseType> badRequest(List<String> errors) {
        log.debug("Rejecting bad request: {}", errors);
        return ResponseEntity.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(harryKartResponseMapper.toErrorResponse(errors));
    }
}
