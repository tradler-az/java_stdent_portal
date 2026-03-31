package com.chuka.srms.dao.db;

import com.chuka.srms.dao.StudentDao;
import com.chuka.srms.model.Student;
import com.chuka.srms.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Data Access Layer (DAO) — Database Persistence (MariaDB/MySQL)
 * FILE:  StudentDAOImpl.java
 * ============================================================
 *
 * This class handles ALL database operations for the STUDENTS table.
 * It implements the StudentDao interface, using JDBC with PreparedStatements
 * to safely read/write student records in MariaDB or MySQL.
 *
 * How it works:
 * - Every method gets a fresh connection from DatabaseConnection.getConnection(),
 *   uses try-with-resources to auto-close connections (no memory leaks), and
 *   uses PreparedStatements for SQL injection safety.
 * - mapRowToStudent(): converts a ResultSet row into a Java Student object.
 *   This is called inside every SELECT query.
 *
 * Key SQL Queries for Business Logic (PDF Sections 7.2 & 7.3):
 *
 * countPassedCourses(studentId, semester, year):
 *   → Joins enrollments + examination_results tables
 *   → Counts rows where score >= 40 (passing threshold)
 *   → Used by AcademicProgressionService to decide if student can be promoted
 *   SQL: SELECT COUNT(*) FROM examination_results er
 *        JOIN enrollments e ON ... WHERE student_id=? AND semester=? AND year=? AND score>=40
 *
 * hasMetGraduationRequirements(studentId):
 *   → Joins students + enrollments + courses + examination_results
 *   → Sums credits of all passed courses (score >= 40)
 *   → Returns true only if total >= 120 credits
 *   SQL: SELECT SUM(c.credits) ... HAVING SUM(c.credits) >= 120
 *
 * Architecture:
 *   AcademicProgressionService → StudentDAOImpl → MariaDB (students table)
 */
public class StudentDAOImpl implements StudentDao {

    @Override
    public void addStudent(Student student) throws Exception {
        String query = "INSERT INTO students (student_id, first_name, last_name, date_of_birth, major, current_semester, current_year, academic_status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getFirstName());
            pstmt.setString(3, student.getLastName());
            pstmt.setDate(4, Date.valueOf(student.getDateOfBirth()));
            pstmt.setString(5, student.getMajor());
            pstmt.setInt(6, student.getCurrentSemester());
            pstmt.setInt(7, student.getCurrentYear());
            pstmt.setString(8, student.getAcademicStatus());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void updateStudent(Student student) throws Exception {
        String query = "UPDATE students SET first_name = ?, last_name = ?, date_of_birth = ?, major = ?, current_semester = ?, current_year = ?, academic_status = ? WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, student.getFirstName());
            pstmt.setString(2, student.getLastName());
            pstmt.setDate(3, Date.valueOf(student.getDateOfBirth()));
            pstmt.setString(4, student.getMajor());
            pstmt.setInt(5, student.getCurrentSemester());
            pstmt.setInt(6, student.getCurrentYear());
            pstmt.setString(7, student.getAcademicStatus());
            pstmt.setString(8, student.getStudentId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteStudent(String studentId) throws Exception {
        String query = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public Optional<Student> getStudentById(String studentId) throws Exception {
        String query = "SELECT * FROM students WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToStudent(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Student> getAllStudents() throws Exception {
        List<Student> students = new ArrayList<>();
        String query = "SELECT * FROM students";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                students.add(mapRowToStudent(rs));
            }
        }
        return students;
    }

    @Override
    public int countPassedCourses(String studentId, int semester, int year) throws Exception {
        String query = "SELECT COUNT(*) FROM examination_results er " +
                "JOIN enrollments e ON er.enrollment_id = e.enrollment_id " +
                "WHERE e.student_id = ? AND e.semester = ? AND e.year = ? AND er.score >= 40";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            pstmt.setInt(2, semester);
            pstmt.setInt(3, year);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    @Override
    public boolean hasMetGraduationRequirements(String studentId) throws Exception {
        String query = "SELECT SUM(c.credits) FROM students s " +
                "JOIN enrollments e ON s.student_id = e.student_id " +
                "JOIN courses c ON e.course_id = c.course_id " +
                "JOIN examination_results er ON e.enrollment_id = er.enrollment_id " +
                "WHERE s.student_id = ? AND er.score >= 40 GROUP BY s.student_id HAVING SUM(c.credits) >= 120";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getString("student_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getDate("date_of_birth").toLocalDate(),
                rs.getString("major"),
                rs.getInt("current_semester"),
                rs.getInt("current_year"),
                rs.getString("academic_status")
        );
    }
}

