package com.codems.supportdesk.application.service;

import com.codems.supportdesk.application.port.in.AuthUseCase;
import com.codems.supportdesk.application.port.out.AuthenticationPort;
import com.codems.supportdesk.application.port.out.PasswordPort;
import com.codems.supportdesk.application.port.out.TokenPort;
import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import com.codems.supportdesk.domain.model.Role;
import com.codems.supportdesk.domain.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepositoryPort users;
    @Mock PasswordPort passwords;
    @Mock TokenPort tokens;
    @Mock AuthenticationPort authentication;
    @InjectMocks AuthService service;

    @Test
    void loginDelegatesCredentialVerificationToAuthenticationPort() {
        User user = new User(7L, "user@example.com", "encoded", "Test User", Role.USER, true);
        when(authentication.authenticate("user@example.com", "secret")).thenReturn(user);
        when(tokens.create(user)).thenReturn("signed.jwt");

        AuthUseCase.AuthResult result =
                service.login(new AuthUseCase.LoginCommand(" USER@EXAMPLE.COM ", "secret"));

        assertEquals(7L, result.userId());
        assertEquals("signed.jwt", result.accessToken());
        verify(authentication).authenticate("user@example.com", "secret");
        verify(tokens).create(user);
    }
}
