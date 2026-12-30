package io.github.gui13info.listaviva;

import java.util.Map;

import com.jayway.jsonpath.JsonPath;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.assertj.core.api.Assertions.assertThat;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class HealthEndpointTest extends PostgresHttpTest {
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
        assertThat(migration.getScript()).isEqualTo("V1__create_lists_and_items.sql");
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
}
