package com.codems.supportdesk.adapter.out.assignment;

import com.codems.supportdesk.application.exception.ConflictException;
import com.codems.supportdesk.application.port.out.AssignmentStrategyPort;
import com.codems.supportdesk.application.port.out.TicketRepositoryPort;
import com.codems.supportdesk.domain.model.User;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class LeastLoadedAssignmentStrategy implements AssignmentStrategyPort {

    private final TicketRepositoryPort tickets;

    public LeastLoadedAssignmentStrategy(TicketRepositoryPort tickets) {
        this.tickets = tickets;
    }

    @Override
    public User choose(List<User> availableAgents) {
        return availableAgents.stream()
                .min(Comparator.comparingLong(agent -> tickets.countAssignedOpenTickets(agent.id())))
                .orElseThrow(() -> new ConflictException("No enabled agent is available"));
    }
}
