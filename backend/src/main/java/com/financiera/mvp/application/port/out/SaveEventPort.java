package com.financiera.mvp.application.port.out;

import com.financiera.mvp.domain.model.OnboardingEvent;

public interface SaveEventPort {
    OnboardingEvent save(OnboardingEvent event);
}
