package com.financiera.mvp.infrastructure.adapter.in.web;

import com.financiera.mvp.application.port.in.GetFunnelReportUseCase;
import com.financiera.mvp.application.port.in.RegisterEventUseCase;
import com.financiera.mvp.domain.model.FunnelReport;
import com.financiera.mvp.domain.model.OnboardingEvent;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = { "http://localhost:4200", "http://localhost:8080" })
public class EventControllerAdapter {

    private final RegisterEventUseCase registerEventUseCase;
    private final GetFunnelReportUseCase getFunnelReportUseCase;

    public EventControllerAdapter(
            RegisterEventUseCase registerEventUseCase,
            GetFunnelReportUseCase getFunnelReportUseCase) {
        this.registerEventUseCase = registerEventUseCase;
        this.getFunnelReportUseCase = getFunnelReportUseCase;
    }

    @PostMapping("/events")
    public ResponseEntity<OnboardingEvent> registerEvent(@RequestBody EventRequest request) {
        OnboardingEvent saved = registerEventUseCase.register(
                request.sessionId(),
                request.stepName(),
                request.deviceType());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/funnel-stats")
    public ResponseEntity<FunnelReport> getFunnelStats() {
        FunnelReport report = getFunnelReportUseCase.getReport();
        return ResponseEntity.ok(report);
    }
}

record EventRequest(String sessionId, String stepName, String deviceType) {
}
