package com.codems.supportdesk.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "ticket_comments")
class CommentJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "ticket_id", nullable = false)
    Long ticketId;

    @Column(name = "author_id", nullable = false)
    Long authorId;

    @Column(nullable = false, length = 4000)
    String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    protected CommentJpaEntity() {
    }
}
