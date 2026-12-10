package se.atg.service.harrykart.java.validation;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import se.atg.service.harrykart.java.rest.ErrorBody;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HarryKartExceptionHandlerTest {

    private final HarryKartExceptionHandler handler = new HarryKartExceptionHandler();

    @Test
    void shouldReturnGenericErrorWithoutLeakingExceptionDetailsForUnknownException() {
        // given
        RuntimeException exception = new RuntimeException("blaa blaa");

        // when
        ResponseEntity<ErrorBody> response = handler.handleUnexpectedError(exception);

        // then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(List.of("An unexpected error occurred."), response.getBody().errors());
    }
}
