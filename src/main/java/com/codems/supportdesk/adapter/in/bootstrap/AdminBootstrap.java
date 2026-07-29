package com.codems.supportdesk.adapter.in.bootstrap;

import com.codems.supportdesk.application.port.out.PasswordPort;
import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import com.codems.supportdesk.domain.model.User;
import com.codems.supportdesk.domain.model.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrap implements CommandLineRunner {

    private final UserRepositoryPort users;
    private final PasswordPort passwords;
    private final String email;
    private final String password;

    public AdminBootstrap(UserRepositoryPort users, PasswordPort passwords,
                          @Value("${supportdesk.bootstrap.admin-email:}") String email,
                          @Value("${supportdesk.bootstrap.admin-password:}") String password) {
        this.users = users;
        this.passwords = passwords;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (!email.isBlank() && !password.isBlank() && !users.existsByEmail(email)) {
            users.save(new User(null, email.trim().toLowerCase(), passwords.encode(password),
                    "SupportDesk Admin", Role.ADMIN, true));
        }
    }
}
