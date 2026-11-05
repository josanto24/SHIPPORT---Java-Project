package com.shipportmanagement;

import com.shipportmanagement.model.User;
import com.shipportmanagement.model.UserRole;
import com.shipportmanagement.exception.InvalidUserException;
import com.shipportmanagement.service.UserService;
import com.shipportmanagement.security.BcryptSha256PasswordEncoder;

/**
 * Phase 1 Standalone Demonstration & Testing Program
 * 
 * Demonstrates Core Java Concepts (CLO1):
 * 1. User Entity Class Identification
 * 2. Encapsulation (private fields, public getters/setters)
 * 3. Overloaded Constructors
 * 4. Java String Handling (trimming, null/empty checks, case comparison)
 * 5. Java Validation Methods
 * 6. Role & Credential Verification
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("SHIPPORT – Phase 1 Core Java Validation & Testing");
        System.out.println("==================================================");

        BcryptSha256PasswordEncoder passwordEncoder = new BcryptSha256PasswordEncoder();
        UserService userService = new UserService(passwordEncoder);

        // 1. CONSTRUCTOR & ENCAPSULATION DEMONSTRATION
        System.out.println("\n[1] Testing User Object Creation & Encapsulation:");
        String adminExamplePassword = "example-admin-passphrase";
        User adminUser = new User("JOSANTO", "admin", passwordEncoder.encode(adminExamplePassword), UserRole.ADMIN);
        System.out.println("Created Admin User: " + adminUser);
        System.out.println("  - Username: " + adminUser.getUsername());
        System.out.println("  - Display Name: " + adminUser.getDisplayName());
        System.out.println("  - Role: " + adminUser.getRole());
        System.out.println("  - Is Admin? " + adminUser.isAdmin());

        String userExamplePassword = "example-user-passphrase";
        User normalUser = new User("gauri", passwordEncoder.encode(userExamplePassword), "USER");
        System.out.println("\nCreated Normal User: " + normalUser);
        System.out.println("  - Username: " + normalUser.getUsername());
        System.out.println("  - Display Name: " + normalUser.getDisplayName());
        System.out.println("  - Role: " + normalUser.getRole());
        System.out.println("  - Is Admin? " + normalUser.isAdmin());

        // 2. JAVA STRING HANDLING & VALIDATION DEMONSTRATION
        System.out.println("\n[2] Testing Java String Handling & Validation:");

        // Valid user check
        System.out.println("  - Admin user valid? " + adminUser.isValidUser());
        System.out.println("  - Normal user valid? " + normalUser.isValidUser());

        // Blank username test
        User blankUser = new User("   ", "pass123", UserRole.USER);
        System.out.println("  - Blank username user valid? " + blankUser.isValidUser());
        try {
            userService.validateUser(blankUser);
            System.out.println("  - Validation: PASSED (Unexpected)");
        } catch (InvalidUserException e) {
            System.out.println("  - Validation Catch: Successfully caught -> " + e.getMessage());
        }

        // Blank password test
        User blankPassUser = new User("jewel", "   ", UserRole.USER);
        System.out.println("  - Blank password user valid? " + blankPassUser.isValidUser());
        try {
            userService.validateUser(blankPassUser);
            System.out.println("  - Validation: PASSED (Unexpected)");
        } catch (InvalidUserException e) {
            System.out.println("  - Validation Catch: Successfully caught -> " + e.getMessage());
        }

        // 3. CREDENTIAL COMPARISON DEMONSTRATION
        System.out.println("\n[3] Testing Credential Verification:");
        System.out.println("  - Correct example password matches? " + passwordEncoder.matches(adminExamplePassword, adminUser.getPassword()));
        System.out.println("  - Incorrect example password matches? " + passwordEncoder.matches("incorrect-example", adminUser.getPassword()));

        try {
            boolean authGauri = userService.authenticate(normalUser, "gauri", userExamplePassword);
            System.out.println("  - Authentication sample user: " + (authGauri ? "SUCCESS" : "FAILED"));
        } catch (InvalidUserException e) {
            System.out.println("  - Auth Error: " + e.getMessage());
        }

        System.out.println("\n==================================================");
        System.out.println("Phase 1 Core Java tests completed successfully.");
        System.out.println("==================================================");
    }
}
