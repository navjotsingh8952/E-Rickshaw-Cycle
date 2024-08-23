package com.projects.solace;

public class Constants {
    public enum UserType {
        DRIVER, STUDENT
    }
    // Method to get the enum value from a string
    public static UserType getUserTypeFromString(String userTypeString) {
        try {
            // Convert the string to the corresponding enum constant
            return UserType.valueOf(userTypeString.toUpperCase()); // Ensures case insensitivity
        } catch (IllegalArgumentException e) {
            // Handle the case where the string does not match any enum constants
            return null; // or throw an exception, depending on your use case
        }
    }

}
