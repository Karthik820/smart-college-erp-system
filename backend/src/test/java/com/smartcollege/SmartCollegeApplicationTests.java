package com.smartcollege;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test: boots the full application context against an isolated in-memory
 * H2 database (the "test" profile), exercising Spring wiring, Flyway migrations,
 * security and JPA mappings. Fails if any bean fails to wire or a migration breaks.
 */
@SpringBootTest
@ActiveProfiles("test")
class SmartCollegeApplicationTests {

    @Test
    void contextLoads() {
    }
}
