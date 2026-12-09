package se.atg.service.harrykart.java.domain;

import java.util.List;
import java.util.Optional;

public record Participant(String name, double baseSpeed, List<Double> powerUpsByLoop) {

    public Optional<Double> totalTime(int numberOfLoops, double loopLengthMeters) {
        double speed = baseSpeed;
        double totalTime = 0.0;

        for (int loopNumber = 1; loopNumber <= numberOfLoops; loopNumber++) {
            if (speed <= 0.0) {
                return Optional.empty();
            }
            totalTime += loopLengthMeters / speed;

            int powerUpIndex = loopNumber - 1;
            if (powerUpIndex < powerUpsByLoop.size()) {
                speed += powerUpsByLoop.get(powerUpIndex);
            }
        }

        return Optional.of(totalTime);
    }
}
