package com.chuka.srms.dao.db;

import com.chuka.srms.dao.CourseDao;
import com.chuka.srms.model.Course;
import com.chuka.srms.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Data Access Layer (DAO) — Database Persistence (MariaDB/MySQL)
 * FILE:  CourseDAOImpl.java
 * ============================================================
 *
 * This class handles ALL database operations for the COURSES table.
 *
 * How it works:
 * - addCourse:    INSERT INTO courses — admin creates a new course record.
 * - updateCourse: UPDATE courses — admin edits course name, credits, etc.
 * - deleteCourse: DELETE from courses — removes a course by course_id.
 * - getCourseById:      SELECT by course_id — used e.g. when generating transcripts.
 * - getAllCourses:      SELECT all — populates the CoursePanel JTable.
 * - getCoursesByDept:  SELECT WHERE department = ? — filters by department.
 * - mapRowToCourse(): converts a ResultSet row into a Java Course object.
 *
 * Architecture:
 *   CourseService  → CourseDAOImpl → MariaDB (courses table)
 *   ReportService  → CourseDAOImpl → fetches course credits for transcripts
 *   FileStudentDao → (via credits) → graduation credit totals
 */
public class CourseDAOImpl implements CourseDao {

    @Override
    public void addCourse(Course course) throws Exception {
        String query = "INSERT INTO courses (course_id, course_name, credits, department) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, course.getCourseId());
            pstmt.setString(2, course.getCourseName());
            pstmt.setInt(3, course.getCredits());
            pstmt.setString(4, course.getDepartment());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void updateCourse(Course course) throws Exception {
        String query = "UPDATE courses SET course_name = ?, credits = ?, department = ? WHERE course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, course.getCourseName());
            pstmt.setInt(2, course.getCredits());
            pstmt.setString(3, course.getDepartment());
            pstmt.setString(4, course.getCourseId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteCourse(String courseId) throws Exception {
        String query = "DELETE FROM courses WHERE course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, courseId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public Optional<Course> getCourseById(String courseId) throws Exception {
        String query = "SELECT * FROM courses WHERE course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, courseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToCourse(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Course> getAllCourses() throws Exception {
        List<Course> courses = new ArrayList<>();
        String query = "SELECT * FROM courses";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                courses.add(mapRowToCourse(rs));
            }
        }
        return courses;
    }

    @Override
    public List<Course> getCoursesByDepartment(String department) throws Exception {
        List<Course> courses = new ArrayList<>();
        String query = "SELECT * FROM courses WHERE department = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, department);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(mapRowToCourse(rs));
                }
            }
        }
        return courses;
    }

    private Course mapRowToCourse(ResultSet rs) throws SQLException {
        return new Course(
                rs.getString("course_id"),
                rs.getString("course_name"),
                rs.getInt("credits"),
                rs.getString("department")
        );
    }
}
