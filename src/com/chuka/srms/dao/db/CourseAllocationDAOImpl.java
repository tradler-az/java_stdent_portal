package com.chuka.srms.dao.db;

import com.chuka.srms.dao.CourseAllocationDao;
import com.chuka.srms.model.CourseAllocation;
import com.chuka.srms.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Data Access Layer (DAO) — Database Persistence (MariaDB/MySQL)
 * FILE:  CourseAllocationDAOImpl.java
 * ============================================================
 *
 * This class handles ALL database operations for the COURSE_ALLOCATIONS table.
 * A course allocation is the admin record of which Tutor teaches which
 * Course in a specific semester and year.
 *
 * How it works:
 * - addAllocation:    INSERT — admin assigns a tutor to a course.
 * - updateAllocation: UPDATE — reassign or correct an allocation.
 * - deleteAllocation: DELETE — remove an allocation.
 * - getAllocationById:      SELECT by allocation_id.
 * - getAllAllocations:      SELECT all — populates CourseAllocationPanel JTable.
 * - getAllocationsByTutor:  SELECT WHERE tutor_id = ? — used in the Tutor
 *   Course Load report (ReportService.generateTutorCourseLoadReport).
 * - getAllocationsByCourse: SELECT WHERE course_id = ? — shows who teaches course.
 * - mapRowToCourseAllocation(): converts a ResultSet into a CourseAllocation object.
 *
 * Architecture:
 *   CourseAllocationService → CourseAllocationDAOImpl → MariaDB (course_allocations table)
 *   ReportService           → uses getAllocationsByTutor() for load reports
 */
public class CourseAllocationDAOImpl implements CourseAllocationDao {

    @Override
    public void addAllocation(CourseAllocation allocation) throws Exception {
        String query = "INSERT INTO course_allocations (allocation_id, tutor_id, course_id, semester, year) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, allocation.getAllocationId());
            pstmt.setString(2, allocation.getTutorId());
            pstmt.setString(3, allocation.getCourseId());
            pstmt.setInt(4, allocation.getSemester());
            pstmt.setInt(5, allocation.getYear());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void updateAllocation(CourseAllocation allocation) throws Exception {
        String query = "UPDATE course_allocations SET tutor_id = ?, course_id = ?, semester = ?, year = ? WHERE allocation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, allocation.getTutorId());
            pstmt.setString(2, allocation.getCourseId());
            pstmt.setInt(3, allocation.getSemester());
            pstmt.setInt(4, allocation.getYear());
            pstmt.setString(5, allocation.getAllocationId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteAllocation(String allocationId) throws Exception {
        String query = "DELETE FROM course_allocations WHERE allocation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, allocationId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public Optional<CourseAllocation> getAllocationById(String allocationId) throws Exception {
        String query = "SELECT * FROM course_allocations WHERE allocation_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, allocationId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToCourseAllocation(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<CourseAllocation> getAllAllocations() throws Exception {
        List<CourseAllocation> allocations = new ArrayList<>();
        String query = "SELECT * FROM course_allocations";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                allocations.add(mapRowToCourseAllocation(rs));
            }
        }
        return allocations;
    }

    @Override
    public List<CourseAllocation> getAllocationsByTutor(String tutorId) throws Exception {
        List<CourseAllocation> allocations = new ArrayList<>();
        String query = "SELECT * FROM course_allocations WHERE tutor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, tutorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    allocations.add(mapRowToCourseAllocation(rs));
                }
            }
        }
        return allocations;
    }

    @Override
    public List<CourseAllocation> getAllocationsByCourse(String courseId) throws Exception {
        List<CourseAllocation> allocations = new ArrayList<>();
        String query = "SELECT * FROM course_allocations WHERE course_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, courseId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    allocations.add(mapRowToCourseAllocation(rs));
                }
            }
        }
        return allocations;
    }

    private CourseAllocation mapRowToCourseAllocation(ResultSet rs) throws SQLException {
        return new CourseAllocation(
                rs.getString("allocation_id"),
                rs.getString("course_id"),
                rs.getString("tutor_id"),
                rs.getInt("semester"),
                rs.getInt("year")
        );
    }
}