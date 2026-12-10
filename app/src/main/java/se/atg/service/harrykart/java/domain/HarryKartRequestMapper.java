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
        PowerUpAdjustments adjustments = PowerUpAdjustments.from(input.getPowerUps().getLoop());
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
        List<Long> powerUpsByLoop = powerUpsByLoop(numberOfLoops, lane, adjustments);

        return new Participant(participant.getName(), participant.getBaseSpeed().longValue(), powerUpsByLoop);
    }

    private List<Long> powerUpsByLoop(int numberOfLoops, int lane, PowerUpAdjustments adjustments) {
        return IntStream.range(1, numberOfLoops)
                .mapToObj(loopNumber -> adjustments.speedAdjustmentFor(loopNumber, lane))
                .toList();
    }

    private record PowerUpAdjustments(Map<Integer, Map<Integer, Long>> adjustmentByLoopNumberThenLane) {

        static PowerUpAdjustments from(List<LoopType> loops) {
            Map<Integer, Map<Integer, Long>> byLoopThenLane = HashMap.newHashMap(loops.size());
            for (LoopType loop : loops) {
                var lanes = loop.getLane();
                Map<Integer, Long> byLane = HashMap.newHashMap(lanes.size());
                for (LaneType lane : lanes) {
                    byLane.put(lane.getNumber().intValue(), lane.getValue().longValue());
                }
                byLoopThenLane.put(loop.getNumber().intValue(), byLane);
            }
            return new PowerUpAdjustments(byLoopThenLane);
        }

        long speedAdjustmentFor(int loopNumber, int lane) {
            Map<Integer, Long> byLane = adjustmentByLoopNumberThenLane.get(loopNumber);
            if (byLane == null || !byLane.containsKey(lane)) {
                throw new IllegalStateException("No power-up adjustment found for loop " + loopNumber
                        + ", lane " + lane);
            }
            return byLane.get(lane);
        }
    }
}
