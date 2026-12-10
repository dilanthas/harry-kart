package se.atg.service.harrykart.java.domain;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticipantTest {

    private static final BigInteger LOOP_LENGTH_METERS = BigInteger.valueOf(1000);

    @Test
    void shouldApplyPowerUpStartingTheNextLoop() {
        // given
        Participant participant = new Participant("HORSE", BigInteger.valueOf(10), List.of(BigInteger.valueOf(5)));

        // when
        Optional<Fraction> totalTime = participant.totalTime(2, LOOP_LENGTH_METERS);

        // then
        assertEquals(Fraction.of(500, 3), totalTime.orElseThrow());
    }

    @Test
    void shouldComputeExactTotalTimeAvoidingDoubleRoundingError() {
        // given
        Participant speedsUpThenSlowsDown = new Participant("A", BigInteger.ONE,
                List.of(BigInteger.ZERO, BigInteger.TWO));
        Participant slowsDownThenSpeedsUp = new Participant("B", BigInteger.valueOf(3),
                List.of(BigInteger.valueOf(-2), BigInteger.ZERO));

        // when
        Fraction timeA = speedsUpThenSlowsDown.totalTime(3, LOOP_LENGTH_METERS).orElseThrow();
        Fraction timeB = slowsDownThenSpeedsUp.totalTime(3, LOOP_LENGTH_METERS).orElseThrow();

        // then
        assertEquals(0, timeA.compareTo(timeB));
    }

    @Test
    void shouldReturnEmptyWhenSpeedDropsToZeroOrBelow() {
        // given
        Participant participant = new Participant("HORSE", BigInteger.valueOf(10), List.of(BigInteger.valueOf(-10)));

        // when
        Optional<Fraction> totalTime = participant.totalTime(2, LOOP_LENGTH_METERS);

        // then
        assertTrue(totalTime.isEmpty());
    }
}
