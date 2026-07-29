package com.codems.supportdesk.application.exception;

import com.codems.supportdesk.common.exceptions.types.BaseException;
import com.codems.supportdesk.common.exceptions.types.CommonErrorType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BaseExceptionTest {

    @Test
    void createsExceptionFromCentralErrorType() {
        BaseException exception = BaseException.of(CommonErrorType.CONFLICT);

        assertEquals("COMMON_004", exception.getCode());
        assertEquals("Resource conflict", exception.getMessage());
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertNull(exception.getValidationErrors());
        assertNull(exception.getDetails());
    }

    @Test
    void specializedExceptionKeepsDetailsAndStatus() {
        NotFoundException exception = new NotFoundException("Ticket", 42L);

        assertEquals("COMMON_003", exception.getCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("Ticket", exception.getDetails().get("resource"));
        assertEquals(42L, exception.getDetails().get("id"));
    }

    @Test
    void authenticationFailureUsesUnauthorizedInsteadOfConflict() {
        UnauthorizedException exception = new UnauthorizedException("Invalid credentials");

        assertEquals("SECURITY_001", exception.getCode());
        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
    }
}
