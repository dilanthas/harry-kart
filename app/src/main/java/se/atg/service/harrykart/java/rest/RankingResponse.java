package se.atg.service.harrykart.java.rest;

import se.atg.service.harrykart.java.domain.FinishedParticipant;

import java.util.List;
import java.util.stream.IntStream;

public record RankingResponse(List<Entry> ranking) {

    static RankingResponse from(List<FinishedParticipant> finishers) {
        List<Entry> ranking = IntStream.range(0, finishers.size())
                .mapToObj(index -> new Entry(index + 1, finishers.get(index).participant().name()))
                .toList();
        return new RankingResponse(ranking);
    }

    public record Entry(int position, String horse) {
    }
}
