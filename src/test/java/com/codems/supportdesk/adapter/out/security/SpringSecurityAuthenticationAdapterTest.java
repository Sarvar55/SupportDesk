package com.codems.supportdesk.adapter.out.security;

import com.codems.supportdesk.application.exception.UnauthorizedException;
import com.codems.supportdesk.domain.model.Role;
import com.codems.supportdesk.domain.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpringSecurityAuthenticationAdapterTest {

    @Mock AuthenticationManager authenticationManager;
    @Mock Authentication authentication;

    @Test
    void returnsDomainUserAfterSpringSecurityAuthenticatesCredentials() {
        User user = new User(7L, "user@example.com", "encoded", "Test User", Role.USER, true);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(new SupportDeskUserDetails(user));

        User authenticated =
                new SpringSecurityAuthenticationAdapter(authenticationManager)
                        .authenticate("user@example.com", "secret");

        assertEquals(user, authenticated);
    }

    @Test
    void hidesAuthenticationFailureDetails() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> new SpringSecurityAuthenticationAdapter(authenticationManager)
                        .authenticate("missing@example.com", "wrong")
        );

        assertEquals("Email or password is incorrect", exception.getMessage());
    }
}
