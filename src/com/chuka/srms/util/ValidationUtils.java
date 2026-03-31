package com.chuka.srms.util;

public class ValidationUtils {
    public static void requireNotBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void requirePositive(int value, String message) {
        if (value <= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void requireRange(int value, int min, int max, String message) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * PDF Section 7.2: A passing score is defined as above 40%
     * Standard Chuka University grading: A, B+, B, C+, C, D are passes.
     */
    public static boolean isPassingGrade(String grade) {
        if (grade == null) return false;
        String upperGrade = grade.trim().toUpperCase();
        return upperGrade.equals("A") || upperGrade.equals("B+") || upperGrade.equals("B") ||
               upperGrade.equals("C+") || upperGrade.equals("C") || upperGrade.equals("D");
    }

    public static boolean isPassingScore(int score) {
        return score >= 40;
    }
}