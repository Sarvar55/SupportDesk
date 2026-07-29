package com.codems.supportdesk.adapter.out.security;

import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SupportDeskUserDetailsService implements UserDetailsService {

    private final UserRepositoryPort users;

    @Override
    public UserDetails loadUserByUsername(String email) {
        return users.findByEmail(email)
                .map(SupportDeskUserDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}
