package com.codems.supportdesk.domain.model;

import java.time.Instant;
import java.util.Objects;

public record Comment(Long id, Long ticketId, Long authorId, String content, Instant createdAt) {

    public Comment {
        Objects.requireNonNull(ticketId, "ticketId is required");
        Objects.requireNonNull(authorId, "authorId is required");
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("content is required");
        }
        Objects.requireNonNull(createdAt, "createdAt is required");
    }
}
