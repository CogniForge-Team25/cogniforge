package com.cogniforge.controls;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

// Runs against the database: locally the Docker db (DB_PASSWORD must be set), in CI a PostgreSQL service container.
@SpringBootTest
class FrameworkSeedTest {

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void iso27001SeedLoadsAll93Clauses() {
        Integer count = jdbc.queryForObject(
                "select count(*) from requirements r " +
                "join frameworks f on f.id = r.framework_id " +
                "where f.code = 'ISO27001'", Integer.class);
        assertThat(count).isEqualTo(93);
    }

    @Test
    void clauseReferencesAreUniqueAndComplete() {
        Integer duplicates = jdbc.queryForObject(
                "select count(*) - count(distinct clause_ref) from requirements", Integer.class);
        assertThat(duplicates).isZero();
    }
}
