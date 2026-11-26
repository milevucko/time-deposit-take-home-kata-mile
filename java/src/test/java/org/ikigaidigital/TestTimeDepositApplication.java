package org.ikigaidigital;

import org.springframework.boot.SpringApplication;

/**
 * Runs the app locally with `./mvnw spring-boot:test-run`: PostgreSQL is started with Testcontainers and the
 * "demo" profile seeds example deposits, so the endpoints can be tried in Swagger UI without any setup.
 */
public class TestTimeDepositApplication {

    public static void main(String[] args) {
        SpringApplication.from(TimeDepositApplication::main)
                .with(TestcontainersConfiguration.class)
                .withAdditionalProfiles("demo")
                .run(args);
    }
}
