package se.atg.service.harrykart.java.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RaceTest {

    @Test
    void shouldReturnFinishersSortedByTimeExcludingThoseWhoDidNotFinish() {
        // given
        Participant fast = new Participant("FAST", 20.0, List.of());
        Participant slow = new Participant("SLOW", 10.0, List.of());
        Participant dnf = new Participant("DNF", 10.0, List.of(-10.0));
        Race race = new Race(2, List.of(slow, fast, dnf));

        // when
        List<FinishedParticipant> finishers = race.start().finishers();

        // then
        assertEquals(2, finishers.size());
        assertEquals("FAST", finishers.get(0).participant().name());
        assertEquals("SLOW", finishers.get(1).participant().name());
    }
}
