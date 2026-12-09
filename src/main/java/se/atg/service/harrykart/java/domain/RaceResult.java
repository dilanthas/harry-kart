package se.atg.service.harrykart.java.domain;

import java.util.Comparator;
import java.util.List;

public record RaceResult(List<FinishedParticipant> finishers) {

    public RaceResult {
        finishers = finishers.stream()
                .sorted(Comparator.comparingDouble(FinishedParticipant::time))
                .toList();
    }
}
