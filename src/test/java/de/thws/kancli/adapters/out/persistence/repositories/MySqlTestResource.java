package de.thws.kancli.adapters.out.persistence.repositories;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.MySQLContainer;
import java.util.Map;

public class MySqlTestResource implements QuarkusTestResourceLifecycleManager {
    @SuppressWarnings("resource")
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.0")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test");

    @Override
    public Map<String, String> start() {
        MYSQL.start();
        return Map.of(
            "quarkus.datasource.jdbc.url", MYSQL.getJdbcUrl(),
            "quarkus.datasource.username", MYSQL.getUsername(),
            "quarkus.datasource.password", MYSQL.getPassword(),
            "quarkus.hibernate-orm.database.generation", "drop-and-create"
        );
    }

    @Override
    public void stop() {
        MYSQL.stop();
    }
}
