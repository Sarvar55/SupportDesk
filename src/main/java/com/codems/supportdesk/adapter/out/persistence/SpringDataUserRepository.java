package com.codems.supportdesk.adapter.out.persistence;

import com.codems.supportdesk.domain.model.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataUserRepository extends JpaRepository<UserJpaEntity, Long> {

    Optional<UserJpaEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<UserJpaEntity> findByRoleAndEnabledTrue(Role role);
}
