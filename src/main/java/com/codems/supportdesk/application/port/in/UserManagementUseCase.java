package com.codems.supportdesk.application.port.in;

import com.codems.supportdesk.domain.model.User;
import com.codems.supportdesk.domain.model.Role;

public interface UserManagementUseCase {

    User changeRole(long userId, Role role);
}
