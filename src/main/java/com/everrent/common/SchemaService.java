package com.everrent.common;

import java.util.Set;
import org.springframework.stereotype.Service;

@Service
class SchemaService {
    static final Set<String> TABLES = Set.of(
        "users", "email_verifications", "social_accounts", "categories",
        "items", "item_images", "item_unavailable_periods", "reservations",
        "reservation_events", "rentals", "rental_events", "condition_reports",
        "condition_images", "reports", "chat_rooms", "chat_participants", "chat_messages");
    private final SchemaRepository repository;

    SchemaService(SchemaRepository repository) { this.repository = repository; }

    Health check() { return evaluate(repository.objects()); }

    static Health evaluate(Set<String> objects) {
        long count = TABLES.stream().filter(objects::contains).count();
        boolean gist = objects.contains("extension:btree_gist");
        boolean exclusions = objects.contains("reservations:ex_reservations_approved_no_overlap")
            && objects.contains("item_unavailable_periods:ex_item_unavailable_no_overlap");
        return new Health(count == TABLES.size() && gist && exclusions ? "UP" : "DOWN",
            count, gist, exclusions);
    }

    public record Health(String status, long matchedTables, boolean btreeGist, boolean exclusions) {}
}
