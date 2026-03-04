package com.financiera.mvp.domain.model;

import java.time.LocalDateTime;

public record OnboardingEvent(
        Long id,
        String sessionId,
        String stepName,
        LocalDateTime timestamp,
        String deviceType) {
    public OnboardingEvent {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("sessionId cannot be null or blank");
        }
        if (stepName == null || stepName.isBlank()) {
            throw new IllegalArgumentException("stepName cannot be null or blank");
        }
    }
}
