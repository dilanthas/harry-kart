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

@Component
public class HarryKartRequestValidator {

    private static final int MAX_PARTICIPANTS = 100;
    private static final int MAX_NUMBER_OF_LOOPS = 100;
    private static final int MAX_LANE_NUMBER = 100;
    private static final int MAX_SPEED_METERS_PER_SECOND = 1_000_000;
    private static final int MAX_ERRORS = 50;

    public void validate(HarryKartType input) {
        List<ParticipantType> participants = input.getStartList().getParticipant();
        List<LoopType> loops = input.getPowerUps().getLoop();

        List<String> errors = new ArrayList<>();
        errors.addAll(validateNumberOfLoops(input.getNumberOfLoops()));
        errors.addAll(validateParticipants(participants));
        errors.addAll(validatePowerUps(loops, input.getNumberOfLoops(), lanesOf(participants)));

        if (!errors.isEmpty()) {
            throw new HarryKartValidationException(capErrors(errors));
        }
    }

    private static List<String> capErrors(List<String> errors) {
        if (errors.size() <= MAX_ERRORS) {
            return errors;
        }
        List<String> capped = new ArrayList<>(errors.subList(0, MAX_ERRORS));
        capped.add("... and " + (errors.size() - MAX_ERRORS) + " more error(s) were omitted.");
        return capped;
    }

    private List<String> validateNumberOfLoops(BigInteger numberOfLoops) {
        if (isNotPositive(numberOfLoops)) {
            return List.of("numberOfLoops must be a positive integer");
        }
        if (numberOfLoops.compareTo(BigInteger.valueOf(MAX_NUMBER_OF_LOOPS)) > 0) {
            return List.of("numberOfLoops must be at most " + MAX_NUMBER_OF_LOOPS
                    + ", but found " + numberOfLoops);
        }
        return List.of();
    }

    private List<String> validateParticipants(List<ParticipantType> participants) {
        if (participants.size() > MAX_PARTICIPANTS) {
            return List.of("startList must contain at most " + MAX_PARTICIPANTS
                    + " participants, but found " + participants.size());
        }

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
            errors.add(prefix + ".lane must be between 1 and " + MAX_LANE_NUMBER);
        } else if (!seenLanes.add(participant.getLane().intValue())) {
            errors.add(prefix + ".lane " + participant.getLane() + " is a duplicate - each participant must have a unique lane");
        }

        if (participant.getName().isBlank()) {
            errors.add(prefix + ".name must not be blank");
        } else if (!seenNames.add(participant.getName())) {
            errors.add(prefix + ".name '" + participant.getName() + "' is a duplicate - each participant must be unique");
        }

        if (!isValidIndex(participant.getBaseSpeed(), MAX_SPEED_METERS_PER_SECOND)) {
            errors.add(prefix + ".baseSpeed must be between 1 and " + MAX_SPEED_METERS_PER_SECOND);
        }

        return errors;
    }

    private List<String> validatePowerUps(List<LoopType> loops, BigInteger numberOfLoops, Set<Integer> participantLanes) {
        if (loops.size() > MAX_NUMBER_OF_LOOPS) {
            return List.of("powerUps must contain at most " + MAX_NUMBER_OF_LOOPS
                    + " loops, but found " + loops.size());
        }

        List<String> errors = new ArrayList<>(validateLoopNumbers(loops, numberOfLoops));

        Set<Integer> seenLoopNumbers = new HashSet<>();
        for (int i = 0; i < loops.size(); i++) {
            errors.addAll(validateLoop(i, loops.get(i), participantLanes, seenLoopNumbers));
        }

        return errors;
    }

    private List<String> validateLoopNumbers(List<LoopType> loops, BigInteger numberOfLoops) {
        if (!isValidIndex(numberOfLoops, MAX_NUMBER_OF_LOOPS)) {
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

    private List<String> validateLoop(int index, LoopType loop, Set<Integer> participantLanes, Set<Integer> seenLoopNumbers) {
        List<String> errors = new ArrayList<>();
        String prefix = "powerUps.loop[" + index + "]";

        if (!isValidIndex(loop.getNumber(), MAX_NUMBER_OF_LOOPS)) {
            errors.add(prefix + ".number must be between 1 and " + MAX_NUMBER_OF_LOOPS);
        } else if (!seenLoopNumbers.add(loop.getNumber().intValue())) {
            errors.add(prefix + ".number " + loop.getNumber() + " is a duplicate loop number");
        }

        List<LaneType> lanes = loop.getLane();
        if (lanes.size() > MAX_PARTICIPANTS) {
            errors.add(prefix + " must contain at most " + MAX_PARTICIPANTS
                    + " lane entries, but found " + lanes.size());
            return errors;
        }

        Set<Integer> seenLaneNumbers = new HashSet<>();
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

        if (!isWithinMagnitude(lane.getValue(), MAX_SPEED_METERS_PER_SECOND)) {
            errors.add(prefix + ".value must be between -" + MAX_SPEED_METERS_PER_SECOND
                    + " and " + MAX_SPEED_METERS_PER_SECOND);
        }

        if (!isValidIndex(lane.getNumber(), MAX_LANE_NUMBER)) {
            errors.add(prefix + ".number must be between 1 and " + MAX_LANE_NUMBER);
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

    private static boolean isNotPositive(BigInteger value) {
        return value.signum() <= 0;
    }

    private static boolean isValidIndex(BigInteger value, int max) {
        return value.signum() > 0 && value.compareTo(BigInteger.valueOf(max)) <= 0;
    }

    private static boolean isWithinMagnitude(BigInteger value, int max) {
        return value.abs().compareTo(BigInteger.valueOf(max)) <= 0;
    }
}
