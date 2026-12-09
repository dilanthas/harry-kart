package se.atg.service.harrykart.java.domain;

import org.springframework.stereotype.Component;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.generated.LaneType;
import se.atg.service.harrykart.java.generated.LoopType;
import se.atg.service.harrykart.java.generated.ParticipantType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class HarryKartRequestMapper {

    public Race toRace(HarryKartType input) {
        int numberOfLoops = input.getNumberOfLoops().intValue();
        Map<Integer, Map<Integer, Double>> adjustmentsByLoop = adjustmentsByLoop(input);

        List<Participant> participants = new ArrayList<>();
        for (ParticipantType participant : input.getStartList().getParticipant()) {
            participants.add(toParticipant(participant, numberOfLoops, adjustmentsByLoop));
        }

        return new Race(numberOfLoops, participants);
    }

    private Participant toParticipant(ParticipantType participant, int numberOfLoops,
                                       Map<Integer, Map<Integer, Double>> adjustmentsByLoop) {
        int lane = participant.getLane().intValue();

        List<Double> powerUpsByLoop = new ArrayList<>();
        for (int loopNumber = 1; loopNumber < numberOfLoops; loopNumber++) {
            Double adjustment = adjustmentsByLoop.getOrDefault(loopNumber, Map.of()).get(lane);
            powerUpsByLoop.add(adjustment == null ? 0.0 : adjustment);
        }

        return new Participant(participant.getName(), participant.getBaseSpeed().doubleValue(), powerUpsByLoop);
    }

    private Map<Integer, Map<Integer, Double>> adjustmentsByLoop(HarryKartType input) {
        Map<Integer, Map<Integer, Double>> adjustmentsByLoop = new HashMap<>();
        for (LoopType loop : input.getPowerUps().getLoop()) {
            Map<Integer, Double> adjustmentsByLane = new HashMap<>();
            for (LaneType lane : loop.getLane()) {
                adjustmentsByLane.put(lane.getNumber().intValue(), lane.getValue().doubleValue());
            }
            adjustmentsByLoop.put(loop.getNumber().intValue(), adjustmentsByLane);
        }
        return adjustmentsByLoop;
    }
}
