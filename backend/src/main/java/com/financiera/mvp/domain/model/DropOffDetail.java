package com.financiera.mvp.domain.model;

import java.time.LocalDateTime;

public record DropOffDetail(
        String sessionId,
        String lastStep,
        String deviceType,
        LocalDateTime timestamp) {
}
