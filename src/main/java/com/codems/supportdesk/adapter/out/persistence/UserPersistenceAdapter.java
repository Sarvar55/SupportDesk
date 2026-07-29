package com.codems.supportdesk.adapter.out.persistence;

import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import com.codems.supportdesk.domain.model.User;
import com.codems.supportdesk.domain.model.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final SpringDataUserRepository repository;

    public UserPersistenceAdapter(SpringDataUserRepository repository) {
        this.repository = repository;
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = user.id() == null
                ? new UserJpaEntity()
                : repository.findById(user.id()).orElseThrow();
        entity.email = user.email();
        entity.passwordHash = user.passwordHash();
        entity.displayName = user.displayName();
        entity.role = user.role();
        entity.enabled = user.enabled();
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<User> findById(long id) {
        return repository.findById(id).map(UserPersistenceAdapter::toDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return repository.findByEmailIgnoreCase(email).map(UserPersistenceAdapter::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmailIgnoreCase(email);
    }

    @Override
    public List<User> findEnabledByRole(Role role) {
        return repository.findByRoleAndEnabledTrue(role).stream().map(UserPersistenceAdapter::toDomain).toList();
    }

    private static User toDomain(UserJpaEntity entity) {
        return new User(entity.id, entity.email, entity.passwordHash, entity.displayName, entity.role, entity.enabled);
    }
}
