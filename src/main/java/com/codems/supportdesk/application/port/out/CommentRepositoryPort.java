package com.codems.supportdesk.application.port.out;

import com.codems.supportdesk.domain.model.Comment;
import java.util.List;

public interface CommentRepositoryPort {

    Comment save(Comment comment);

    List<Comment> findByTicketId(long ticketId);
}
