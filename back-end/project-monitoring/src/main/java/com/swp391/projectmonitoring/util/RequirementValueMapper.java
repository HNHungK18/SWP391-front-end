package com.swp391.projectmonitoring.util;

public final class RequirementValueMapper {

    private RequirementValueMapper() {}

    // DB constraints:
    // Priority: HIGH | MED | LOW
    // Status: OPEN | IN_PROGRESS | DONE | CANCELLED

    public static String normalizePriorityForDb(String raw) {
        if (raw == null || raw.isBlank()) {
            return "MED";
        }
        String v = raw.trim().toUpperCase();
        return switch (v) {
            case "HIGH" -> "HIGH";
            case "MED", "MEDIUM" -> "MED";
            case "LOW" -> "LOW";
            case "CRITICAL" -> "HIGH";
            default -> "MED";
        };
    }

    public static String normalizeStatusForDb(String raw) {
        if (raw == null || raw.isBlank()) {
            return "OPEN";
        }
        String v = raw.trim().toUpperCase();
        return switch (v) {
            case "OPEN" -> "OPEN";
            case "TODO" -> "OPEN";
            case "IN_PROGRESS" -> "IN_PROGRESS";
            case "DONE" -> "DONE";
            case "CANCELLED" -> "CANCELLED";
            default -> "OPEN";
        };
    }

    public static String denormalizePriorityForUi(String db) {
        if (db == null || db.isBlank()) {
            return null;
        }
        String v = db.trim().toUpperCase();
        return switch (v) {
            case "MED" -> "MEDIUM";
            default -> v;
        };
    }

    public static String denormalizeStatusForUi(String db) {
        if (db == null || db.isBlank()) {
            return null;
        }
        String v = db.trim().toUpperCase();
        return switch (v) {
            case "OPEN" -> "TODO";
            default -> v;
        };
    }
}

