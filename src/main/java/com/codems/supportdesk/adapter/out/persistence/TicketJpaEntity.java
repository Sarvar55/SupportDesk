package com.codems.supportdesk.adapter.out.persistence;

import com.codems.supportdesk.domain.model.Priority;
import com.codems.supportdesk.domain.model.TicketStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;

import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(name = "tickets")
@SQLDelete(sql = "update tickets set deleted_at = current_timestamp, updated_at = current_timestamp where id = ? and version = ?")
@SQLRestriction("deleted_at is null")
@FilterDef(
        name = HibernateFilters.ACTIVE_RECORD_FILTER,
        defaultCondition = HibernateFilters.ACTIVE_RECORD_CONDITION,
        autoEnabled = true,
        applyToLoadByKey = true
)
@Filter(name = HibernateFilters.ACTIVE_RECORD_FILTER)
class TicketJpaEntity extends BaseJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, length = 160)
    String title;

    @Column(nullable = false, columnDefinition = "text")
    String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    TicketStatus status;

    @Column(name = "requester_id", nullable = false)
    Long requesterId;

    @Column(name = "assignee_id")
    Long assigneeId;

    @Column(name = "sla_due_at", nullable = false)
    Instant slaDueAt;

    @Column(nullable = false)
    boolean escalated;

    @Version
    @Column(nullable = false)
    long version;

    @Column(name = "deleted_at")
    Instant deletedAt;

    protected TicketJpaEntity() {
    }
}
