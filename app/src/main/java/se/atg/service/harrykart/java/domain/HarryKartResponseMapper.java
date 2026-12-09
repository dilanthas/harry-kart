package se.atg.service.harrykart.java.domain;

import org.springframework.stereotype.Component;
import se.atg.service.harrykart.java.generated.ErrorResponseType;
import se.atg.service.harrykart.java.generated.RankingEntryType;
import se.atg.service.harrykart.java.generated.RankingResultType;

import java.util.List;
import java.util.stream.IntStream;

@Component
public class HarryKartResponseMapper {

    public RankingResultType toRankingResult(List<FinishedParticipant> finishers) {
        List<RankingEntryType> entries = IntStream.range(0, finishers.size())
                .mapToObj(i -> toEntry(i + 1, finishers.get(i)))
                .toList();

        RankingResultType rankingResult = new RankingResultType();
        rankingResult.getRanking().addAll(entries);
        return rankingResult;
    }

    private RankingEntryType toEntry(int position, FinishedParticipant finisher) {
        RankingEntryType entry = new RankingEntryType();
        entry.setPosition(position);
        entry.setHorse(finisher.participant().name());
        return entry;
    }

    public ErrorResponseType toErrorResponse(List<String> errors) {
        ErrorResponseType errorResponse = new ErrorResponseType();
        errorResponse.getErrors().addAll(errors);
        return errorResponse;
    }
}
