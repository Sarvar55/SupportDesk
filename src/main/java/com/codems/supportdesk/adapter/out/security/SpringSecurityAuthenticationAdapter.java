package com.codems.supportdesk.adapter.out.security;

import com.codems.supportdesk.application.exception.UnauthorizedException;
import com.codems.supportdesk.application.port.out.AuthenticationPort;
import com.codems.supportdesk.domain.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SpringSecurityAuthenticationAdapter implements AuthenticationPort {

    private final AuthenticationManager authenticationManager;

    @Override
    public User authenticate(String email, String password) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, password)
            );
            SupportDeskUserDetails principal = (SupportDeskUserDetails) authentication.getPrincipal();
            return principal.user();
        } catch (AuthenticationException exception) {
            throw new UnauthorizedException("Email or password is incorrect");
        }
    }
}
