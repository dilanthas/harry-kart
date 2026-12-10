package se.atg.service.harrykart.java.domain;

import org.apache.commons.math3.fraction.BigFraction;

import java.util.List;
import java.util.Optional;

public record Participant(String name, long baseSpeedInMPS, List<Long> powerUpsByLoop) {

    public Optional<BigFraction> totalTime(int numberOfLoops, long loopLengthMeters) {
        long speed = baseSpeedInMPS;
        BigFraction totalTime = BigFraction.ZERO;
        for (int i = 0; i < numberOfLoops; i++) {
            if (speed <= 0) return Optional.empty();

            totalTime = totalTime.add(new BigFraction(loopLengthMeters, speed));
            if (i < powerUpsByLoop.size()) {
                speed += powerUpsByLoop.get(i);
            }
        }
        return Optional.of(totalTime);
    }
}
