package com.codems.supportdesk.application.port.out;

import com.codems.supportdesk.domain.model.Ticket;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TicketRepositoryPort {

    Ticket save(Ticket ticket);

    Optional<Ticket> findById(long id);

    List<Ticket> findAll();

    List<Ticket> findBreachedSla(Instant now);

    long countAssignedOpenTickets(long agentId);
}
