package com.codeguard.testing;

import java.util.List;

/**
 * Generates valid and invalid equivalence class partitions for non-numeric data types.
 */
public class EquivalencePartitionAnalyzer {

    public List<String> getStringPartitions() {
        return List.of(
                "null",                     // Invalid (Null)
                "\"\"",                     // Boundary (Empty string)
                "\"   \"",                  // Boundary (Whitespace only)
                "\"standardInput\"",        // Valid (Standard input)
                "\"user@example.com\"",     // Valid (Special characters)
                "\"" + "A".repeat(256) + "\"" // Invalid / Extreme (Oversized string)
        );
    }

    public List<String> getBooleanPartitions() {
        return List.of("true", "false");
    }

    public List<String> getPartitionsForType(String typeName) {
        if (typeName == null) return List.of("null");
        String norm = typeName.trim().toLowerCase();

        if (norm.equals("string")) {
            return getStringPartitions();
        } else if (norm.equals("boolean")) {
            return getBooleanPartitions();
        } else if (norm.contains("list") || norm.contains("set") || norm.contains("collection")) {
            return List.of("null", "Collections.emptyList()", "List.of(\"item\")");
        }
        return List.of("null");
    }
}
