package se.atg.service.harrykart.java.testsupport;

import se.atg.service.harrykart.java.generated.HarryKartType;
import se.atg.service.harrykart.java.generated.LaneType;
import se.atg.service.harrykart.java.generated.LoopType;
import se.atg.service.harrykart.java.generated.ParticipantType;
import se.atg.service.harrykart.java.generated.PowerUpsType;
import se.atg.service.harrykart.java.generated.StartListType;

import java.math.BigInteger;
import java.util.Map;

public class HarryKartRequestBuilder {

    private final HarryKartType request = new HarryKartType();
    private final StartListType startList = new StartListType();
    private final PowerUpsType powerUps = new PowerUpsType();

    public HarryKartRequestBuilder() {
        request.setStartList(startList);
        request.setPowerUps(powerUps);
    }

    public HarryKartRequestBuilder numberOfLoops(int numberOfLoops) {
        request.setNumberOfLoops(BigInteger.valueOf(numberOfLoops));
        return this;
    }

    public HarryKartRequestBuilder participant(int lane, String name, int baseSpeed) {
        ParticipantType participant = new ParticipantType();
        participant.setLane(BigInteger.valueOf(lane));
        participant.setName(name);
        participant.setBaseSpeed(BigInteger.valueOf(baseSpeed));
        startList.getParticipant().add(participant);
        return this;
    }

    public HarryKartRequestBuilder loop(int loopNumber, Map<Integer, Integer> adjustmentByLane) {
        LoopType loop = new LoopType();
        loop.setNumber(BigInteger.valueOf(loopNumber));
        adjustmentByLane.forEach((lane, adjustment) -> {
            LaneType laneType = new LaneType();
            laneType.setNumber(BigInteger.valueOf(lane));
            laneType.setValue(BigInteger.valueOf(adjustment));
            loop.getLane().add(laneType);
        });
        powerUps.getLoop().add(loop);
        return this;
    }

    public HarryKartType build() {
        return request;
    }
}
