package com.chuka.srms.model;
import java.util.Objects;

/**
 * ============================================================
 * LAYER: Model Layer (Entity/Domain Object)
 * FILE:  CourseAllocation.java
 * ============================================================
 *
 * Represents the COURSE ALLOCATION entity — the administrative record
 * of which Tutor is assigned to teach which Course each semester
 * (PDF Section 3.6 / Admin Function).
 *
 * OOP Principles:
 * - Encapsulation: all fields private with getters/setters.
 * - Relational Modeling: courseId (FK → Course), tutorId (FK → Tutor).
 *
 * Purpose in the System:
 * - Admins (department heads) create allocations to pair tutors to courses.
 * - The Tutor Course Load Report (ReportService) reads all allocations for a
 *   tutor to show how many courses they are teaching and their credit load.
 * - One tutor can be allocated to multiple courses; one course per allocation.
 *
 * File I/O: CSV format for data/course_allocations.txt
 * CSV Format: allocationId,courseId,tutorId,semester,year
 *
 * The fromString() method validates that exactly 5 fields exist in the CSV line,
 * throwing IllegalArgumentException for malformed data (data integrity guard).
 */
public class CourseAllocation {
    private String allocationId;  // PK
    private String courseId;      // FK Course
    private String tutorId;       // FK Tutor
    private int semester;
    private int year;

    public CourseAllocation(String allocationId, String courseId, String tutorId, int semester, int year) {
        this.allocationId = allocationId;
        this.courseId = courseId;
        this.tutorId = tutorId;
        this.semester = semester;
        this.year = year;
    }

    public String getAllocationId() { return allocationId; }
    public void setAllocationId(String allocationId) { this.allocationId = allocationId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    @Override
    public String toString() {
        return String.join(",", allocationId, courseId, tutorId, String.valueOf(semester), String.valueOf(year));
    }

    public static CourseAllocation fromString(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length == 5) {
            return new CourseAllocation(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]), Integer.parseInt(parts[4]));
        }
        throw new IllegalArgumentException("Invalid CourseAllocation data format: " + line);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CourseAllocation that = (CourseAllocation) o;
        return Objects.equals(allocationId, that.allocationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(allocationId);
    }
}
