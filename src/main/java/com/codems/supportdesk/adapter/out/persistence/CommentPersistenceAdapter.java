package com.codems.supportdesk.adapter.out.persistence;

import com.codems.supportdesk.application.port.out.CommentRepositoryPort;
import com.codems.supportdesk.domain.model.Comment;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CommentPersistenceAdapter implements CommentRepositoryPort {

    private final SpringDataCommentRepository repository;

    public CommentPersistenceAdapter(SpringDataCommentRepository repository) {
        this.repository = repository;
    }

    @Override
    public Comment save(Comment comment) {
        CommentJpaEntity entity = new CommentJpaEntity();
        entity.id = comment.id();
        entity.ticketId = comment.ticketId();
        entity.authorId = comment.authorId();
        entity.content = comment.content();
        entity.createdAt = comment.createdAt();
        return toDomain(repository.save(entity));
    }

    @Override
    public List<Comment> findByTicketId(long ticketId) {
        return repository.findByTicketIdOrderByCreatedAtAsc(ticketId).stream()
                .map(CommentPersistenceAdapter::toDomain)
                .toList();
    }

    private static Comment toDomain(CommentJpaEntity entity) {
        return new Comment(entity.id, entity.ticketId, entity.authorId, entity.content, entity.createdAt);
    }
}
