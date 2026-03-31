package com.chuka.srms.model;

import java.util.Objects;

/**
 * ============================================================
 * LAYER: Model Layer (Entity/Domain Object)
 * FILE:  Tutor.java
 * ============================================================
 *
 * Represents the TUTOR entity — a university lecturer who is allocated
 * to teach courses each semester (PDF Section 3.3).
 *
 * OOP Principles:
 * - Encapsulation: private fields with public getters/setters.
 * - Real-world modeling: tutors are identified by their tutorId and
 *   associated with a department (e.g. "Computer Science").
 *
 * Relationships in the System:
 * - A Tutor can be allocated to multiple courses via CourseAllocation.
 * - CourseAllocationService cross-references tutorId from this entity.
 * - TutorPanel displays all tutors in a JTable.
 *
 * File I/O: CSV format for data/tutors.txt
 * CSV Format: tutorId,firstName,lastName,department
 *
 * getFullName(): convenience method returning "firstName lastName".
 * toString(): CSV serialization. fromString(): CSV parsing.
 */
public class Tutor {
    private String tutorId;      // Unique PK e.g. "TUT001"
    private String firstName;
    private String lastName;
    private String department;   // e.g. "Computer Science"

    public Tutor(String tutorId, String firstName, String lastName, String department) {
        this.tutorId = tutorId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.department = department;
    }

    public String getTutorId() { return tutorId; }
    public void setTutorId(String tutorId) { this.tutorId = tutorId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return String.join(",", tutorId, firstName, lastName, department);
    }

    public static Tutor fromString(String line) {
        String[] parts = line.split(",", -1);
        return new Tutor(parts[0], parts[1], parts[2], parts[3]);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Tutor tutor)) return false;
        return Objects.equals(tutorId, tutor.tutorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tutorId);
    }
}
