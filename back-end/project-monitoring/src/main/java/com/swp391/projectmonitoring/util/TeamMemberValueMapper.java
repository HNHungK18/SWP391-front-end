package com.swp391.projectmonitoring.util;

public final class TeamMemberValueMapper {

    private TeamMemberValueMapper() {}

    // DB constraint (dbo.TeamMember):
    // Status: ACTIVE | LEFT
    // Role: MEMBER | LEADER

    public static String normalizeStatusForDb(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String v = raw.trim().toUpperCase();
        return switch (v) {
            case "ACTIVE" -> "ACTIVE";
            case "LEFT" -> "LEFT";
            // Frontend historically uses INACTIVE as "removed/left team"
            case "INACTIVE" -> "LEFT";
            default -> null;
        };
    }

    public static String denormalizeStatusForUi(String db) {
        if (db == null || db.isBlank()) {
            return null;
        }
        String v = db.trim().toUpperCase();
        return switch (v) {
            case "LEFT" -> "INACTIVE";
            default -> v;
        };
    }
}

