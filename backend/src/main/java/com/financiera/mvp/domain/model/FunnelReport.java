package com.financiera.mvp.domain.model;

import java.util.List;

public record FunnelReport(
        long totalStarted,
        long totalCompleted,
        double conversionRate,
        List<FunnelStepStats> steps,
        List<DropOffDetail> recentDropOffs) {
}
