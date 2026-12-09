package se.atg.service.harrykart.java.domain;

import java.util.ArrayList;
import java.util.List;

public record Race(int numberOfLoops, List<Participant> participants) {

    private static final double LOOP_LENGTH_METERS = 1000.0;

    public RaceResult start() {
        List<FinishedParticipant> finishers = new ArrayList<>();
        for (Participant participant : participants) {
            participant.totalTime(numberOfLoops, LOOP_LENGTH_METERS)
                    .ifPresent(time -> finishers.add(new FinishedParticipant(participant, time)));
        }
        return new RaceResult(finishers);
    }
}
