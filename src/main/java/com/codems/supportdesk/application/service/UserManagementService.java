package com.codems.supportdesk.application.service;

import com.codems.supportdesk.application.exception.ForbiddenOperationException;
import com.codems.supportdesk.application.exception.NotFoundException;
import com.codems.supportdesk.application.port.in.UserManagementUseCase;
import com.codems.supportdesk.application.port.out.CurrentActorPort;
import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import com.codems.supportdesk.domain.model.User;
import com.codems.supportdesk.domain.model.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserManagementService implements UserManagementUseCase {

    private final UserRepositoryPort users;
    private final CurrentActorPort currentActor;

    @Override
    @Transactional
    public User changeRole(long userId, Role role) {
        if (currentActor.current().role() != Role.ADMIN) {
            throw new ForbiddenOperationException("Administrator role is required");
        }
        User current = users.findById(userId).orElseThrow(() -> new NotFoundException("User", userId));
        return users.save(new User(current.id(), current.email(), current.passwordHash(),
                current.displayName(), role, current.enabled()));
    }
}
