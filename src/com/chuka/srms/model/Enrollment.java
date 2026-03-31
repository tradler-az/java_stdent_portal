package com.chuka.srms.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * ============================================================
 * LAYER: Model Layer (Entity/Domain Object)
 * FILE:  Enrollment.java
 * ============================================================
 *
 * Represents the ENROLLMENT entity — the link between a Student and a Course
 * for a specific semester and year (PDF Section 3.4).
 *
 * OOP Principles Applied:
 * - Encapsulation: all fields are private, accessed via getters/setters.
 * - Relational Modeling: studentId (FK → Student), courseId (FK → Course).
 *
 * Purpose in the System:
 * - One enrollment = one student registered for one course in one semester.
 * - The enrollment record is the "bridge" that ties together students,
 *   courses, and exam results throughout the system.
 * - AcademicProgressionService queries enrollments to count passed courses.
 * - EnrollmentService uses past enrollments to prevent re-registering for
 *   an already-passed course (PDF Section 7.1).
 *
 * File I/O: CSV format for data/enrollments.txt
 * CSV Format: enrollmentId,studentId,courseId,semester,year,enrollmentDate
 *
 * toString(): serializes to CSV for file-based storage.
 * fromString(): parses a CSV line back into an Enrollment object.
 */
public class Enrollment {
    private String enrollmentId;  // Unique PK e.g. "ENR2024S1C001"
    private String studentId;     // FK → students table / students.txt
    private String courseId;      // FK → courses table / courses.txt
    private int semester;         // 1 or 2
    private int year;             // 1 to 4 academic year
    private LocalDate enrollmentDate; // Date student registered for the course

    public Enrollment(String enrollmentId, String studentId, String courseId, int semester, int year,
                      LocalDate enrollmentDate) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.semester = semester;
        this.year = year;
        this.enrollmentDate = enrollmentDate;
    }

    // Getters/Setters
    public String getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(String enrollmentId) { this.enrollmentId = enrollmentId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(LocalDate enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    @Override
    public String toString() {
        return String.join(",", enrollmentId, studentId, courseId, String.valueOf(semester), String.valueOf(year),
                enrollmentDate.toString());
    }

    public static Enrollment fromString(String line) {
        String[] parts = line.split(",", -1);
        return new Enrollment(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]), Integer.parseInt(parts[4]),
                LocalDate.parse(parts[5]));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Enrollment that)) return false;
        return Objects.equals(enrollmentId, that.enrollmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enrollmentId);
    }
}
