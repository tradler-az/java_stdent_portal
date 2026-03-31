package com.chuka.srms.dao.db;

import com.chuka.srms.dao.ExaminationResultDao;
import com.chuka.srms.model.ExaminationResult;
import com.chuka.srms.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Data Access Layer (DAO) — Database Persistence (MariaDB/MySQL)
 * FILE:  ExaminationResultDAOImpl.java
 * ============================================================
 *
 * This class handles ALL database operations for the EXAMINATION_RESULTS table.
 * Each result links to an Enrollment (via enrollment_id) and stores the raw
 * score and the calculated letter grade.
 *
 * How it works:
 * - addResult:    INSERT — admin records a student's exam score and grade.
 * - updateResult: UPDATE — correct a previously entered score/grade.
 * - deleteResult: DELETE — remove a result by result_id.
 * - getResultById:           SELECT by result_id.
 * - getAllResults:            SELECT all results in the system.
 * - getResultsByStudent(id): Uses a JOIN:
 *     SELECT er.* FROM examination_results er
 *     JOIN enrollments e ON er.enrollment_id = e.enrollment_id
 *     WHERE e.student_id = ?
 *   — This gets all exam results for a student across all their enrollments.
 *   — Used by ReportService for transcript generation.
 * - getResultsByEnrollment(id): Gets a result for one specific enrollment.
 *   — Used by AcademicProgressionService/EnrollmentService to check
 *     if a student passed a course before allowing re-enrollment.
 * - mapRowToExaminationResult(): converts a ResultSet row into a Java object.
 *
 * Architecture:
 *   ExaminationResultService  → ExaminationResultDAOImpl → MariaDB
 *   AcademicProgressionService (via SQL) → same table for credit counting
 */
public class ExaminationResultDAOImpl implements ExaminationResultDao {

    @Override
    public void addResult(ExaminationResult result) throws Exception {
        String query = "INSERT INTO examination_results (result_id, enrollment_id, score, grade, semester, year) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, result.getResultId());
            pstmt.setString(2, result.getEnrollmentId());
            pstmt.setInt(3, result.getScore());
            pstmt.setString(4, result.getGrade());
            pstmt.setInt(5, result.getSemester());
            pstmt.setInt(6, result.getYear());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void updateResult(ExaminationResult result) throws Exception {
        String query = "UPDATE examination_results SET enrollment_id = ?, score = ?, grade = ?, semester = ?, year = ? WHERE result_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, result.getEnrollmentId());
            pstmt.setInt(2, result.getScore());
            pstmt.setString(3, result.getGrade());
            pstmt.setInt(4, result.getSemester());
            pstmt.setInt(5, result.getYear());
            pstmt.setString(6, result.getResultId());
            pstmt.executeUpdate();
        }
    }

    @Override
    public void deleteResult(String resultId) throws Exception {
        String query = "DELETE FROM examination_results WHERE result_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, resultId);
            pstmt.executeUpdate();
        }
    }

    @Override
    public Optional<ExaminationResult> getResultById(String resultId) throws Exception {
        String query = "SELECT * FROM examination_results WHERE result_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, resultId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToExaminationResult(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<ExaminationResult> getAllResults() throws Exception {
        List<ExaminationResult> results = new ArrayList<>();
        String query = "SELECT * FROM examination_results";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                results.add(mapRowToExaminationResult(rs));
            }
        }
        return results;
    }

    @Override
    public List<ExaminationResult> getResultsByStudent(String studentId) throws Exception {
        List<ExaminationResult> results = new ArrayList<>();
        String query = "SELECT er.* FROM examination_results er " +
                      "JOIN enrollments e ON er.enrollment_id = e.enrollment_id " +
                      "WHERE e.student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRowToExaminationResult(rs));
                }
            }
        }
        return results;
    }

    @Override
    public List<ExaminationResult> getResultsByEnrollment(String enrollmentId) throws Exception {
        List<ExaminationResult> results = new ArrayList<>();
        String query = "SELECT * FROM examination_results WHERE enrollment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, enrollmentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRowToExaminationResult(rs));
                }
            }
        }
        return results;
    }

    private ExaminationResult mapRowToExaminationResult(ResultSet rs) throws SQLException {
        return new ExaminationResult(
                rs.getString("result_id"),
                rs.getString("enrollment_id"),
                rs.getInt("score"),
                rs.getString("grade"),
                rs.getInt("semester"),
                rs.getInt("year")
        );
    }
}