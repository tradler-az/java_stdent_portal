package com.chuka.srms.service;

import com.chuka.srms.dao.DAOFactory;
import com.chuka.srms.dao.ExaminationResultDao;
import com.chuka.srms.model.ExaminationResult;
import com.chuka.srms.util.ValidationUtils;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Application Logic Layer (Service Layer)
 * FILE:  ExaminationResultService.java
 * ============================================================
 *
 * This class is the BUSINESS LOGIC GATEWAY for examination results.
 *
 * How it works:
 * - Called by ExaminationResultPanel (GUI) when an admin enters exam scores.
 * - Validates that the score is between 0 and 100.
 * - AUTO-GRADE FEATURE: If a grade is not provided, it calculates the letter
 *   grade automatically from the score using calculateGrade().
 * - Delegates persistence to ExaminationResultDAO.
 *
 * Architecture Flow:
 *   ExaminationResultPanel (GUI)  →  ExaminationResultService (here)  →  ExaminationResultDAO
 *
 * Grade Scale (PDF Section 7.2):
 *   90-100 → A  |  80-89 → B+  |  70-79 → B
 *   60-69  → C+ |  50-59 → C   |  40-49 → D  |  0-39 → F (Fail)
 *
 * Passing threshold: Score >= 40 (used by AcademicProgressionService)
 */
public class ExaminationResultService {
    // DAOFactory auto-selects the correct DAO based on persistence mode
    private final ExaminationResultDao examinationResultDao = DAOFactory.getExaminationResultDAO();

    public void addExaminationResult(ExaminationResult result) {
        ValidationUtils.requireNotBlank(result.getResultId(), "Result ID cannot be blank");
        ValidationUtils.requireNotBlank(result.getEnrollmentId(), "Enrollment ID cannot be blank");
        ValidationUtils.requireRange(result.getScore(), 0, 100, "Score must be between 0 and 100");
        ValidationUtils.requireNotBlank(result.getGrade(), "Grade cannot be blank");
        ValidationUtils.requirePositive(result.getSemester(), "Semester must be positive");
        ValidationUtils.requirePositive(result.getYear(), "Year must be positive");

        // Calculate grade based on score if not provided
        if (result.getGrade().isEmpty()) {
            result = new ExaminationResult(result.getResultId(), result.getEnrollmentId(),
                result.getScore(), calculateGrade(result.getScore()), result.getSemester(), result.getYear());
        }

        try {
            examinationResultDao.addResult(result);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add examination result", e);
        }
    }

    public void updateExaminationResult(ExaminationResult result) {
        ValidationUtils.requireNotBlank(result.getResultId(), "Result ID cannot be blank");

        try {
            examinationResultDao.updateResult(result);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update examination result", e);
        }
    }

    public void deleteExaminationResult(String resultId) {
        ValidationUtils.requireNotBlank(resultId, "Result ID cannot be blank");

        try {
            examinationResultDao.deleteResult(resultId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete examination result", e);
        }
    }

    public Optional<ExaminationResult> getExaminationResultById(String resultId) {
        ValidationUtils.requireNotBlank(resultId, "Result ID cannot be blank");

        try {
            return examinationResultDao.getResultById(resultId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get examination result", e);
        }
    }

    public List<ExaminationResult> getAllExaminationResults() {
        try {
            return examinationResultDao.getAllResults();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get all examination results", e);
        }
    }

    public List<ExaminationResult> getResultsByStudent(String studentId) {
        ValidationUtils.requireNotBlank(studentId, "Student ID cannot be blank");

        try {
            return examinationResultDao.getResultsByStudent(studentId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get results by student", e);
        }
    }

    public List<ExaminationResult> getResultsByEnrollment(String enrollmentId) {
        ValidationUtils.requireNotBlank(enrollmentId, "Enrollment ID cannot be blank");

        try {
            return examinationResultDao.getResultsByEnrollment(enrollmentId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get results by enrollment", e);
        }
    }

    private String calculateGrade(int score) {
        if (score >= 90) return "A";
        else if (score >= 80) return "B+";
        else if (score >= 70) return "B";
        else if (score >= 60) return "C+";
        else if (score >= 50) return "C";
        else if (score >= 40) return "D";
        else return "F";
    }
}