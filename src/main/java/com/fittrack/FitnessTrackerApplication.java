package com.fittrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Entry Point for the Online Fitness Tracking Application.
 */
@SpringBootApplication
public class FitnessTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FitnessTrackerApplication.class, args);
        System.out.println("\n=======================================================");
        System.out.println("  FITNESS TRACKER APPLICATION STARTED SUCCESSFULLY!");
        System.out.println("  Access App:     http://localhost:8080");
        System.out.println("  H2 Console:     http://localhost:8080/h2-console");
        System.out.println("  Admin Login:    admin@fittrack.com / admin123");
        System.out.println("  User Login:     john@example.com / user123");
        System.out.println("=======================================================\n");
    }
}
