package com.codems.supportdesk.application.service;

import com.codems.supportdesk.application.exception.ForbiddenOperationException;
import com.codems.supportdesk.application.model.Actor;
import com.codems.supportdesk.application.port.in.TicketUseCase;
import com.codems.supportdesk.application.port.out.AssignmentStrategyPort;
import com.codems.supportdesk.application.port.out.CommentRepositoryPort;
import com.codems.supportdesk.application.port.out.CurrentActorPort;
import com.codems.supportdesk.application.port.out.TicketRepositoryPort;
import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import com.codems.supportdesk.domain.model.Priority;
import com.codems.supportdesk.domain.model.Ticket;
import com.codems.supportdesk.domain.model.TicketStatus;
import com.codems.supportdesk.domain.model.Role;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Mock TicketRepositoryPort tickets;
    @Mock CommentRepositoryPort comments;
    @Mock UserRepositoryPort users;
    @Mock CurrentActorPort currentActor;
    @Mock AssignmentStrategyPort assignmentStrategy;

    private TicketService service;

    @BeforeEach
    void setUp() {
        service = new TicketService(tickets, comments, users, currentActor, assignmentStrategy,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void userOnlySeesOwnTickets() {
        when(currentActor.current()).thenReturn(new Actor(1L, "user@test.dev", Role.USER));
        when(tickets.findAll()).thenReturn(List.of(ticket(11L, 1L, null), ticket(12L, 2L, null)));

        List<Ticket> result = service.listVisibleTickets();

        assertEquals(List.of(11L), result.stream().map(Ticket::id).toList());
    }

    @Test
    void unassignedAgentCannotChangeStatus() {
        Ticket ticket = ticket(11L, 1L, 99L);
        when(currentActor.current()).thenReturn(new Actor(7L, "agent@test.dev", Role.AGENT));
        when(tickets.findById(11L)).thenReturn(Optional.of(ticket));

        assertThrows(ForbiddenOperationException.class, () ->
                service.changeStatus(new TicketUseCase.ChangeStatusCommand(11L, TicketStatus.IN_PROGRESS)));
    }

    private static Ticket ticket(long id, long requesterId, Long assigneeId) {
        return new Ticket(id, "Title", "Description", Priority.MEDIUM, TicketStatus.OPEN,
                requesterId, assigneeId, NOW.plusSeconds(3600), false, NOW, NOW, 0);
    }
}
