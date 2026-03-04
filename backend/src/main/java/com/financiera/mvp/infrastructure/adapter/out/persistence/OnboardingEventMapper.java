package com.financiera.mvp.infrastructure.adapter.out.persistence;

import com.financiera.mvp.domain.model.OnboardingEvent;

public class OnboardingEventMapper {

    public static OnboardingEvent toDomain(OnboardingEventJpaEntity entity) {
        if (entity == null)
            return null;
        return new OnboardingEvent(
                entity.getId(),
                entity.getSessionId(),
                entity.getStepName(),
                entity.getTimestamp(),
                entity.getDeviceType());
    }

    public static OnboardingEventJpaEntity toJpaEntity(OnboardingEvent domain) {
        if (domain == null)
            return null;
        return new OnboardingEventJpaEntity(
                domain.id(),
                domain.sessionId(),
                domain.stepName(),
                domain.timestamp(),
                domain.deviceType());
    }
}
