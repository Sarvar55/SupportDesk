package com.codems.supportdesk.application.port.out;

import com.codems.supportdesk.domain.model.User;
import com.codems.supportdesk.domain.model.Role;
import java.util.List;
import java.util.Optional;

public interface UserRepositoryPort {

    User save(User user);

    Optional<User> findById(long id);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    List<User> findEnabledByRole(Role role);
}
