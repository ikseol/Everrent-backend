package com.everrent.common;

import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class SchemaRepository {
    private final JdbcTemplate jdbc;

    SchemaRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    Set<String> objects() {
        return Set.copyOf(jdbc.queryForList("""
            SELECT tablename::text FROM pg_tables WHERE schemaname = 'public'
            UNION ALL
            SELECT 'extension:' || extname FROM pg_extension WHERE extname = 'btree_gist'
            UNION ALL
            SELECT r.relname || ':' || c.conname
              FROM pg_constraint c JOIN pg_class r ON r.oid = c.conrelid
              JOIN pg_namespace n ON n.oid = r.relnamespace
             WHERE n.nspname = 'public' AND c.contype = 'x' AND c.convalidated
            """, String.class));
    }
}
