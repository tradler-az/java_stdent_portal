package com.chuka.srms.dao.db;

import com.chuka.srms.dao.EnrollmentDao;
import com.chuka.srms.model.Enrollment;
import com.chuka.srms.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Data Access Layer (DAO) — Database Persistence (MariaDB/MySQL)
 * FILE:  EnrollmentDAOImpl.java
 * ============================================================
 *
 * This class handles ALL database operations for the ENROLLMENTS table.
 * An enrollment represents a student being registered for a specific
 * course in a specific semester and year.
 *
 * How it works:
 * - addEnrollment:    INSERT INTO enrollments — registers a student for a course.
 * - updateEnrollment: UPDATE enrollments — e.g. if semester or year changes.
 * - deleteEnrollment: DELETE from enrollments by enrollment_id.
 * - getEnrollmentsByStudent:           all enrollments for a student (full history)
 * - getEnrollmentsByStudentSemesterYear: enrollments for a student in one semester
 *   → Used by AcademicProgressionService to count passed courses for promotion.
 * - getEnrollmentsByCourseSemesterYear: all students in a course for a semester
 *   → Used by ReportService to generate course enrollment reports.
 * - mapRowToEnrollment(): converts a ResultSet row into a Java Enrollment object.
 *
 * Architecture:
 *   EnrollmentService → EnrollmentDAOImpl → MariaDB (enrollments table)
 *   ReportService     → EnrollmentDAOImpl → MariaDB (cross-entity reports)
 */
public class EnrollmentDAOImpl implements EnrollmentDao {

    @Override
    public void addEnrollment(Enrollment enrollment) throws Exception {
        String query = "INSERT INTO enrollments (enrollment_id, student_id, course_id, semester, year, enrollment_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, enrollment.getEnrollmentId());
            pstmt.setString(2, enrollment.getStudentId());
            pstmt.setString(3, enrollment.getCourseId());
            pstmt.setInt(4, enrollment.getSemester());
            pstmt.setInt(5, enrollment.getYear());
            pstmt.setDate(6, Date.valueOf(enrollment.getEnrollmentDate()));
            pstmt.executeUpdate();
        }
    }

    @Override
    public void updateEnrollment(Enrollment enrollment) throws Exception {
        String query = "UPDATE enrollments SET student_id = ?, course_id = ?, semester = ?, year = ?, enrollment_date = ? WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, enrollment.getStudentId());
            pstmt.setString(2, enrollment.getCourseId());
            pstmt.setInt(3, enrollment.getSemester());
            pstmt.setInt(4, enrollment.getYear());
            pstmt.setDate(5, Date.valueOf(enrollment.getEnrollmentDate()));
            pstmt.setString(6, enrollment.getEnrollmentId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteEnrollment(String enrollmentId) throws Exception {
        String query = "DELETE FROM enrollments WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, enrollmentId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public Optional<Enrollment> getEnrollmentById(String enrollmentId) throws Exception {
        String query = "SELECT * FROM enrollments WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, enrollmentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToEnrollment(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Enrollment> getAllEnrollments() throws Exception {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT * FROM enrollments";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                enrollments.add(mapRowToEnrollment(rs));
            }
        }
        return enrollments;
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudent(String studentId) throws Exception {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT * FROM enrollments WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        }
        return enrollments;
    }

    @Override
    public List<Enrollment> getEnrollmentsByCourse(String courseId) throws Exception {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT * FROM enrollments WHERE course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, courseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        }
        return enrollments;
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudentSemesterYear(String studentId, int semester, int year) throws Exception {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT * FROM enrollments WHERE student_id = ? AND semester = ? AND year = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            pstmt.setInt(2, semester);
            pstmt.setInt(3, year);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        }
        return enrollments;
    }

    @Override
    public List<Enrollment> getEnrollmentsByCourseSemesterYear(String courseId, int semester, int year) throws Exception {
        List<Enrollment> enrollments = new ArrayList<>();
        String query = "SELECT * FROM enrollments WHERE course_id = ? AND semester = ? AND year = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, courseId);
            pstmt.setInt(2, semester);
            pstmt.setInt(3, year);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    enrollments.add(mapRowToEnrollment(rs));
                }
            }
        }
        return enrollments;
    }

    private Enrollment mapRowToEnrollment(ResultSet rs) throws SQLException {
        return new Enrollment(
                rs.getString("enrollment_id"),
                rs.getString("student_id"),
                rs.getString("course_id"),
                rs.getInt("semester"),
                rs.getInt("year"),
                rs.getDate("enrollment_date").toLocalDate()
        );
    }
}