package se.atg.service.harrykart.java.domain;

import org.junit.jupiter.api.Test;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.testsupport.HarryKartRequestBuilder;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HarryKartRequestMapperTest {

    private final HarryKartRequestMapper mapper = new HarryKartRequestMapper();

    @Test
    void shouldRouteAdjustmentsByLane() {
        // given
        HarryKartType input = new HarryKartRequestBuilder()
                .numberOfLoops(2)
                .participant(1, "LANE1", 10)
                .participant(2, "LANE2", 10)
                .loop(1, Map.of(1, 5, 2, -5))
                .build();

        // when
        Race race = mapper.toDomain(input);

        // then
        assertEquals(List.of(BigInteger.valueOf(5)), participantNamed(race, "LANE1").powerUpsByLoop());
        assertEquals(List.of(BigInteger.valueOf(-5)), participantNamed(race, "LANE2").powerUpsByLoop());
    }

    // Not reachable via the API today (validation requires full lane coverage first) - kept as a safety net.
    @Test
    void shouldThrowWhenAnEntireLoopIsMissingFromPowerUps() {
        // given
        HarryKartType input = new HarryKartRequestBuilder()
                .numberOfLoops(3)
                .participant(1, "LANE1", 10)
                .participant(2, "LANE2", 10)
                .loop(1, Map.of(1, 5, 2, -5))
                .build();

        // when / then
        assertThrows(IllegalStateException.class, () -> mapper.toDomain(input));
    }

    // Not reachable via the API today (validation requires full lane coverage first) - kept as a safety net.
    @Test
    void shouldThrowWhenALaneIsMissingWithinAnExistingLoop() {
        // given
        HarryKartType input = new HarryKartRequestBuilder()
                .numberOfLoops(2)
                .participant(1, "LANE1", 10)
                .participant(2, "LANE2", 10)
                .loop(1, Map.of(1, 5))
                .build();

        // when / then
        assertThrows(IllegalStateException.class, () -> mapper.toDomain(input));
    }

    private static Participant participantNamed(Race race, String name) {
        return race.participants().stream()
                .filter(participant -> participant.name().equals(name))
                .findFirst()
                .orElseThrow();
    }
}
