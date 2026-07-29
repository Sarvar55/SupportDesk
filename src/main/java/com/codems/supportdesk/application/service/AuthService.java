package com.codems.supportdesk.application.service;

import com.codems.supportdesk.application.exception.ConflictException;
import com.codems.supportdesk.application.exception.UnauthorizedException;
import com.codems.supportdesk.application.port.in.AuthUseCase;
import com.codems.supportdesk.application.port.out.PasswordPort;
import com.codems.supportdesk.application.port.out.TokenPort;
import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import com.codems.supportdesk.domain.model.User;
import com.codems.supportdesk.domain.model.Role;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService implements AuthUseCase {

    private final UserRepositoryPort users;
    private final PasswordPort passwords;
    private final TokenPort tokens;

    @Override
    @Transactional
    public AuthResult register(RegisterCommand command) {
        String email = command.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) {
            throw new ConflictException("Email is already in use");
        }
        User saved = users.save(new User(null, email, passwords.encode(command.password()),
                command.displayName().trim(), Role.USER, true));
        return result(saved);
    }

    @Override
    public AuthResult login(LoginCommand command) {
        String email = command.email().trim().toLowerCase(Locale.ROOT);
        User user = users.findByEmail(email)
                .filter(User::enabled)
                .filter(found -> passwords.matches(command.password(), found.passwordHash()))
                .orElseThrow(() -> new UnauthorizedException("Email or password is incorrect"));
        return result(user);
    }

    private AuthResult result(User user) {
        return new AuthResult(user.id(), user.email(), user.displayName(), user.role().name(), tokens.create(user));
    }
}
