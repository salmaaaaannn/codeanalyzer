package com.codeguard.testing;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates boundary value test input combinations for primitive numeric data types.
 */
public class BoundaryValueAnalyzer {

    public List<String> generateIntegerBoundaries() {
        return List.of(
                String.valueOf(Integer.MIN_VALUE),
                String.valueOf(-1),
                "0",
                "1",
                String.valueOf(Integer.MAX_VALUE)
        );
    }

    public List<String> generateLongBoundaries() {
        return List.of(
                String.valueOf(Long.MIN_VALUE) + "L",
                "-1L",
                "0L",
                "1L",
                String.valueOf(Long.MAX_VALUE) + "L"
        );
    }

    public List<String> generateDoubleBoundaries() {
        return List.of(
                "-1.0",
                "0.0",
                "0.0001",
                "1.0",
                String.valueOf(Double.MAX_VALUE)
        );
    }

    public List<String> getBoundariesForType(String typeName) {
        if (typeName == null) return List.of("null");
        String norm = typeName.trim().toLowerCase();

        if (norm.equals("int") || norm.equals("integer")) {
            return generateIntegerBoundaries();
        } else if (norm.equals("long")) {
            return generateLongBoundaries();
        } else if (norm.equals("double") || norm.equals("float")) {
            return generateDoubleBoundaries();
        } else if (norm.equals("short") || norm.equals("byte")) {
            return List.of("-1", "0", "1");
        }
        return List.of("null");
    }
}
