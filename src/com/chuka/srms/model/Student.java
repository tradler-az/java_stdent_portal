package com.chuka.srms.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Student entity class that models a real-world Chuka University student as per ACW objectives.
 * 
 * Applies OOP Principles:
 * - Encapsulation: Private fields with public getters/setters
 * - Real-world modeling: studentId (PK), personal details, academic status for progression/graduation
 * 
 * File I/O Support: CSV serialization via toString() / fromString() for data/students.txt persistence
 * 
 * Used in layered architecture: Presentation→Service→DAO
 * 
 * @author YourName (Chuka University ACW implementation)
 */
public class Student {
    // Encapsulated fields matching ACW Student Entity spec
    private String studentId;        // Unique ID e.g. CHUKA/COMP/2024/001 (PK)
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;   // java.time.LocalDate for modern date handling
    private String major;            // e.g. "Computer Science"
    private int currentSemester;     // 1-2
    private int currentYear;         // 1-4
    private String academicStatus;   // "Active", "Probation", "Cleared for Graduation"

    /**
     * Constructor matching ACW specification for Student creation
     * @param studentId primary key
     * @param firstName student's first name
     * @param lastName student's last name
     * @param dateOfBirth birth date
     * @param major academic program
     * @param currentSemester 1 or 2
     * @param currentYear 1-4
     * @param academicStatus current standing
     */
    public Student(String studentId, String firstName, String lastName, LocalDate dateOfBirth, String major,
                   int currentSemester, int currentYear, String academicStatus) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.major = major;
        this.currentSemester = currentSemester;
        this.currentYear = currentYear;
        this.academicStatus = academicStatus;
    }

    // Standard getters/setters with potential validation hooks (enhanced in service layer)
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public int getCurrentSemester() { return currentSemester; }
    public void setCurrentSemester(int currentSemester) { this.currentSemester = currentSemester; }

    public int getCurrentYear() { return currentYear; }
    public void setCurrentYear(int currentYear) { this.currentYear = currentYear; }

    public String getAcademicStatus() { return academicStatus; }
    public void setAcademicStatus(String academicStatus) { this.academicStatus = academicStatus; }

    /**
     * Utility for display - full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * CSV serialization for File I/O persistence (ACW requirement)
     * Format: studentId,firstName,lastName,dateOfBirth,major,currentSemester,currentYear,academicStatus
     */
    @Override
    public String toString() {
        return String.join(",", studentId, firstName, lastName, dateOfBirth.toString(), major,
                String.valueOf(currentSemester), String.valueOf(currentYear), academicStatus);
    }

    /**
     * Deserialize from CSV line for File I/O loading
     * Handles variable-length with -1 limit
     * @param line CSV line from students.txt
     * @return Student instance
     */
    public static Student fromString(String line) {
        String[] parts = line.split(",", -1);  // -1 preserves trailing empty fields
        // ACW validation would be in Service/DAO layer
        return new Student(parts[0], parts[1], parts[2], LocalDate.parse(parts[3]), parts[4],
                Integer.parseInt(parts[5]), Integer.parseInt(parts[6]), parts[7]);
    }

    /**
     * Equals/hashCode based on primary key for Set/List uniqueness (OOP best practice)
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student student)) return false;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}
