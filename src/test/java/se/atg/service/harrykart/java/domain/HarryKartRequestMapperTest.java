package se.atg.service.harrykart.java.domain;

import org.junit.jupiter.api.Test;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.testsupport.HarryKartRequestBuilder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HarryKartRequestMapperTest {

    private final HarryKartRequestMapper mapper = new HarryKartRequestMapper();

    // Not reachable via the API today (validation blocks it first) - kept for future improvements.
    @Test
    void shouldRouteAdjustmentsByLaneAndDefaultMissingLoopsToZero() {
        // given
        HarryKartType input = new HarryKartRequestBuilder()
                .numberOfLoops(3)
                .participant(1, "LANE1", 10)
                .participant(2, "LANE2", 10)
                .loop(1, Map.of(1, 5, 2, -5))
                .build();

        // when
        Race race = mapper.toDomain(input);

        // then
        assertEquals(List.of(5.0, 0.0), participantNamed(race, "LANE1").powerUpsByLoop());
        assertEquals(List.of(-5.0, 0.0), participantNamed(race, "LANE2").powerUpsByLoop());
    }

    private static Participant participantNamed(Race race, String name) {
        return race.participants().stream()
                .filter(participant -> participant.name().equals(name))
                .findFirst()
                .orElseThrow();
    }
}
