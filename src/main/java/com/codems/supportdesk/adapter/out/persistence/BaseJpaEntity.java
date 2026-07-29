package com.codems.supportdesk.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;

import java.time.Instant;

@MappedSuperclass
abstract class BaseJpaEntity {

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    @CreatedBy
    Instant createdAt;

    @LastModifiedBy
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

}
