package io.github.gui13info.listaviva;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

@Testcontainers
@TestPropertySource("classpath:application.properties")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.hikari.connection-timeout=3000",
        "spring.datasource.hikari.validation-timeout=1500"
})
@DirtiesContext
abstract class PostgresHttpTest {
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

    protected HttpResponse<String> get(String path) throws IOException, InterruptedException {
        return send(path, HttpRequest.BodyPublishers.noBody(), "GET");
    }

    protected HttpResponse<String> post(String path, String json) throws IOException, InterruptedException {
        return send(path, HttpRequest.BodyPublishers.ofString(json), "POST");
    }

    protected HttpResponse<String> put(String path, String json) throws IOException, InterruptedException {
        return send(path, HttpRequest.BodyPublishers.ofString(json), "PUT");
    }

    protected HttpResponse<String> delete(String path) throws IOException, InterruptedException {
        return send(path, HttpRequest.BodyPublishers.noBody(), "DELETE");
    }

    private HttpResponse<String> send(String path, HttpRequest.BodyPublisher body, String method)
            throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .method(method, body)
                .build();

        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }
}
