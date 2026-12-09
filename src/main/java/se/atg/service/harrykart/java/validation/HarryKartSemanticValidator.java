package se.atg.service.harrykart.java.validation;

import org.springframework.stereotype.Component;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.generated.LaneType;
import se.atg.service.harrykart.java.generated.LoopType;
import se.atg.service.harrykart.java.generated.ParticipantType;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Checks that values which are known to be present (see HarryKartStructuralValidator)
 * are also sensible: ranges, counts, uniqueness, and cross-references between loops and lanes.
 */
@Component
public class HarryKartSemanticValidator {

    private static final int MIN_PARTICIPANTS = 4;
    private static final int MAX_PARTICIPANTS = 100;
    private static final int MAX_NUMBER_OF_LOOPS = 100;

    public List<String> validate(HarryKartType input) {
        List<ParticipantType> participants = input.getStartList().getParticipant();
        List<LoopType> loops = input.getPowerUps().getLoop();
        Set<Integer> participantLanes = lanesOf(participants);

        List<String> errors = new ArrayList<>();
        errors.addAll(validateNumberOfLoops(input.getNumberOfLoops()));
        errors.addAll(validateParticipantCount(participants));
        errors.addAll(validateParticipants(participants));
        errors.addAll(validateLoopCount(loops, input.getNumberOfLoops()));
        errors.addAll(validateLoops(loops, participantLanes));
        return errors;
    }

    private List<String> validateNumberOfLoops(BigInteger numberOfLoops) {
        if (!isPositive(numberOfLoops)) {
            return List.of("numberOfLoops must be a positive integer");
        }
        if (numberOfLoops.compareTo(BigInteger.valueOf(MAX_NUMBER_OF_LOOPS)) > 0) {
            return List.of("numberOfLoops must be at most " + MAX_NUMBER_OF_LOOPS
                    + ", but found " + numberOfLoops);
        }
        return List.of();
    }

    private List<String> validateParticipantCount(List<ParticipantType> participants) {
        if (participants.size() < MIN_PARTICIPANTS) {
            return List.of("startList must contain at least " + MIN_PARTICIPANTS
                    + " participants, but found " + participants.size());
        }
        if (participants.size() > MAX_PARTICIPANTS) {
            return List.of("startList must contain at most " + MAX_PARTICIPANTS
                    + " participants, but found " + participants.size());
        }
        return List.of();
    }

    private List<String> validateParticipants(List<ParticipantType> participants) {
        List<String> errors = new ArrayList<>();
        Set<Integer> seenLanes = new HashSet<>();
        Set<String> seenNames = new HashSet<>();
        for (int i = 0; i < participants.size(); i++) {
            errors.addAll(validateParticipant(i, participants.get(i), seenLanes, seenNames));
        }
        return errors;
    }

    private List<String> validateParticipant(int index, ParticipantType participant, Set<Integer> seenLanes, Set<String> seenNames) {
        List<String> errors = new ArrayList<>();
        String prefix = "participant[" + index + "]";

        if (!isPositive(participant.getLane())) {
            errors.add(prefix + ".lane must be a positive integer");
        } else if (!seenLanes.add(participant.getLane().intValue())) {
            errors.add(prefix + ".lane " + participant.getLane() + " is a duplicate - each participant must have a unique lane");
        }

        if (participant.getName().isBlank()) {
            errors.add(prefix + ".name must not be blank");
        } else if (!seenNames.add(participant.getName())) {
            errors.add(prefix + ".name '" + participant.getName() + "' is a duplicate - each participant must be unique");
        }

        if (!isPositive(participant.getBaseSpeed())) {
            errors.add(prefix + ".baseSpeed must be a positive integer");
        }

        return errors;
    }

    private List<String> validateLoopCount(List<LoopType> loops, BigInteger numberOfLoops) {
        if (!isPositive(numberOfLoops)) {
            return List.of();
        }
        int expectedLoopCount = numberOfLoops.intValue() - 1;
        if (loops.size() == expectedLoopCount) {
            return List.of();
        }
        return List.of("powerUps must contain exactly " + expectedLoopCount
                + " loop(s) for numberOfLoops=" + numberOfLoops + ", but found " + loops.size());
    }

    private List<String> validateLoops(List<LoopType> loops, Set<Integer> participantLanes) {
        List<String> errors = new ArrayList<>();
        Set<Integer> seenLoopNumbers = new HashSet<>();
        for (int i = 0; i < loops.size(); i++) {
            errors.addAll(validateLoop(i, loops.get(i), participantLanes, seenLoopNumbers));
        }
        return errors;
    }

    private List<String> validateLoop(int index, LoopType loop, Set<Integer> participantLanes, Set<Integer> seenLoopNumbers) {
        List<String> errors = new ArrayList<>();
        String prefix = "powerUps.loop[" + index + "]";

        if (!isPositive(loop.getNumber())) {
            errors.add(prefix + ".number must be a positive integer");
        } else if (!seenLoopNumbers.add(loop.getNumber().intValue())) {
            errors.add(prefix + ".number " + loop.getNumber() + " is a duplicate loop number");
        }

        Set<Integer> seenLaneNumbers = new HashSet<>();
        List<LaneType> lanes = loop.getLane();
        for (int j = 0; j < lanes.size(); j++) {
            errors.addAll(validateLane(prefix, j, lanes.get(j), loop.getNumber(), participantLanes, seenLaneNumbers));
        }

        if (!participantLanes.isEmpty() && !seenLaneNumbers.equals(participantLanes)) {
            errors.add(prefix + " must contain exactly one lane entry for every declared participant lane "
                    + participantLanes + ", but found " + seenLaneNumbers);
        }

        return errors;
    }

    private List<String> validateLane(String loopPrefix, int index, LaneType lane, BigInteger loopNumber,
                                       Set<Integer> participantLanes, Set<Integer> seenLaneNumbers) {
        List<String> errors = new ArrayList<>();
        String prefix = loopPrefix + ".lane[" + index + "]";

        if (!isPositive(lane.getNumber())) {
            errors.add(prefix + ".number must be a positive integer");
            return errors;
        }

        if (!seenLaneNumbers.add(lane.getNumber().intValue())) {
            errors.add(prefix + ".number " + lane.getNumber() + " is a duplicate within loop " + loopNumber);
        }

        if (!participantLanes.isEmpty() && !participantLanes.contains(lane.getNumber().intValue())) {
            errors.add(prefix + ".number " + lane.getNumber() + " does not match any declared participant lane");
        }

        return errors;
    }

    private static Set<Integer> lanesOf(List<ParticipantType> participants) {
        Set<Integer> lanes = new HashSet<>();
        for (ParticipantType participant : participants) {
            if (isPositive(participant.getLane())) {
                lanes.add(participant.getLane().intValue());
            }
        }
        return lanes;
    }

    private static boolean isPositive(BigInteger value) {
        return value.signum() > 0;
    }
}
