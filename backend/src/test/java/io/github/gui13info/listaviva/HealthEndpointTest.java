package io.github.gui13info.listaviva;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import com.jayway.jsonpath.JsonPath;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestPropertySource("classpath:application.properties")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.flyway.locations=classpath:db/migration,classpath:db/test-migration",
        "spring.datasource.hikari.connection-timeout=3000",
        "spring.datasource.hikari.validation-timeout=1500"
})
class HealthEndpointTest {
    private static final String APP_PASSWORD = UUID.randomUUID().toString();
    private static final String MIGRATOR_PASSWORD = UUID.randomUUID().toString();

    @Container
    static final PostgreSQLContainer postgres = new PostgreSQLContainer(
            "postgres@sha256:d010eedf02d9fddccef1645e12d6ea4154b2b412606e130bc2149740613fcbc0")
            .withDatabaseName("listaviva")
            .withUrlParam("currentSchema", "listaviva")
            .withUsername("postgres")
            .withPassword(UUID.randomUUID().toString())
            .withEnv("POSTGRES_INITDB_ARGS", "--auth-host=scram-sha-256")
            .withEnv("APP_PASSWORD", APP_PASSWORD)
            .withEnv("MIGRATOR_PASSWORD", MIGRATOR_PASSWORD)
            .withCopyFileToContainer(MountableFile.forHostPath(
                    Path.of("../infrastructure/postgres/init/01-create-roles.sh"), 0755),
                    "/docker-entrypoint-initdb.d/01-create-roles.sh");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", postgres::getJdbcUrl);
        properties.add("spring.datasource.password", () -> APP_PASSWORD);
        properties.add("spring.flyway.password", () -> MIGRATOR_PASSWORD);
    }

    @LocalServerPort
    private int port;

    @Test
    void applicationConnectsWithRestrictedPrivileges(@Autowired JdbcClient jdbc) {
        assertThat(jdbc.sql("SELECT current_user").query(String.class).single()).isEqualTo("listaviva_app");
        assertThat(jdbc.sql("SELECT current_schema()").query(String.class).single()).isEqualTo("listaviva");
        assertThat(jdbc.sql("SELECT has_schema_privilege(current_user, 'listaviva', 'CREATE')")
                .query(Boolean.class).single()).isFalse();
        assertThat(jdbc.sql("SELECT has_table_privilege(current_user, 'listaviva.flyway_schema_history', 'UPDATE')")
                .query(Boolean.class).single()).isFalse();
    }

    @Test
    void startupMigrationIsRecordedAndRepeatableStartupDoesNoWork(@Autowired Flyway flyway) {
        var migration = flyway.info().current();
        assertThat(migration.getScript()).isEqualTo("V1__verify_flyway.sql");
        assertThat(migration.getInstalledBy()).isEqualTo("listaviva_migrator");
        flyway.validate();
        assertThat(flyway.migrate().migrationsExecuted).isZero();
    }

    @Test
    void reportsUpWithoutHealthDetails() throws Exception {
        var response = get("/actuator/health");

        assertThat(response.statusCode()).isEqualTo(200);
        Map<String, Object> health = JsonPath.parse(response.body()).read("$");
        assertThat(health).containsEntry("status", "UP").doesNotContainKeys("components", "details");
    }

    @Test
    void keepsEnvironmentEndpointUnexposed() throws Exception {
        assertThat(get("/actuator/env").statusCode()).isEqualTo(404);
    }

    @Test
    @Order(Integer.MAX_VALUE) // Este cenário encerra o banco compartilhado pela classe.
    void reportsDownWhenPostgresStops() throws Exception {
        assertThat(get("/actuator/health").statusCode()).isEqualTo(200);
        postgres.stop();

        var response = get("/actuator/health");
        assertThat(response.statusCode()).isEqualTo(503);
        Map<String, Object> health = JsonPath.parse(response.body()).read("$");
        assertThat(health).containsEntry("status", "DOWN").doesNotContainKeys("components", "details");
    }

    private HttpResponse<String> get(String path) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }
}
