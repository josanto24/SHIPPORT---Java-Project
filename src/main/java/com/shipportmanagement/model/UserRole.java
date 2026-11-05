package com.shipportmanagement.model;

/**
 * Phase 1 Role Enum for Ship & Port Management System.
 * Distinguishes normal operational users from system administrators.
 */
public enum UserRole {
    USER,
    ADMIN;

    /**
     * Converts a string to UserRole safely, ignoring case and trimming whitespace.
     * Demonstrates Core Java String handling.
     *
     * @param roleName string representation of role
     * @return matching UserRole or USER as default
     */
    public static UserRole fromString(String roleName) {
        if (roleName == null || roleName.trim().isEmpty()) {
            return USER;
        }
        try {
            return UserRole.valueOf(roleName.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return USER;
        }
    }
}
