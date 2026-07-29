package com.codems.supportdesk.application.port.out;

import com.codems.supportdesk.domain.model.User;
import java.util.List;

public interface AssignmentStrategyPort {

    User choose(List<User> availableAgents);
}
