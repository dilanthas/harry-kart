package se.atg.service.harrykart.java.service;

import org.springframework.stereotype.Service;
import se.atg.service.harrykart.java.domain.FinishedParticipant;
import se.atg.service.harrykart.java.domain.Race;

import java.util.List;

@Service
public class HarryKartService {

    private static final int RANKED_POSITIONS = 3;

    public List<FinishedParticipant> play(Race race) {
        return race.start().finishers().stream()
                .limit(RANKED_POSITIONS)
                .toList();
    }
}
