package com.financiera.mvp.infrastructure.adapter.out.persistence;

import com.financiera.mvp.application.port.out.LoadFunnelDataPort;
import com.financiera.mvp.application.port.out.SaveEventPort;
import com.financiera.mvp.domain.model.OnboardingEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class OnboardingEventPersistenceAdapter implements SaveEventPort, LoadFunnelDataPort {

    private final SpringDataOnboardingEventRepository repository;

    public OnboardingEventPersistenceAdapter(SpringDataOnboardingEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public OnboardingEvent save(OnboardingEvent event) {
        OnboardingEventJpaEntity entity = OnboardingEventMapper.toJpaEntity(event);
        OnboardingEventJpaEntity saved = repository.save(entity);
        return OnboardingEventMapper.toDomain(saved);
    }

    @Override
    public Map<String, Long> countDistinctSessionsByStep() {
        List<Object[]> rawCounts = repository.countDistinctSessionsByStep();
        Map<String, Long> sessionCountByStep = new LinkedHashMap<>();
        for (Object[] row : rawCounts) {
            sessionCountByStep.put((String) row[0], (Long) row[1]);
        }
        return sessionCountByStep;
    }

    @Override
    public List<OnboardingEvent> findRecentDropOffs(int limit) {
        return repository.findByStepNameOrderByTimestampDesc("DROPOFF")
                .stream()
                .limit(limit)
                .map(OnboardingEventMapper::toDomain)
                .toList();
    }
}
