package com.codems.supportdesk.application.service;

import com.codems.supportdesk.application.port.in.SlaEscalationUseCase;
import com.codems.supportdesk.application.port.out.TicketRepositoryPort;
import java.time.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
public class SlaEscalationService implements SlaEscalationUseCase {

    private final TicketRepositoryPort tickets;
    private final Clock clock;

    @Override
    public int escalateBreachedTickets() {
        var breached = tickets.findBreachedSla(clock.instant());
        breached.forEach(ticket -> {
            ticket.markEscalated(clock.instant());
            tickets.save(ticket);
        });
        return breached.size();
    }
}
