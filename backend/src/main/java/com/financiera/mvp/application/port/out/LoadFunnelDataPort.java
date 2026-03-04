package com.financiera.mvp.application.port.out;

import com.financiera.mvp.domain.model.OnboardingEvent;
import java.util.List;
import java.util.Map;

public interface LoadFunnelDataPort {
    Map<String, Long> countDistinctSessionsByStep();

    List<OnboardingEvent> findRecentDropOffs(int limit);
}
