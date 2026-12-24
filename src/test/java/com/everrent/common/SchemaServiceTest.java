package com.everrent.common;

import java.util.HashSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SchemaServiceTest {
    private final HashSet<String> objects = new HashSet<>(SchemaService.TABLES);

    SchemaServiceTest() {
        objects.add("extension:btree_gist");
        objects.add("reservations:ex_reservations_approved_no_overlap");
        objects.add("item_unavailable_periods:ex_item_unavailable_no_overlap");
    }

    @Test void completeSchema() {
        assertEquals(new SchemaService.Health("UP", 17, true, true), SchemaService.evaluate(objects));
    }

    @Test void unrelatedTableCannotReplaceUsers() {
        objects.remove("users");
        objects.add("another_table");
        assertEquals("DOWN", SchemaService.evaluate(objects).status());
    }

    @Test void missingExtension() {
        objects.remove("extension:btree_gist");
        assertEquals("DOWN", SchemaService.evaluate(objects).status());
    }

    @Test void missingExclusion() {
        objects.remove("reservations:ex_reservations_approved_no_overlap");
        assertEquals("DOWN", SchemaService.evaluate(objects).status());
    }
}
