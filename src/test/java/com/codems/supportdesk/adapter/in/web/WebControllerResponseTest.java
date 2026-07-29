package com.codems.supportdesk.adapter.in.web;

import java.lang.reflect.Method;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebControllerResponseTest {

    @Test
    void everyControllerEndpointReturnsResponseEntity() {
        List.of(AuthController.class, TicketController.class, AdminUserController.class)
                .forEach(this::assertEndpointReturnTypes);
    }

    private void assertEndpointReturnTypes(Class<?> controllerType) {
        for (Method method : controllerType.getDeclaredMethods()) {
            boolean endpoint = List.of(method.getDeclaredAnnotations()).stream()
                    .anyMatch(annotation -> annotation.annotationType().getSimpleName().endsWith("Mapping"));
            if (endpoint) {
                assertEquals(ResponseEntity.class, method.getReturnType(),
                        () -> controllerType.getSimpleName() + "#" + method.getName()
                                + " must return ResponseEntity");
            }
        }
    }
}
