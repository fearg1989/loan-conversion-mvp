package com.financiera.mvp.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.financiera.mvp.application.port.out.LoadFunnelDataPort;
import com.financiera.mvp.application.port.out.SaveEventPort;
import com.financiera.mvp.domain.model.DropOffDetail;
import com.financiera.mvp.domain.model.FunnelReport;
import com.financiera.mvp.domain.model.FunnelStepStats;
import com.financiera.mvp.domain.model.OnboardingEvent;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FunnelServiceTest {

    @Mock
    private SaveEventPort saveEventPort;

    @Mock
    private LoadFunnelDataPort loadFunnelDataPort;

    private FunnelService funnelService;

    @BeforeEach
    void setUp() {
        funnelService = new FunnelService(saveEventPort, loadFunnelDataPort);
    }

    @Test
    void register_shouldCreateAndSaveEvent() {
        OnboardingEvent expected = new OnboardingEvent(1L, "ses-1", "KYC_STARTED", LocalDateTime.now(), "MOBILE");
        when(saveEventPort.save(any(OnboardingEvent.class))).thenReturn(expected);

        OnboardingEvent result = funnelService.register("ses-1", "KYC_STARTED", "MOBILE");

        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);

        ArgumentCaptor<OnboardingEvent> eventCaptor = ArgumentCaptor.forClass(OnboardingEvent.class);
        verify(saveEventPort).save(eventCaptor.capture());

        OnboardingEvent captured = eventCaptor.getValue();
        assertThat(captured.sessionId()).isEqualTo("ses-1");
        assertThat(captured.stepName()).isEqualTo("KYC_STARTED");
    }

    @Test
    void register_withBlankSession_shouldThrowIllegalArgumentException() {
        assertThatThrownBy(() -> funnelService.register("", "KYC_STARTED", "MOBILE"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getReport_shouldCalculateDropOffsCorrectly() {
        when(loadFunnelDataPort.countDistinctSessionsByStep()).thenReturn(Map.of(
                "KYC_STARTED", 100L,
                "SCORING_APPROVED", 60L,
                "SIGNATURE_PENDING", 45L,
                "COMPLETED", 30L));

        when(loadFunnelDataPort.findRecentDropOffs(20)).thenReturn(List.of(
                new OnboardingEvent(1L, "ses-1", "DROPOFF", LocalDateTime.now(), "MOBILE")));

        FunnelReport report = funnelService.getReport();

        assertThat(report.totalStarted()).isEqualTo(100L);
        assertThat(report.totalCompleted()).isEqualTo(30L);
        assertThat(report.conversionRate()).isEqualTo(30.0);

        List<FunnelStepStats> steps = report.steps();
        assertThat(steps).hasSize(4);

        assertThat(steps.get(0).stepName()).isEqualTo("KYC_STARTED");
        assertThat(steps.get(0).dropOffPercentage()).isEqualTo(0.0);

        assertThat(steps.get(1).stepName()).isEqualTo("SCORING_APPROVED");
        assertThat(steps.get(1).dropOffPercentage()).isEqualTo(40.0);

        assertThat(steps.get(2).stepName()).isEqualTo("SIGNATURE_PENDING");
        assertThat(steps.get(2).dropOffPercentage()).isEqualTo(25.0);

        assertThat(steps.get(3).stepName()).isEqualTo("COMPLETED");
        assertThat(steps.get(3).dropOffPercentage()).isEqualTo(33.33);

        List<DropOffDetail> dropOffs = report.recentDropOffs();
        assertThat(dropOffs).hasSize(1);
        assertThat(dropOffs.get(0).sessionId()).isEqualTo("ses-1");
    }
}
