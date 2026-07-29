package com.codems.supportdesk.application.port.out;

import com.codems.supportdesk.domain.model.User;

public interface TokenPort {

    String create(User user);
}
