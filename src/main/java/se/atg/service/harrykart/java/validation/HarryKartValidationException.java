package se.atg.service.harrykart.java.validation;

import java.util.List;

public class HarryKartValidationException extends RuntimeException {

    private final List<String> errors;

    public HarryKartValidationException(List<String> errors) {
        this(errors, null);
    }

    public HarryKartValidationException(List<String> errors, Throwable cause) {
        super(String.join("; ", errors), cause);
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
