package se.atg.service.harrykart.java.domain;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticipantTest {

    @Test
    void shouldComputeTotalTimeAtConstantSpeedWhenNoPowerUpsApply() {
        // given
        Participant participant = new Participant("HORSE", 10.0, List.of());

        // when
        Optional<Double> totalTime = participant.totalTime(2, 1000.0);

        // then
        assertEquals(200.0, totalTime.orElseThrow(), 0.0001);
    }

    @Test
    void shouldApplyPowerUpStartingTheNextLoop() {
        // given
        Participant participant = new Participant("HORSE", 10.0, List.of(5.0));

        // when
        Optional<Double> totalTime = participant.totalTime(2, 1000.0);

        // then
        assertEquals(100.0 + 1000.0 / 15.0, totalTime.orElseThrow(), 0.0001);
    }

    @Test
    void shouldReturnEmptyWhenSpeedDropsToZeroOrBelow() {
        // given
        Participant participant = new Participant("HORSE", 10.0, List.of(-10.0));

        // when
        Optional<Double> totalTime = participant.totalTime(2, 1000.0);

        // then
        assertTrue(totalTime.isEmpty());
    }
}
