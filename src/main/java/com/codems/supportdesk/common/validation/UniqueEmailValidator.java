package com.codems.supportdesk.common.validation;

import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class UniqueEmailValidator implements ConstraintValidator<UniqueEmail, String> {

    private final UserRepositoryPort users;

    public UniqueEmailValidator(UserRepositoryPort users) {
        this.users = users;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || value.isBlank() || !users.existsByEmail(value.trim());
    }
}
