package se.atg.service.harrykart.java.domain;

import org.apache.commons.math3.fraction.BigFraction;

public record FinishedParticipant(Participant participant, BigFraction time) {
}
