package com.codems.supportdesk.adapter.out.persistence;

import com.codems.supportdesk.application.port.out.TicketRepositoryPort;
import com.codems.supportdesk.domain.model.Ticket;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class TicketPersistenceAdapter implements TicketRepositoryPort {

    private final SpringDataTicketRepository repository;

    public TicketPersistenceAdapter(SpringDataTicketRepository repository) {
        this.repository = repository;
    }

    @Override
    public Ticket save(Ticket ticket) {
        TicketJpaEntity entity = new TicketJpaEntity();
        entity.id = ticket.id();
        entity.title = ticket.title();
        entity.description = ticket.description();
        entity.priority = ticket.priority();
        entity.status = ticket.status();
        entity.requesterId = ticket.requesterId();
        entity.assigneeId = ticket.assigneeId();
        entity.slaDueAt = ticket.slaDueAt();
        entity.escalated = ticket.escalated();
        entity.createdAt = ticket.createdAt();
        entity.updatedAt = ticket.updatedAt();
        entity.version = ticket.version();
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<Ticket> findById(long id) {
        return repository.findById(id).map(TicketPersistenceAdapter::toDomain);
    }

    @Override
    public List<Ticket> findAll() {
        return repository.findAll().stream().map(TicketPersistenceAdapter::toDomain).toList();
    }

    @Override
    public List<Ticket> findBreachedSla(Instant now) {
        return repository.findBreachedSla(now).stream().map(TicketPersistenceAdapter::toDomain).toList();
    }

    @Override
    public long countAssignedOpenTickets(long agentId) {
        return repository.countAssignedOpenTickets(agentId);
    }

    private static Ticket toDomain(TicketJpaEntity entity) {
        return new Ticket(entity.id, entity.title, entity.description, entity.priority, entity.status,
                entity.requesterId, entity.assigneeId, entity.slaDueAt, entity.escalated,
                entity.createdAt, entity.updatedAt, entity.version);
    }
}
