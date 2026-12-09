package se.atg.service.harrykart.java.domain;

import java.util.List;
import java.util.Optional;

public record Participant(String name, double baseSpeedInMetersPerSecond, List<Double> powerUpsByLoop) {

    public Optional<Double> totalTime(int numberOfLoops, double loopLengthMeters) {
        double speed = baseSpeedInMetersPerSecond;
        double totalTime = 0.0;
        for (int i = 0; i < numberOfLoops; i++) {
            if (speed <= 0) return Optional.empty();

            totalTime += loopLengthMeters / speed;
            speed += powerUpAt(i);
        }
        return Optional.of(totalTime);

    }

    private double powerUpAt(int index) {
        return index < powerUpsByLoop.size() ? powerUpsByLoop.get(index) : 0.0;
    }
}
