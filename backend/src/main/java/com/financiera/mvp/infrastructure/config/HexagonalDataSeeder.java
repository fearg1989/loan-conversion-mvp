package com.financiera.mvp.infrastructure.config;

import com.financiera.mvp.application.port.out.SaveEventPort;
import com.financiera.mvp.domain.model.OnboardingEvent;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class HexagonalDataSeeder implements CommandLineRunner {

    private static final String[] DEVICE_TYPES = { "MOBILE", "DESKTOP", "TABLET" };
    private static final String[] FUNNEL_STEPS = {
            "KYC_STARTED", "SCORING_APPROVED", "SIGNATURE_PENDING", "COMPLETED"
    };

    private final SaveEventPort saveEventPort;

    public HexagonalDataSeeder(SaveEventPort saveEventPort) {
        this.saveEventPort = saveEventPort;
    }

    @Override
    public void run(String... args) {
        // Simple seeding using the output port to bypass use cases but still map
        // properly
        LocalDateTime baseTime = LocalDateTime.now().minusDays(7);
        int totalSessions = 50;
        int[] dropAtStep = { 50, 38, 28, 22 };

        for (int i = 0; i < totalSessions; i++) {
            String sessionId = "session-" + UUID.randomUUID().toString().substring(0, 8);
            String device = DEVICE_TYPES[i % DEVICE_TYPES.length];
            LocalDateTime sessionTime = baseTime.plusHours(i * 3L);

            int maxStep = determineMaxStep(i, dropAtStep);

            for (int step = 0; step < maxStep; step++) {
                saveEventPort.save(new OnboardingEvent(
                        null,
                        sessionId,
                        FUNNEL_STEPS[step],
                        sessionTime.plusMinutes(step * 5L),
                        device));
            }

            if (maxStep < FUNNEL_STEPS.length) {
                saveEventPort.save(new OnboardingEvent(
                        null,
                        sessionId,
                        "DROPOFF",
                        sessionTime.plusMinutes(maxStep * 5L),
                        device));
            }
        }
    }

    private int determineMaxStep(int sessionIndex, int[] dropAtStep) {
        for (int step = FUNNEL_STEPS.length; step > 0; step--) {
            if (sessionIndex < dropAtStep[step - 1]) {
                return step;
            }
        }
        return 1;
    }
}
