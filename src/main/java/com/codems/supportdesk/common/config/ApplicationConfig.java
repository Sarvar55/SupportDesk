package com.codems.supportdesk.common.config;

import com.codems.supportdesk.application.port.in.AuthUseCase;
import com.codems.supportdesk.application.port.in.SlaEscalationUseCase;
import com.codems.supportdesk.application.port.in.TicketUseCase;
import com.codems.supportdesk.application.port.in.UserManagementUseCase;
import com.codems.supportdesk.application.port.out.AssignmentStrategyPort;
import com.codems.supportdesk.application.port.out.AuthenticationPort;
import com.codems.supportdesk.application.port.out.CommentRepositoryPort;
import com.codems.supportdesk.application.port.out.CurrentActorPort;
import com.codems.supportdesk.application.port.out.PasswordPort;
import com.codems.supportdesk.application.port.out.TicketRepositoryPort;
import com.codems.supportdesk.application.port.out.TokenPort;
import com.codems.supportdesk.application.port.out.UserRepositoryPort;
import com.codems.supportdesk.application.service.AuthService;
import com.codems.supportdesk.application.service.SlaEscalationService;
import com.codems.supportdesk.application.service.TicketService;
import com.codems.supportdesk.application.service.UserManagementService;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    AuthUseCase authUseCase(UserRepositoryPort users, PasswordPort passwords, TokenPort tokens,
                            AuthenticationPort authentication) {
        return new AuthService(users, passwords, tokens, authentication);
    }

    @Bean
    TicketUseCase ticketUseCase(TicketRepositoryPort tickets, CommentRepositoryPort comments,
                                UserRepositoryPort users, CurrentActorPort currentActor,
                                AssignmentStrategyPort assignmentStrategy, Clock clock) {
        return new TicketService(tickets, comments, users, currentActor, assignmentStrategy, clock);
    }

    @Bean
    SlaEscalationUseCase slaEscalationUseCase(TicketRepositoryPort tickets, Clock clock) {
        return new SlaEscalationService(tickets, clock);
    }

    @Bean
    UserManagementUseCase userManagementUseCase(UserRepositoryPort users, CurrentActorPort currentActor) {
        return new UserManagementService(users, currentActor);
    }
}
