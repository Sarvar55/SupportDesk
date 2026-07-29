package com.codems.supportdesk.application.port.in;

public interface AuthUseCase {

    AuthResult register(RegisterCommand command);

    AuthResult login(LoginCommand command);

    record RegisterCommand(String email, String password, String displayName) {}

    record LoginCommand(String email, String password) {}

    record AuthResult(Long userId, String email, String displayName, String role, String accessToken) {}
}
