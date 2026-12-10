package se.atg.service.harrykart.java.domain;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

public record Participant(String name, BigInteger baseSpeedInMetersPerSecond, List<BigInteger> powerUpsByLoop) {

    public Optional<Fraction> totalTime(int numberOfLoops, BigInteger loopLengthMeters) {
        BigInteger speed = baseSpeedInMetersPerSecond;
        Fraction totalTime = Fraction.ZERO;
        for (int i = 0; i < numberOfLoops; i++) {
            if (speed.signum() <= 0) return Optional.empty();

            totalTime = totalTime.plus(new Fraction(loopLengthMeters, speed));
            speed = speed.add(powerUpAt(i));
        }
        return Optional.of(totalTime);
    }

    private BigInteger powerUpAt(int index) {
        return index < powerUpsByLoop.size() ? powerUpsByLoop.get(index) : BigInteger.ZERO;
    }
}
