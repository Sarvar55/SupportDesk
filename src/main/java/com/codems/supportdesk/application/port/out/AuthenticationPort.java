package com.codems.supportdesk.application.port.out;

import com.codems.supportdesk.domain.model.User;

public interface AuthenticationPort {

    User authenticate(String email, String password);
}
