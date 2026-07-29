package com.codems.supportdesk.application.service;

import com.codems.supportdesk.application.exception.ForbiddenOperationException;
import com.codems.supportdesk.application.exception.NotFoundException;
import com.codems.supportdesk.application.model.Actor;
import com.codems.supportdesk.application.port.in.TicketUseCase;
import com.codems.supportdesk.application.port.out.AssignmentStrategyPort;
import com.codems.supportdesk.application.port.out.CommentRepositoryPort;
import com.codems.supportdesk.application.port.out.CurrentActorPort;
import com.codems.supportdesk.application.port.out.TicketRepositoryPort;
import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import com.codems.supportdesk.domain.model.Comment;
import com.codems.supportdesk.domain.model.Ticket;
import com.codems.supportdesk.domain.model.User;
import com.codems.supportdesk.domain.model.Role;
import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TicketService implements TicketUseCase {

    private final TicketRepositoryPort tickets;
    private final CommentRepositoryPort comments;
    private final UserRepositoryPort users;
    private final CurrentActorPort currentActor;
    private final AssignmentStrategyPort assignmentStrategy;
    private final Clock clock;

    @Override
    @Transactional
    public Ticket create(CreateTicketCommand command) {
        Actor actor = currentActor.current();
        return tickets.save(Ticket.create(command.title(), command.description(), command.priority(),
                actor.userId(), clock.instant()));
    }

    @Override
    @Transactional
    public Ticket assign(AssignTicketCommand command) {
        Actor actor = currentActor.current();
        requireSupportStaff(actor);
        User agent = users.findById(command.agentId()).orElseThrow(() -> new NotFoundException("Agent", command.agentId()));
        if (!agent.enabled() || agent.role() != Role.AGENT) {
            throw new ForbiddenOperationException("Tickets can only be assigned to enabled agents");
        }
        Ticket ticket = find(command.ticketId());
        ticket.assignTo(agent.id(), clock.instant());
        return tickets.save(ticket);
    }

    @Override
    @Transactional
    public Ticket assignAutomatically(long ticketId) {
        Actor actor = currentActor.current();
        requireSupportStaff(actor);
        User agent = assignmentStrategy.choose(users.findEnabledByRole(Role.AGENT));
        Ticket ticket = find(ticketId);
        ticket.assignTo(agent.id(), clock.instant());
        return tickets.save(ticket);
    }

    @Override
    @Transactional
    public Comment addComment(AddCommentCommand command) {
        Actor actor = currentActor.current();
        Ticket ticket = find(command.ticketId());
        if (!ticket.canBeCommentedBy(actor.userId(), actor.role())) {
            throw new ForbiddenOperationException("You cannot comment on this ticket");
        }
        return comments.save(new Comment(null, ticket.id(), actor.userId(), command.content(), clock.instant()));
    }

    @Override
    @Transactional
    public Ticket changeStatus(ChangeStatusCommand command) {
        Actor actor = currentActor.current();
        Ticket ticket = find(command.ticketId());
        if (!canChangeStatus(ticket, actor)) {
            throw new ForbiddenOperationException("Only the assigned agent or an administrator can change status");
        }
        ticket.transitionTo(command.targetStatus(), clock.instant());
        return tickets.save(ticket);
    }

    @Override
    public Ticket get(long ticketId) {
        Actor actor = currentActor.current();
        Ticket ticket = find(ticketId);
        requireVisible(ticket, actor);
        return ticket;
    }

    @Override
    public List<Ticket> listVisibleTickets() {
        Actor actor = currentActor.current();
        return tickets.findAll().stream()
                .filter(ticket -> ticket.isVisibleTo(actor.userId(), actor.role()))
                .toList();
    }

    @Override
    public List<Comment> listComments(long ticketId) {
        get(ticketId);
        return comments.findByTicketId(ticketId);
    }

    private Ticket find(long id) {
        return tickets.findById(id).orElseThrow(() -> new NotFoundException("Ticket", id));
    }

    private static boolean canChangeStatus(Ticket ticket, Actor actor) {
        return actor.role() == Role.ADMIN
                || (actor.role() == Role.AGENT && ticket.assigneeId() != null
                    && ticket.assigneeId() == actor.userId());
    }

    private static void requireVisible(Ticket ticket, Actor actor) {
        if (!ticket.isVisibleTo(actor.userId(), actor.role())) {
            throw new ForbiddenOperationException("You cannot access this ticket");
        }
    }

    private static void requireSupportStaff(Actor actor) {
        if (actor.role() != Role.AGENT && actor.role() != Role.ADMIN) {
            throw new ForbiddenOperationException("Support staff role is required");
        }
    }
}
