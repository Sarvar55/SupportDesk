package com.codems.supportdesk.domain.model;

import com.codems.supportdesk.domain.exception.DomainRuleViolation;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void criticalTicketGetsFourHourSla() {
        Ticket ticket = Ticket.create("Production is down", "All requests return 500",
                Priority.CRITICAL, 10L, NOW);

        assertEquals(NOW.plusSeconds(4 * 60 * 60), ticket.slaDueAt());
        assertEquals(TicketStatus.OPEN, ticket.status());
    }

    @Test
    void followsSafeStateMachine() {
        Ticket ticket = Ticket.create("Title", "Description", Priority.MEDIUM, 10L, NOW);

        ticket.transitionTo(TicketStatus.IN_PROGRESS, NOW.plusSeconds(1));
        ticket.transitionTo(TicketStatus.WAITING_CUSTOMER, NOW.plusSeconds(2));
        ticket.transitionTo(TicketStatus.IN_PROGRESS, NOW.plusSeconds(3));
        ticket.transitionTo(TicketStatus.RESOLVED, NOW.plusSeconds(4));
        ticket.transitionTo(TicketStatus.CLOSED, NOW.plusSeconds(5));

        assertEquals(TicketStatus.CLOSED, ticket.status());
    }

    @Test
    void rejectsUnsafeTransition() {
        Ticket ticket = Ticket.create("Title", "Description", Priority.LOW, 10L, NOW);

        assertThrows(DomainRuleViolation.class,
                () -> ticket.transitionTo(TicketStatus.CLOSED, NOW.plusSeconds(1)));
    }
}
