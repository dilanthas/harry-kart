package se.atg.service.harrykart.java.rest;

import org.apache.commons.math3.fraction.BigFraction;
import org.junit.jupiter.api.Test;
import se.atg.service.harrykart.java.domain.FinishedParticipant;
import se.atg.service.harrykart.java.domain.Participant;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RankingResponseTest {

    @Test
    void shouldAssignOneBasedPositionsInGivenOrder() {
        // given
        List<FinishedParticipant> finishers = List.of(
                new FinishedParticipant(new Participant("FIRST", 10, List.of()), new BigFraction(100)),
                new FinishedParticipant(new Participant("SECOND", 10, List.of()), new BigFraction(150))
        );

        // when
        RankingResponse result = RankingResponse.from(finishers);

        // then
        assertEquals(1, result.ranking().get(0).position());
        assertEquals("FIRST", result.ranking().get(0).horse());
        assertEquals(2, result.ranking().get(1).position());
        assertEquals("SECOND", result.ranking().get(1).horse());
    }
}
