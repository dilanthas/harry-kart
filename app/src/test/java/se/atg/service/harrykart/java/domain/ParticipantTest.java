package se.atg.service.harrykart.java.domain;

import org.apache.commons.math3.fraction.BigFraction;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticipantTest {

    private static final long LOOP_LENGTH_METERS = 1000L;

    @Test
    void shouldApplyPowerUpStartingTheNextLoop() {
        // given
        Participant participant = new Participant("HORSE", 10, List.of(5L));

        // when
        Optional<BigFraction> totalTime = participant.totalTime(2, LOOP_LENGTH_METERS);

        // then
        assertEquals(new BigFraction(500, 3), totalTime.orElseThrow());
    }

    @Test
    void shouldComputeExactTotalTimeAvoidingDoubleRoundingError() {
        // given
        Participant speedsUpThenSlowsDown = new Participant("A", 1, List.of(0L, 2L));
        Participant slowsDownThenSpeedsUp = new Participant("B", 3, List.of(-2L, 0L));

        // when
        BigFraction timeA = speedsUpThenSlowsDown.totalTime(3, LOOP_LENGTH_METERS).orElseThrow();
        BigFraction timeB = slowsDownThenSpeedsUp.totalTime(3, LOOP_LENGTH_METERS).orElseThrow();

        // then
        assertEquals(0, timeA.compareTo(timeB));
    }

    @Test
    void shouldReturnEmptyWhenSpeedDropsToZeroOrBelow() {
        // given
        Participant participant = new Participant("HORSE", 10, List.of(-10L));

        // when
        Optional<BigFraction> totalTime = participant.totalTime(2, LOOP_LENGTH_METERS);

        // then
        assertTrue(totalTime.isEmpty());
    }
}
