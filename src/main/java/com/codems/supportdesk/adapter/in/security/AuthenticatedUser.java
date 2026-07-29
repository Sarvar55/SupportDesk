package com.codems.supportdesk.adapter.in.security;

import com.codems.supportdesk.domain.model.Role;

public record AuthenticatedUser(long id, String email, Role role) {
}
