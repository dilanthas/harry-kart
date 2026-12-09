package se.atg.service.harrykart.java.validation;

import org.junit.jupiter.api.Test;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.generated.LoopType;
import se.atg.service.harrykart.java.testsupport.HarryKartRequestBuilder;

import java.math.BigInteger;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HarryKartRequestValidatorTest {

    private final HarryKartRequestValidator validator = new HarryKartRequestValidator();

    @Test
    void shouldAcceptAValidRace() {
        // given
        HarryKartType input = validRace();

        // when / then
        assertDoesNotThrow(() -> validator.validate(input));
    }

    @Test
    void shouldRejectLoopNumbersOutsideExpectedRange() {
        // given
        HarryKartType input = validRace();
        input.getPowerUps().getLoop().get(0).setNumber(BigInteger.valueOf(3));

        // when
        HarryKartValidationException exception = assertThrows(HarryKartValidationException.class,
                () -> validator.validate(input));

        // then
        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.contains("powerUps must contain exactly one loop for each of")));
    }

    @Test
    void shouldRejectLaneNumberBeyondIntRange() {
        // given
        HarryKartType input = validRace();
        input.getPowerUps().getLoop().get(0).getLane().get(0).setNumber(BigInteger.valueOf(4294967297L));

        // when
        HarryKartValidationException exception = assertThrows(HarryKartValidationException.class,
                () -> validator.validate(input));

        // then
        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.contains("must be between 1 and")));
    }

    @Test
    void shouldRejectLoopNumberBeyondLoopCount() {
        // given
        HarryKartType input = validRace();
        input.getPowerUps().getLoop().get(0).setNumber(BigInteger.valueOf(4294967297L));

        // when
        HarryKartValidationException exception = assertThrows(HarryKartValidationException.class,
                () -> validator.validate(input));

        // then
        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.contains("must be between 1 and")));
    }

    @Test
    void shouldRejectDuplicateParticipantNames() {
        // given
        HarryKartType input = validRace();
        input.getStartList().getParticipant().get(1)
                .setName(input.getStartList().getParticipant().get(0).getName());

        // when
        HarryKartValidationException exception = assertThrows(HarryKartValidationException.class,
                () -> validator.validate(input));

        // then
        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.contains("is a duplicate - each participant must be unique")));
    }

    @Test
    void shouldRejectDuplicateParticipantLanes() {
        // given
        HarryKartType input = validRace();
        input.getStartList().getParticipant().get(1)
                .setLane(input.getStartList().getParticipant().get(0).getLane());

        // when
        HarryKartValidationException exception = assertThrows(HarryKartValidationException.class,
                () -> validator.validate(input));

        // then
        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.contains("is a duplicate - each participant must have a unique lane")));
    }

    @Test
    void shouldRejectDuplicateLoopNumbers() {
        // given
        HarryKartType input = validRace();
        input.getPowerUps().getLoop().get(1)
                .setNumber(input.getPowerUps().getLoop().get(0).getNumber());

        // when
        HarryKartValidationException exception = assertThrows(HarryKartValidationException.class,
                () -> validator.validate(input));

        // then
        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.contains("is a duplicate loop number")));
    }

    @Test
    void shouldRejectDuplicatePowerUpLaneWithinALoop() {
        // given
        HarryKartType input = validRace();
        LoopType loop = input.getPowerUps().getLoop().get(0);
        loop.getLane().get(1).setNumber(loop.getLane().get(0).getNumber());

        // when
        HarryKartValidationException exception = assertThrows(HarryKartValidationException.class,
                () -> validator.validate(input));

        // then
        assertTrue(exception.getErrors().stream()
                .anyMatch(error -> error.contains("is a duplicate within loop")));
    }

    private static HarryKartType validRace() {
        Map<Integer, Integer> noAdjustments = Map.of(1, 0, 2, 0, 3, 0, 4, 0);
        return new HarryKartRequestBuilder()
                .numberOfLoops(3)
                .participant(1, "HORSE1", 10)
                .participant(2, "HORSE2", 10)
                .participant(3, "HORSE3", 10)
                .participant(4, "HORSE4", 10)
                .loop(1, noAdjustments)
                .loop(2, noAdjustments)
                .build();
    }
}
