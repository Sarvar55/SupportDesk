package com.codems.supportdesk.application.model;

import com.codems.supportdesk.domain.model.Role;

public record Actor(long userId, String email, Role role) {
}
