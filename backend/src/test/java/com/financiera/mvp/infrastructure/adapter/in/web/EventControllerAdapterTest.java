package com.financiera.mvp.infrastructure.adapter.in.web;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financiera.mvp.application.port.in.GetFunnelReportUseCase;
import com.financiera.mvp.application.port.in.RegisterEventUseCase;
import com.financiera.mvp.domain.model.FunnelReport;
import com.financiera.mvp.domain.model.OnboardingEvent;
import java.time.LocalDateTime;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EventControllerAdapter.class)
class EventControllerAdapterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RegisterEventUseCase registerEventUseCase;

    @MockitoBean
    private GetFunnelReportUseCase getFunnelReportUseCase;

    @Test
    void registerEvent_shouldReturn201Created() throws Exception {
        EventRequest request = new EventRequest("ses-123", "KYC_STARTED", "MOBILE");
        OnboardingEvent saved = new OnboardingEvent(1L, "ses-123", "KYC_STARTED", LocalDateTime.now(), "MOBILE");

        when(registerEventUseCase.register(anyString(), anyString(), anyString())).thenReturn(saved);

        mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sessionId").value("ses-123"));
    }

    @Test
    void getFunnelStats_shouldReturn200AndReport() throws Exception {
        FunnelReport report = new FunnelReport(100, 30, 30.0, Collections.emptyList(), Collections.emptyList());

        when(getFunnelReportUseCase.getReport()).thenReturn(report);

        mockMvc.perform(get("/api/funnel-stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStarted").value(100))
                .andExpect(jsonPath("$.totalCompleted").value(30))
                .andExpect(jsonPath("$.conversionRate").value(30.0));
    }
}
