package com.codems.supportdesk.domain.model;

import com.codems.supportdesk.domain.exception.DomainRuleViolation;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class Ticket {

    private static final Map<TicketStatus, Set<TicketStatus>> TRANSITIONS = transitions();

    private final Long id;
    private final String title;
    private final String description;
    private final Priority priority;
    private TicketStatus status;
    private final Long requesterId;
    private Long assigneeId;
    private final Instant slaDueAt;
    private boolean escalated;
    private final Instant createdAt;
    private Instant updatedAt;
    private final long version;

    public Ticket(Long id, String title, String description, Priority priority, TicketStatus status,
                  Long requesterId, Long assigneeId, Instant slaDueAt, boolean escalated,
                  Instant createdAt, Instant updatedAt, long version) {
        this.id = id;
        this.title = requireText(title, "title");
        this.description = requireText(description, "description");
        this.priority = Objects.requireNonNull(priority, "priority is required");
        this.status = Objects.requireNonNull(status, "status is required");
        this.requesterId = Objects.requireNonNull(requesterId, "requesterId is required");
        this.assigneeId = assigneeId;
        this.slaDueAt = Objects.requireNonNull(slaDueAt, "slaDueAt is required");
        this.escalated = escalated;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt is required");
        this.version = version;
    }

    public static Ticket create(String title, String description, Priority priority, Long requesterId, Instant now) {
        return new Ticket(null, title, description, priority, TicketStatus.OPEN, requesterId, null,
                now.plus(priority.sla()), false, now, now, 0);
    }

    public void assignTo(Long agentId, Instant now) {
        if (status == TicketStatus.CLOSED) {
            throw new DomainRuleViolation("Closed tickets cannot be assigned");
        }
        assigneeId = Objects.requireNonNull(agentId, "agentId is required");
        updatedAt = now;
    }

    public void transitionTo(TicketStatus target, Instant now) {
        Objects.requireNonNull(target, "target status is required");
        if (!TRANSITIONS.get(status).contains(target)) {
            throw new DomainRuleViolation("Invalid ticket transition: " + status + " -> " + target);
        }
        status = target;
        updatedAt = now;
    }

    public void markEscalated(Instant now) {
        if (status != TicketStatus.RESOLVED && status != TicketStatus.CLOSED) {
            escalated = true;
            updatedAt = now;
        }
    }

    public boolean isVisibleTo(long userId, Role role) {
        return role == Role.ADMIN
                || requesterId == userId
                || (role == Role.AGENT && Objects.equals(assigneeId, userId));
    }

    public boolean canBeCommentedBy(long userId, Role role) {
        return status != TicketStatus.CLOSED && isVisibleTo(userId, role);
    }

    private static Map<TicketStatus, Set<TicketStatus>> transitions() {
        Map<TicketStatus, Set<TicketStatus>> result = new EnumMap<>(TicketStatus.class);
        result.put(TicketStatus.OPEN, EnumSet.of(TicketStatus.IN_PROGRESS));
        result.put(TicketStatus.IN_PROGRESS, EnumSet.of(TicketStatus.WAITING_CUSTOMER, TicketStatus.RESOLVED));
        result.put(TicketStatus.WAITING_CUSTOMER, EnumSet.of(TicketStatus.IN_PROGRESS, TicketStatus.RESOLVED));
        result.put(TicketStatus.RESOLVED, EnumSet.of(TicketStatus.IN_PROGRESS, TicketStatus.CLOSED));
        result.put(TicketStatus.CLOSED, EnumSet.noneOf(TicketStatus.class));
        return Map.copyOf(result);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value;
    }

    public Long id() { return id; }
    public String title() { return title; }
    public String description() { return description; }
    public Priority priority() { return priority; }
    public TicketStatus status() { return status; }
    public Long requesterId() { return requesterId; }
    public Long assigneeId() { return assigneeId; }
    public Instant slaDueAt() { return slaDueAt; }
    public boolean escalated() { return escalated; }
    public Instant createdAt() { return createdAt; }
    public Instant updatedAt() { return updatedAt; }
    public long version() { return version; }
}
