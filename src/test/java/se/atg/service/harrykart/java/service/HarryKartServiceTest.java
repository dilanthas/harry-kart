package se.atg.service.harrykart.java.service;

import org.junit.jupiter.api.Test;
import se.atg.service.harrykart.java.domain.FinishedParticipant;
import se.atg.service.harrykart.java.domain.Participant;
import se.atg.service.harrykart.java.domain.Race;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HarryKartServiceTest {

    private final HarryKartService service = new HarryKartService();

    @Test
    void shouldReturnOnlyTopThreeFinishersSortedByTime() {
        // given
        List<Participant> participants = List.of(
                new Participant("A", 10.0, List.of()),
                new Participant("B", 20.0, List.of()),
                new Participant("C", 15.0, List.of()),
                new Participant("D", 30.0, List.of())
        );
        Race race = new Race(1, participants);

        // when
        List<FinishedParticipant> top = service.play(race);

        // then
        assertEquals(3, top.size());
        assertEquals("D", top.get(0).participant().name());
        assertEquals("B", top.get(1).participant().name());
        assertEquals("C", top.get(2).participant().name());
    }

    @Test
    void shouldReturnFewerThanThreeWhenFewerParticipantsFinish() {
        // given
        List<Participant> participants = List.of(
                new Participant("A", 10.0, List.of(-10.0)),
                new Participant("B", 10.0, List.of(-10.0)),
                new Participant("C", 10.0, List.of())
        );
        Race race = new Race(2, participants);

        // when
        List<FinishedParticipant> top = service.play(race);

        // then
        assertEquals(1, top.size());
        assertEquals("C", top.get(0).participant().name());
    }
}
