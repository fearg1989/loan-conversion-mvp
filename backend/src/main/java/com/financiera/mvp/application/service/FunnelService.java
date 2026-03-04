package com.financiera.mvp.application.service;

import com.financiera.mvp.application.port.in.GetFunnelReportUseCase;
import com.financiera.mvp.application.port.in.RegisterEventUseCase;
import com.financiera.mvp.application.port.out.LoadFunnelDataPort;
import com.financiera.mvp.application.port.out.SaveEventPort;
import com.financiera.mvp.domain.model.DropOffDetail;
import com.financiera.mvp.domain.model.FunnelReport;
import com.financiera.mvp.domain.model.FunnelStepStats;
import com.financiera.mvp.domain.model.OnboardingEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class FunnelService implements RegisterEventUseCase, GetFunnelReportUseCase {

    private static final List<String> FUNNEL_ORDER = List.of(
            "KYC_STARTED",
            "SCORING_APPROVED",
            "SIGNATURE_PENDING",
            "COMPLETED");

    private final SaveEventPort saveEventPort;
    private final LoadFunnelDataPort loadFunnelDataPort;

    public FunnelService(SaveEventPort saveEventPort, LoadFunnelDataPort loadFunnelDataPort) {
        this.saveEventPort = saveEventPort;
        this.loadFunnelDataPort = loadFunnelDataPort;
    }

    @Override
    public OnboardingEvent register(String sessionId, String stepName, String deviceType) {
        OnboardingEvent event = new OnboardingEvent(null, sessionId, stepName, LocalDateTime.now(), deviceType);
        return saveEventPort.save(event);
    }

    @Override
    public FunnelReport getReport() {
        Map<String, Long> sessionCountByStep = loadFunnelDataPort.countDistinctSessionsByStep();

        long totalStarted = sessionCountByStep.getOrDefault("KYC_STARTED", 0L);
        long totalCompleted = sessionCountByStep.getOrDefault("COMPLETED", 0L);
        double conversionRate = totalStarted > 0
                ? Math.round((double) totalCompleted / totalStarted * 10000.0) / 100.0
                : 0.0;

        List<FunnelStepStats> steps = buildStepStats(sessionCountByStep, totalStarted);
        List<DropOffDetail> recentDropOffs = buildRecentDropOffs();

        return new FunnelReport(totalStarted, totalCompleted, conversionRate, steps, recentDropOffs);
    }

    private List<FunnelStepStats> buildStepStats(Map<String, Long> sessionCountByStep, long totalStarted) {
        List<FunnelStepStats> steps = new ArrayList<>();
        long previousCount = totalStarted;

        for (String step : FUNNEL_ORDER) {
            long currentCount = sessionCountByStep.getOrDefault(step, 0L);
            double dropOff = previousCount > 0
                    ? Math.round((double) (previousCount - currentCount) / previousCount * 10000.0) / 100.0
                    : 0.0;
            steps.add(new FunnelStepStats(step, currentCount, dropOff));
            previousCount = currentCount;
        }

        return steps;
    }

    private List<DropOffDetail> buildRecentDropOffs() {
        return loadFunnelDataPort.findRecentDropOffs(20)
                .stream()
                .map(event -> new DropOffDetail(
                        event.sessionId(),
                        event.stepName(),
                        event.deviceType(),
                        event.timestamp()))
                .toList();
    }
}
