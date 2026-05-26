package org.test.task.integration.config;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@AutoConfigureMockMvc
@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ContextConfiguration(initializers = AbstractIntegrationTest.Initializer.class)
public abstract class AbstractIntegrationTest {

    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        private static final PostgreSQLContainer<?> POSTGIS =
                new PostgreSQLContainer<>(
                        DockerImageName.parse("postgis/postgis:16-3.4")
                                .asCompatibleSubstituteFor("postgres")
                        ).withDatabaseName("testdb")
                        .withUsername("test")
                        .withPassword("test");

        static {
            POSTGIS.start();
        }

        @Override
        public void initialize(ConfigurableApplicationContext context) {
            TestPropertyValues.of(
                    "spring.datasource.url=" + POSTGIS.getJdbcUrl(),
                    "spring.datasource.username=" + POSTGIS.getUsername(),
                    "spring.datasource.password=" + POSTGIS.getPassword()
            ).applyTo(context);
        }
    }

}