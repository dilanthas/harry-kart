package se.atg.service.harrykart.java.validation;

import org.springframework.stereotype.Component;
import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.generated.LaneType;
import se.atg.service.harrykart.java.generated.LoopType;
import se.atg.service.harrykart.java.generated.ParticipantType;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks only that every field the schema marks as required is actually present (non-null).
 * No range, uniqueness, or cross-reference rules here - see HarryKartSemanticValidator for those.
 */
@Component
public class HarryKartStructuralValidator {

    public List<String> validate(HarryKartType input) {
        List<String> errors = new ArrayList<>();

        if (input.getNumberOfLoops() == null) {
            errors.add("numberOfLoops is required");
        }

        if (input.getStartList() == null) {
            errors.add("startList is required");
        } else {
            errors.addAll(validateParticipants(input.getStartList().getParticipant()));
        }

        if (input.getPowerUps() == null) {
            errors.add("powerUps is required");
        } else {
            errors.addAll(validateLoops(input.getPowerUps().getLoop()));
        }

        return errors;
    }

    private List<String> validateParticipants(List<ParticipantType> participants) {
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < participants.size(); i++) {
            errors.addAll(validateParticipant(i, participants.get(i)));
        }
        return errors;
    }

    private List<String> validateParticipant(int index, ParticipantType participant) {
        List<String> errors = new ArrayList<>();
        String prefix = "participant[" + index + "]";

        if (participant.getLane() == null) {
            errors.add(prefix + ".lane is required");
        }
        if (participant.getName() == null) {
            errors.add(prefix + ".name is required");
        }
        if (participant.getBaseSpeed() == null) {
            errors.add(prefix + ".baseSpeed is required");
        }

        return errors;
    }

    private List<String> validateLoops(List<LoopType> loops) {
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < loops.size(); i++) {
            errors.addAll(validateLoop(i, loops.get(i)));
        }
        return errors;
    }

    private List<String> validateLoop(int index, LoopType loop) {
        List<String> errors = new ArrayList<>();
        String prefix = "powerUps.loop[" + index + "]";

        if (loop.getNumber() == null) {
            errors.add(prefix + ".number is required");
        }

        List<LaneType> lanes = loop.getLane();
        for (int j = 0; j < lanes.size(); j++) {
            errors.addAll(validateLane(prefix, j, lanes.get(j)));
        }

        return errors;
    }

    private List<String> validateLane(String loopPrefix, int index, LaneType lane) {
        List<String> errors = new ArrayList<>();
        String prefix = loopPrefix + ".lane[" + index + "]";

        if (lane.getNumber() == null) {
            errors.add(prefix + ".number is required");
        }
        if (lane.getValue() == null) {
            errors.add(prefix + " is missing its power-up/down value");
        }

        return errors;
    }
}
