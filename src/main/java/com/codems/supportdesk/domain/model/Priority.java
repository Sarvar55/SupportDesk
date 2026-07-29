package com.codems.supportdesk.domain.model;

import java.time.Duration;

public enum Priority {
    LOW(Duration.ofDays(5)),
    MEDIUM(Duration.ofDays(3)),
    HIGH(Duration.ofHours(24)),
    CRITICAL(Duration.ofHours(4));

    private final Duration sla;

    Priority(Duration sla) {
        this.sla = sla;
    }

    public Duration sla() {
        return sla;
    }
}
