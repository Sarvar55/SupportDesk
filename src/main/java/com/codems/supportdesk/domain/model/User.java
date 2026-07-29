package com.codems.supportdesk.domain.model;

import java.util.Objects;

public record User(Long id, String email, String passwordHash, String displayName, Role role, boolean enabled) {

    public User {
        Objects.requireNonNull(email, "email is required");
        Objects.requireNonNull(passwordHash, "passwordHash is required");
        Objects.requireNonNull(displayName, "displayName is required");
        Objects.requireNonNull(role, "role is required");
    }

    public boolean isSupportStaff() {
        return role == Role.AGENT || role == Role.ADMIN;
    }
}
