package se.atg.service.harrykart.java.domain;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RaceTest {

    @Test
    void shouldReturnFinishersSortedByTimeExcludingThoseWhoDidNotFinish() {
        // given
        Participant fast = new Participant("FAST", BigInteger.valueOf(20), List.of());
        Participant slow = new Participant("SLOW", BigInteger.valueOf(10), List.of());
        Participant dnf = new Participant("DNF", BigInteger.valueOf(10), List.of(BigInteger.valueOf(-10)));
        Race race = new Race(2, List.of(slow, fast, dnf));

        // when
        List<FinishedParticipant> finishers = race.start().finishers();

        // then
        assertEquals(2, finishers.size());
        assertEquals("FAST", finishers.get(0).participant().name());
        assertEquals("SLOW", finishers.get(1).participant().name());
    }

    @Test
    void shouldKeepStartListOrderForAnExactTie() {
        // given
        Participant speedsUpThenSlowsDown = new Participant("A", BigInteger.ONE,
                List.of(BigInteger.ZERO, BigInteger.TWO));
        Participant slowsDownThenSpeedsUp = new Participant("B", BigInteger.valueOf(3),
                List.of(BigInteger.valueOf(-2), BigInteger.ZERO));
        Race race = new Race(3, List.of(speedsUpThenSlowsDown, slowsDownThenSpeedsUp));

        // when
        List<FinishedParticipant> finishers = race.start().finishers();

        // then
        assertEquals("A", finishers.get(0).participant().name());
        assertEquals("B", finishers.get(1).participant().name());
    }
}
