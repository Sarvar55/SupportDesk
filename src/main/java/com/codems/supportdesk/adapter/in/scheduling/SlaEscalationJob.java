package com.codems.supportdesk.adapter.in.scheduling;

import com.codems.supportdesk.application.port.in.SlaEscalationUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SlaEscalationJob {

    private static final Logger log = LoggerFactory.getLogger(SlaEscalationJob.class);
    private final SlaEscalationUseCase escalation;

    public SlaEscalationJob(SlaEscalationUseCase escalation) {
        this.escalation = escalation;
    }

    @Scheduled(fixedDelayString = "${supportdesk.sla.escalation-delay:PT5M}")
    public void escalate() {
        int count = escalation.escalateBreachedTickets();
        if (count > 0) {
            log.warn("Escalated {} SLA-breached tickets", count);
        }
    }
}
