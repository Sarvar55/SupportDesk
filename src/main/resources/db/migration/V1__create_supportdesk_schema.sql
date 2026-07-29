create table app_users (
    id bigserial primary key,
    email varchar(254) not null,
    password_hash varchar(100) not null,
    display_name varchar(120) not null,
    role varchar(20) not null,
    enabled boolean not null default true,
    created_at timestamptz not null default current_timestamp,
    updated_at timestamptz not null default current_timestamp,
    constraint uk_app_users_email unique (email),
    constraint ck_app_users_role check (role in ('USER', 'AGENT', 'ADMIN'))
);

create table tickets (
    id bigserial primary key,
    title varchar(160) not null,
    description text not null,
    priority varchar(20) not null,
    status varchar(30) not null,
    requester_id bigint not null references app_users(id),
    assignee_id bigint references app_users(id),
    sla_due_at timestamptz not null,
    escalated boolean not null default false,
    version bigint not null default 0,
    created_at timestamptz not null default current_timestamp,
    updated_at timestamptz not null default current_timestamp,
    deleted_at timestamptz,
    constraint ck_tickets_priority check (priority in ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    constraint ck_tickets_status check (status in ('OPEN', 'IN_PROGRESS', 'WAITING_CUSTOMER', 'RESOLVED', 'CLOSED'))
);

create table ticket_comments (
    id bigserial primary key,
    ticket_id bigint not null references tickets(id),
    author_id bigint not null references app_users(id),
    content varchar(4000) not null,
    created_at timestamptz not null default current_timestamp
);

create index ix_tickets_requester on tickets(requester_id) where deleted_at is null;
create index ix_tickets_assignee on tickets(assignee_id) where deleted_at is null;
create index ix_tickets_status_sla on tickets(status, sla_due_at) where deleted_at is null;
create index ix_ticket_comments_ticket on ticket_comments(ticket_id);
