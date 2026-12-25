package com.tomato;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class BaseIntegrationTest {

    static final boolean IS_CI = System.getenv("CI") != null;

    static PostgreSQLContainer<?> postgres;
    static GenericContainer<?> redis;
    static RabbitMQContainer rabbitmq;

    static {
        if (!IS_CI) {
            postgres = new PostgreSQLContainer<>("postgres:16-alpine");
            redis = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);
            rabbitmq = new RabbitMQContainer("rabbitmq:3.13-management-alpine");
            postgres.start();
            redis.start();
            rabbitmq.start();
        }
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        if (!IS_CI) {
            registry.add("spring.datasource.url", postgres::getJdbcUrl);
            registry.add("spring.datasource.username", postgres::getUsername);
            registry.add("spring.datasource.password", postgres::getPassword);
            registry.add("spring.data.redis.host", redis::getHost);
            registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
            registry.add("spring.rabbitmq.host", rabbitmq::getHost);
            registry.add("spring.rabbitmq.port", rabbitmq::getAmqpPort);
            registry.add("spring.rabbitmq.username", rabbitmq::getAdminUsername);
            registry.add("spring.rabbitmq.password", rabbitmq::getAdminPassword);
        }
        registry.add("spring.ai.openai.api-key", () -> "dummy-key");
    }
}
