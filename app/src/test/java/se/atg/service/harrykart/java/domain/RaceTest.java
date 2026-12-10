package se.atg.service.harrykart.java.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RaceTest {

    @Test
    void shouldReturnFinishersSortedByTimeExcludingThoseWhoDidNotFinish() {
        // given
        Participant fast = new Participant("FAST", 20, List.of());
        Participant slow = new Participant("SLOW", 10, List.of());
        Participant dnf = new Participant("DNF", 10, List.of(-10L));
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
        Participant speedsUpThenSlowsDown = new Participant("A", 1, List.of(0L, 2L));
        Participant slowsDownThenSpeedsUp = new Participant("B", 3, List.of(-2L, 0L));
        Race race = new Race(3, List.of(speedsUpThenSlowsDown, slowsDownThenSpeedsUp));

        // when
        List<FinishedParticipant> finishers = race.start().finishers();

        // then
        assertEquals("A", finishers.get(0).participant().name());
        assertEquals("B", finishers.get(1).participant().name());
    }
}
