package com.shipportmanagement.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.UniqueConstraint;

/**
 * Phase 1 Core Entity: User
 * Represents a registered user or administrator in the Ship & Port Management System.
 * 
 * Demonstrates Core Java concepts:
 * - Encapsulation with private attributes and public getters/setters
 * - Overloaded constructors for different initialization scenarios
 * - Java String handling (trimming, null/blank validation, equality checking)
 * - Enum-based role management
 */
@Entity
@Table(name = "users", uniqueConstraints = {
        @UniqueConstraint(name = "uk_users_username", columnNames = "username")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "display_name", nullable = true, length = 100)
    private String displayName;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserRole role;

    @ManyToOne
    @JoinColumn(name = "ship_id", unique = true)
    private Ship ship;

    /**
     * Default no-argument constructor required by JPA and JavaBeans conventions.
     */
    public User() {
    }

    /**
     * Convenience constructor with username, password, and String role.
     * Demonstrates String case handling and Enum conversion.
     *
     * @param username user login name
     * @param password user secret password
     * @param role user role as String ("USER" or "ADMIN")
     */
    public User(String username, String password, String role) {
        this.username = (username != null) ? username.trim() : null;
        this.password = password;
        this.fullName = this.username;
        this.displayName = this.username;
        this.role = (role != null) ? UserRole.fromString(role) : UserRole.USER;
    }

    /**
     * Convenience constructor with username, password, and UserRole enum.
     *
     * @param username user login name
     * @param password user secret password
     * @param role user role enum
     */
    public User(String username, String password, UserRole role) {
        this.username = (username != null) ? username.trim() : null;
        this.password = password;
        this.fullName = this.username;
        this.displayName = this.username;
        this.role = (role != null) ? role : UserRole.USER;
    }

    /**
     * Full constructor for user creation with display name.
     *
     * @param fullName the display name of the user
     * @param username unique username
     * @param password account password
     * @param role user role (USER or ADMIN)
     */
    public User(String fullName, String username, String password, UserRole role) {
        this.fullName = (fullName != null) ? fullName.trim() : "";
        this.displayName = this.fullName;
        this.username = (username != null) ? username.trim() : "";
        this.password = password;
        this.role = (role != null) ? role : UserRole.USER;
    }

    /**
     * Complete constructor including primary key ID.
     */
    public User(Long id, String fullName, String username, String password, UserRole role) {
        this.id = id;
        this.fullName = (fullName != null) ? fullName.trim() : "";
        this.displayName = this.fullName;
        this.username = (username != null) ? username.trim() : "";
        this.password = password;
        this.role = (role != null) ? role : UserRole.USER;
    }

    // ==========================================
    // GETTERS AND SETTERS (ENCAPSULATION)
    // ==========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return (fullName != null && !fullName.isEmpty()) ? fullName : displayName;
    }

    public void setFullName(String fullName) {
        this.fullName = (fullName != null) ? fullName.trim() : null;
        if (this.displayName == null || this.displayName.isEmpty()) {
            this.displayName = this.fullName;
        }
    }

    public String getDisplayName() {
        if (displayName != null && !displayName.isEmpty()) {
            return displayName;
        }
        if (fullName != null && !fullName.isEmpty()) {
            return fullName;
        }
        return username;
    }

    public void setDisplayName(String displayName) {
        this.displayName = (displayName != null) ? displayName.trim() : null;
        if (this.fullName == null || this.fullName.isEmpty()) {
            this.fullName = this.displayName;
        }
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = (username != null) ? username.trim() : null;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Ship getShip() { return ship; }

    public void setShip(Ship ship) { this.ship = ship; }

    // ==========================================
    // CORE JAVA STRING VALIDATION & METHODS
    // ==========================================

    /**
     * Validates that username and password are not null and not blank.
     * Demonstrates Core Java String handling (null checking and trimming).
     *
     * @return true if both username and password are valid non-empty strings
     */
    public boolean isValidUser() {
        return username != null
                && !username.trim().isEmpty()
                && password != null
                && !password.trim().isEmpty();
    }

    /**
     * Checks if this user holds the specified role.
     *
     * @param targetRole the role to check
     * @return true if user has this role
     */
    public boolean hasRole(UserRole targetRole) {
        return this.role != null && this.role == targetRole;
    }

    /**
     * Checks if the user has administrator privileges.
     *
     * @return true if role is ADMIN
     */
    public boolean isAdmin() {
        return this.role == UserRole.ADMIN;
    }

    @Override
    public String toString() {
        return "User[id=" + id + ", username=" + username + ", displayName=" + getDisplayName() + ", role=" + role + "]";
    }
}
