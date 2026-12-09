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
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Checks that values which are known to be present (see HarryKartStructuralValidator)
 * are also sensible: ranges, counts, uniqueness, and cross-references between loops and lanes.
 *
 * Every field that later gets converted via BigInteger.intValue() (lane/loop numbers, used as
 * Set/Map keys) must be bound-checked here using native BigInteger comparisons BEFORE that
 * conversion ever happens, anywhere - intValue() silently truncates to the low-order 32 bits
 * for a BigInteger outside the int range, so an unbounded value like 4294967297 would otherwise
 * wrap around to 1 and be indistinguishable from a legitimately declared lane/loop numbered 1.
 */
@Component
public class HarryKartSemanticValidator {

    private static final int MIN_PARTICIPANTS = 4;
    private static final int MAX_PARTICIPANTS = 100;
    private static final int MAX_NUMBER_OF_LOOPS = 100;
    private static final int MAX_LANE_NUMBER = 100;

    public List<String> validate(HarryKartType input) {
        List<ParticipantType> participants = input.getStartList().getParticipant();
        List<LoopType> loops = input.getPowerUps().getLoop();
        Set<Integer> participantLanes = lanesOf(participants);

        List<String> errors = new ArrayList<>();
        errors.addAll(validateNumberOfLoops(input.getNumberOfLoops()));
        errors.addAll(validateParticipantCount(participants));
        errors.addAll(validateParticipants(participants));
        errors.addAll(validateLoopNumbers(loops, input.getNumberOfLoops()));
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

        if (!isValidIndex(participant.getLane(), MAX_LANE_NUMBER)) {
            errors.add(prefix + ".lane must be a positive integer no greater than " + MAX_LANE_NUMBER);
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

    private List<String> validateLoopNumbers(List<LoopType> loops, BigInteger numberOfLoops) {
        if (!isPositive(numberOfLoops)) {
            return List.of();
        }

        Set<Integer> expectedLoopNumbers = IntStream.range(1, numberOfLoops.intValue())
                .boxed()
                .collect(Collectors.toSet());
        Set<Integer> actualLoopNumbers = loops.stream()
                .map(LoopType::getNumber)
                .filter(number -> isValidIndex(number, MAX_NUMBER_OF_LOOPS))
                .map(BigInteger::intValue)
                .collect(Collectors.toSet());

        if (actualLoopNumbers.equals(expectedLoopNumbers)) {
            return List.of();
        }
        return List.of("powerUps must contain exactly one loop for each of " + expectedLoopNumbers
                + ", but found " + actualLoopNumbers);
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

        if (!isValidIndex(loop.getNumber(), MAX_NUMBER_OF_LOOPS)) {
            errors.add(prefix + ".number must be a positive integer no greater than " + MAX_NUMBER_OF_LOOPS);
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

        if (!isValidIndex(lane.getNumber(), MAX_LANE_NUMBER)) {
            errors.add(prefix + ".number must be a positive integer no greater than " + MAX_LANE_NUMBER);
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
            if (isValidIndex(participant.getLane(), MAX_LANE_NUMBER)) {
                lanes.add(participant.getLane().intValue());
            }
        }
        return lanes;
    }

    private static boolean isPositive(BigInteger value) {
        return value.signum() > 0;
    }

    private static boolean isValidIndex(BigInteger value, int max) {
        return value.signum() > 0 && value.compareTo(BigInteger.valueOf(max)) <= 0;
    }
}
