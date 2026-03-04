package com.financiera.mvp.infrastructure.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "onboarding_events")
public class OnboardingEventJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sessionId;

    @Column(nullable = false)
    private String stepName;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(nullable = false)
    private String deviceType;

    protected OnboardingEventJpaEntity() {
    }

    public OnboardingEventJpaEntity(Long id, String sessionId, String stepName, LocalDateTime timestamp,
            String deviceType) {
        this.id = id;
        this.sessionId = sessionId;
        this.stepName = stepName;
        this.timestamp = timestamp;
        this.deviceType = deviceType;
    }

    public Long getId() {
        return id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getStepName() {
        return stepName;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getDeviceType() {
        return deviceType;
    }
}
