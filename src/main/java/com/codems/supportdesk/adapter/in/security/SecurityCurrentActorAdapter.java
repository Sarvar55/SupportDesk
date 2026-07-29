package com.codems.supportdesk.adapter.in.security;

import com.codems.supportdesk.application.exception.ForbiddenOperationException;
import com.codems.supportdesk.application.model.Actor;
import com.codems.supportdesk.application.port.out.CurrentActorPort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityCurrentActorAdapter implements CurrentActorPort {

    @Override
    public Actor current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser principal)) {
            throw new ForbiddenOperationException("Authenticated user is required");
        }
        return new Actor(principal.id(), principal.email(), principal.role());
    }
}
