package com.chuka.srms.model;

import java.util.Objects;

/**
 * ============================================================
 * LAYER: Model Layer (Entity/Domain Object)
 * FILE:  ExaminationResult.java
 * ============================================================
 *
 * Represents the EXAMINATION RESULT entity — the recorded outcome of a
 * student's examination for a specific enrollment (PDF Section 3.5).
 *
 * OOP Principles:
 * - Encapsulation: private fields with public getters/setters.
 * - Relational Modeling: links to an Enrollment (the student + course pair)
 *   via enrollmentId (FK → enrollments table).
 *
 * Key Fields Explained:
 * - score:  raw numeric mark (0–100).
 * - grade:  letter grade derived from score (e.g. "A", "B+", "C", "F").
 *   If not provided, ExaminationResultService.calculateGrade() auto-fills it.
 * - Passing threshold: score >= 40 (grade "D" or better) is a pass.
 *   This is checked by ValidationUtils.isPassingGrade() across the system.
 *
 * Role in Business Logic:
 * - AcademicProgressionService reads results to count passed courses (PDF 7.2).
 * - EnrollmentService checks results to prevent re-enrollment in passed courses.
 * - ReportService reads results to build student transcripts.
 *
 * File I/O: CSV format for data/examination_results.txt
 * CSV Format: resultId,enrollmentId,score,grade,semester,year
 */
public class ExaminationResult {
    private String resultId;      // Unique PK e.g. "RES2024S1E001"
    private String enrollmentId;  // FK → enrollments table / enrollments.txt
    private int score;            // Raw numeric score 0–100
    private String grade;         // e.g. "A", "B+", "C", "D", "F"
    private int semester;         // Semester this result belongs to (1 or 2)
    private int year;             // Academic year (1–4)

    public ExaminationResult(String resultId, String enrollmentId, int score, String grade, int semester, int year) {
        this.resultId = resultId;
        this.enrollmentId = enrollmentId;
        this.score = score;
        this.grade = grade;
        this.semester = semester;
        this.year = year;
    }

    public String getResultId() { return resultId; }
    public void setResultId(String resultId) { this.resultId = resultId; }

    public String getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(String enrollmentId) { this.enrollmentId = enrollmentId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getGrade() { return grade; }
    public void setGrade(String grade) { this.grade = grade; }

    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    @Override
    public String toString() {
        return String.join(",", resultId, enrollmentId, String.valueOf(score), grade, String.valueOf(semester),
                String.valueOf(year));
    }

    public static ExaminationResult fromString(String line) {
        String[] parts = line.split(",", -1);
        return new ExaminationResult(parts[0], parts[1], Integer.parseInt(parts[2]), parts[3],
                Integer.parseInt(parts[4]), Integer.parseInt(parts[5]));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExaminationResult that)) return false;
        return Objects.equals(resultId, that.resultId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(resultId);
    }
}
