package se.atg.service.harrykart.java.validation;

import org.springframework.stereotype.Component;
import se.atg.service.harrykart.java.generated.HarryKartType;

import java.util.List;

/**
 * Runs structural (presence) validation first, then semantic (value) validation only if
 * nothing required is missing - the semantic pass can then safely assume every field it
 * touches is non-null.
 */
@Component
public class HarryKartRequestValidator {

    private final HarryKartStructuralValidator structuralValidator;
    private final HarryKartSemanticValidator semanticValidator;

    public HarryKartRequestValidator(HarryKartStructuralValidator structuralValidator,
                                      HarryKartSemanticValidator semanticValidator) {
        this.structuralValidator = structuralValidator;
        this.semanticValidator = semanticValidator;
    }

    public void validate(HarryKartType input) {
        List<String> structuralErrors = structuralValidator.validate(input);
        if (!structuralErrors.isEmpty()) {
            throw new HarryKartValidationException(structuralErrors);
        }

        List<String> semanticErrors = semanticValidator.validate(input);
        if (!semanticErrors.isEmpty()) {
            throw new HarryKartValidationException(semanticErrors);
        }
    }
}
