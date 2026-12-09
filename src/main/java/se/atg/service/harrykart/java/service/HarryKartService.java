package se.atg.service.harrykart.java.service;

import org.springframework.stereotype.Service;
import se.atg.service.harrykart.java.domain.FinishedParticipant;
import se.atg.service.harrykart.java.domain.Race;
import se.atg.service.harrykart.java.domain.RaceResult;
import se.atg.service.harrykart.java.model.RankingEntry;
import se.atg.service.harrykart.java.model.RankingResult;

import java.util.ArrayList;
import java.util.List;

@Service
public class HarryKartService {

    private static final int RANKED_POSITIONS = 3;

    public RankingResult play(Race race) {
        RaceResult result = race.start();
        List<FinishedParticipant> finishers = result.finishers();

        List<RankingEntry> ranking = new ArrayList<>();
        for (int i = 0; i < Math.min(RANKED_POSITIONS, finishers.size()); i++) {
            ranking.add(new RankingEntry(i + 1, finishers.get(i).participant().name()));
        }

        return new RankingResult(ranking);
    }
}
