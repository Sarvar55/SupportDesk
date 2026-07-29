package com.codems.supportdesk.adapter.out.persistence;

import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataTicketRepository extends JpaRepository<TicketJpaEntity, Long> {

    @Query("""
            select t from TicketJpaEntity t
            where t.slaDueAt < :now
              and t.escalated = false
              and t.status not in (com.codems.supportdesk.domain.model.TicketStatus.RESOLVED,
                                   com.codems.supportdesk.domain.model.TicketStatus.CLOSED)
            """)
    List<TicketJpaEntity> findBreachedSla(@Param("now") Instant now);

    @Query("""
            select count(t) from TicketJpaEntity t
            where t.assigneeId = :agentId
              and t.status not in (com.codems.supportdesk.domain.model.TicketStatus.RESOLVED,
                                   com.codems.supportdesk.domain.model.TicketStatus.CLOSED)
            """)
    long countAssignedOpenTickets(@Param("agentId") long agentId);
}
