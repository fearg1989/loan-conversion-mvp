package com.financiera.mvp.application.port.in;

import com.financiera.mvp.domain.model.OnboardingEvent;

public interface RegisterEventUseCase {
    OnboardingEvent register(String sessionId, String stepName, String deviceType);
}
