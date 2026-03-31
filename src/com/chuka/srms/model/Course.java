package com.chuka.srms.model;

import java.util.Objects;

/**
 * Course entity class modeling Chuka University course offering per ACW requirements.
 * 
 * OOP Principles Applied:
 * - Encapsulation: Private fields, public accessors
 * - Real-world entity: courseId (PK), credits, department for allocation/enrollment
 * 
 * File I/O: CSV format for data/courses.txt (NIO.2 compliance)
 * 
 * Used across layers: View (CoursePanel) → Service → DAO
 * 
 * @author YourName
 */
public class Course {
    private String courseId;     // Unique PK e.g. "CSCI223"
    private String courseName;   // Full name e.g. "Introduction to Java Programming"
    private int credits;         // Academic credits (3-4 typical)
    private String department;   // e.g. "Computer Science"

    /**
     * ACW-specified constructor for Course instantiation
     */
    public Course(String courseId, String courseName, int credits, String department) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.credits = credits;
        this.department = department;
    }

    // Getters/Setters - validation in Service layer (e.g. credits >0)
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    /**
     * CSV string for file persistence (ACW File I/O requirement)
     * Format: courseId,courseName,credits,department
     */
    @Override
    public String toString() {
        return String.join(",", courseId, courseName, String.valueOf(credits), department);
    }

    /**
     * Parse CSV line for file loading
     */
    public static Course fromString(String line) {
        String[] parts = line.split(",", -1);
        return new Course(parts[0], parts[1], Integer.parseInt(parts[2]), parts[3]);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course course)) return false;
        return Objects.equals(courseId, course.courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }
}
