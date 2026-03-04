package com.financiera.mvp.domain.model;

public record FunnelStepStats(
        String stepName,
        long uniqueSessions,
        double dropOffPercentage) {
}
