package se.atg.service.harrykart.java.domain;

import org.springframework.stereotype.Component;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.generated.LaneType;
import se.atg.service.harrykart.java.generated.LoopType;
import se.atg.service.harrykart.java.generated.ParticipantType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Component
public class HarryKartRequestMapper {

    public Race toDomain(HarryKartType input) {
        int numberOfLoops = input.getNumberOfLoops().intValue();
        PowerUpAdjustments adjustments = PowerUpAdjustments.from(input);
        List<Participant> participants = toParticipants(input.getStartList().getParticipant(), numberOfLoops, adjustments);

        return new Race(numberOfLoops, participants);
    }

    private List<Participant> toParticipants(List<ParticipantType> participants, int numberOfLoops, PowerUpAdjustments adjustments) {
        return participants.stream()
                .map(participant -> toParticipant(participant, numberOfLoops, adjustments))
                .toList();
    }

    private Participant toParticipant(ParticipantType participant, int numberOfLoops, PowerUpAdjustments adjustments) {
        int lane = participant.getLane().intValue();
        List<Double> powerUpsByLoop = powerUpsByLoop(numberOfLoops, lane, adjustments);

        return new Participant(participant.getName(), participant.getBaseSpeed().doubleValue(), powerUpsByLoop);
    }

    private List<Double> powerUpsByLoop(int numberOfLoops, int lane, PowerUpAdjustments adjustments) {
        return IntStream.range(1, numberOfLoops)
                .mapToObj(loopNumber -> adjustments.speedAdjustmentFor(loopNumber, lane))
                .toList();
    }

    private record PowerUpAdjustments(Map<Integer, Map<Integer, Double>> adjustmentByLoopNumberThenLane) {

        static PowerUpAdjustments from(HarryKartType input) {
            Map<Integer, Map<Integer, Double>> byLoopThenLane = new HashMap<>();
            for (LoopType loop : input.getPowerUps().getLoop()) {
                Map<Integer, Double> byLane = new HashMap<>();
                for (LaneType lane : loop.getLane()) {
                    byLane.put(lane.getNumber().intValue(), lane.getValue().doubleValue());
                }
                byLoopThenLane.put(loop.getNumber().intValue(), byLane);
            }
            return new PowerUpAdjustments(byLoopThenLane);
        }

        double speedAdjustmentFor(int loopNumber, int lane) {
            return adjustmentByLoopNumberThenLane.getOrDefault(loopNumber, Map.of()).getOrDefault(lane, 0.0);
        }
    }
}
