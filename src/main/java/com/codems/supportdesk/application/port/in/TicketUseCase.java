package com.codems.supportdesk.application.port.in;

import com.codems.supportdesk.domain.model.Comment;
import com.codems.supportdesk.domain.model.Priority;
import com.codems.supportdesk.domain.model.Ticket;
import com.codems.supportdesk.domain.model.TicketStatus;
import java.util.List;

public interface TicketUseCase {

    Ticket create(CreateTicketCommand command);

    Ticket assign(AssignTicketCommand command);

    Ticket assignAutomatically(long ticketId);

    Comment addComment(AddCommentCommand command);

    Ticket changeStatus(ChangeStatusCommand command);

    Ticket get(long ticketId);

    List<Ticket> listVisibleTickets();

    List<Comment> listComments(long ticketId);

    record CreateTicketCommand(String title, String description, Priority priority) {}
    record AssignTicketCommand(long ticketId, long agentId) {}
    record AddCommentCommand(long ticketId, String content) {}
    record ChangeStatusCommand(long ticketId, TicketStatus targetStatus) {}
}
