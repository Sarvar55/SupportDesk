package com.codems.supportdesk.common.security;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SecurityPathsTest {

    private final SecurityPaths paths = new SecurityPaths();

    @Test
    void declaresAdminExclusivePathsIndividually() {
        assertEquals(List.of(
                "/api/admin/users/*/role"
        ), paths.adminPaths());
    }

    @Test
    void declaresAgentOperationsIndividually() {
        assertEquals(List.of(
                "/api/tickets/*/assignment",
                "/api/tickets/*/assignment/automatic",
                "/api/tickets/*/status"
        ), paths.agentPaths());
    }

    @Test
    void adminExclusiveAndAgentPathsDoNotOverlap() {
        assertTrue(Collections.disjoint(paths.adminPaths(), paths.agentPaths()));
    }
}
