package com.codems.supportdesk.adapter.out.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataCommentRepository extends JpaRepository<CommentJpaEntity, Long> {

    List<CommentJpaEntity> findByTicketIdOrderByCreatedAtAsc(long ticketId);
}
