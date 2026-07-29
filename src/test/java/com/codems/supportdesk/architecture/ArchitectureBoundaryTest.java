package com.codems.supportdesk.architecture;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ArchitectureBoundaryTest {

    private static final List<String> DOMAIN_FORBIDDEN_DEPENDENCIES = List.of(
            "org.springframework",
            "jakarta.persistence",
            "jakarta.servlet",
            "io.swagger",
            "com.codems.supportdesk.adapter",
            "com.codems.supportdesk.application",
            "com.codems.supportdesk.common"
    );

    private static final List<String> APPLICATION_FORBIDDEN_DEPENDENCIES = List.of(
            "jakarta.persistence",
            "jakarta.servlet",
            "io.swagger",
            "com.codems.supportdesk.adapter"
    );

    @Test
    void domainRemainsFrameworkIndependent() throws IOException {
        assertNoImports(Path.of("src/main/java/com/codems/supportdesk/domain"),
                DOMAIN_FORBIDDEN_DEPENDENCIES);
    }

    @Test
    void applicationDoesNotDependOnAdaptersOrTransportAndPersistenceApis() throws IOException {
        assertNoImports(Path.of("src/main/java/com/codems/supportdesk/application"),
                APPLICATION_FORBIDDEN_DEPENDENCIES);
    }

    private static void assertNoImports(Path root, List<String> forbiddenDependencies) throws IOException {
        List<Path> sourceFiles;
        try (var paths = Files.walk(root)) {
            sourceFiles = paths.filter(path -> path.toString().endsWith(".java")).toList();
        }

        for (Path sourceFile : sourceFiles) {
            String source = Files.readString(sourceFile);
            for (String forbidden : forbiddenDependencies) {
                assertTrue(!source.contains("import " + forbidden),
                        () -> sourceFile + " must not depend on " + forbidden);
            }
        }
    }
}
