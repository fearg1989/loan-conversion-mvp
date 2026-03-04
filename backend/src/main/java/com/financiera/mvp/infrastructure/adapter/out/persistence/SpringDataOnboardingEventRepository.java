package com.financiera.mvp.infrastructure.adapter.out.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SpringDataOnboardingEventRepository extends JpaRepository<OnboardingEventJpaEntity, Long> {

    @Query("SELECT e.stepName, COUNT(DISTINCT e.sessionId) FROM OnboardingEventJpaEntity e GROUP BY e.stepName")
    List<Object[]> countDistinctSessionsByStep();

    List<OnboardingEventJpaEntity> findByStepNameOrderByTimestampDesc(String stepName);
}
