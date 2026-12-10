package se.atg.service.harrykart.java.domain;

import org.junit.jupiter.api.Test;
import se.atg.service.harrykart.java.generated.ErrorResponseType;
import se.atg.service.harrykart.java.generated.RankingResultType;

import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HarryKartResponseMapperTest {

    private final HarryKartResponseMapper mapper = new HarryKartResponseMapper();

    @Test
    void shouldAssignOneBasedPositionsInGivenOrder() {
        // given
        List<FinishedParticipant> finishers = List.of(
                new FinishedParticipant(new Participant("FIRST", BigInteger.TEN, List.of()), Fraction.whole(100)),
                new FinishedParticipant(new Participant("SECOND", BigInteger.TEN, List.of()), Fraction.whole(150))
        );

        // when
        RankingResultType result = mapper.toRankingResult(finishers);

        // then
        assertEquals(1, result.getRanking().get(0).getPosition());
        assertEquals("FIRST", result.getRanking().get(0).getHorse());
        assertEquals(2, result.getRanking().get(1).getPosition());
        assertEquals("SECOND", result.getRanking().get(1).getHorse());
    }

    @Test
    void shouldWrapErrorMessagesInErrorResponse() {
        // given
        List<String> errors = List.of("numberOfLoops is required");

        // when
        ErrorResponseType response = mapper.toErrorResponse(errors);

        // then
        assertEquals(errors, response.getErrors());
    }
}
