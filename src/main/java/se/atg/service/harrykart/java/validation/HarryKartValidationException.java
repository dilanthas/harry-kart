package se.atg.service.harrykart.java.validation;

import java.util.List;

public class HarryKartValidationException extends RuntimeException {

    private final List<String> errors;

    public HarryKartValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
