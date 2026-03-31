package com.chuka.srms.dao.db;

import com.chuka.srms.dao.TutorDao;
import com.chuka.srms.model.Tutor;
import com.chuka.srms.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Data Access Layer (DAO) — Database Persistence (MariaDB/MySQL)
 * FILE:  TutorDAOImpl.java
 * ============================================================
 *
 * This class handles ALL database operations for the TUTORS table.
 * Tutors are the university lecturers who are assigned (allocated)
 * to teach specific courses each semester.
 *
 * How it works:
 * - addTutor:    INSERT INTO tutors — admin registers a new tutor.
 * - updateTutor: UPDATE tutors — edit name or department.
 * - deleteTutor: DELETE from tutors by tutor_id.
 * - getTutorById:       SELECT by tutor_id — for looking up one tutor.
 * - getAllTutors:       SELECT all — populates the TutorPanel JTable.
 * - getTutorsByDept:   SELECT WHERE department = ? — filter by dept.
 * - mapRowToTutor(): converts a ResultSet row into a Java Tutor object.
 *
 * Architecture:
 *   TutorService           → TutorDAOImpl → MariaDB (tutors table)
 *   CourseAllocationService → uses tutorId from here to create allocations
 */
public class TutorDAOImpl implements TutorDao {

    @Override
    public void addTutor(Tutor tutor) throws Exception {
        String query = "INSERT INTO tutors (tutor_id, first_name, last_name, department) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, tutor.getTutorId());
            pstmt.setString(2, tutor.getFirstName());
            pstmt.setString(3, tutor.getLastName());
            pstmt.setString(4, tutor.getDepartment());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void updateTutor(Tutor tutor) throws Exception {
        String query = "UPDATE tutors SET first_name = ?, last_name = ?, department = ? WHERE tutor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, tutor.getFirstName());
            pstmt.setString(2, tutor.getLastName());
            pstmt.setString(3, tutor.getDepartment());
            pstmt.setString(4, tutor.getTutorId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteTutor(String tutorId) throws Exception {
        String query = "DELETE FROM tutors WHERE tutor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, tutorId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public Optional<Tutor> getTutorById(String tutorId) throws Exception {
        String query = "SELECT * FROM tutors WHERE tutor_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, tutorId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToTutor(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Tutor> getAllTutors() throws Exception {
        List<Tutor> tutors = new ArrayList<>();
        String query = "SELECT * FROM tutors";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                tutors.add(mapRowToTutor(rs));
            }
        }
        return tutors;
    }

    @Override
    public List<Tutor> getTutorsByDepartment(String department) throws Exception {
        List<Tutor> tutors = new ArrayList<>();
        String query = "SELECT * FROM tutors WHERE department = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, department);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    tutors.add(mapRowToTutor(rs));
                }
            }
        }
        return tutors;
    }

    private Tutor mapRowToTutor(ResultSet rs) throws SQLException {
        return new Tutor(
                rs.getString("tutor_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("department")
        );
    }
}
