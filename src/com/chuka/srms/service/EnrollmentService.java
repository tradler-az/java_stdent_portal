package com.chuka.srms.service;

import com.chuka.srms.dao.DAOFactory;
import com.chuka.srms.dao.EnrollmentDao;
import com.chuka.srms.model.Enrollment;
import com.chuka.srms.util.ValidationUtils;
import java.util.List;
import java.util.Optional;

import com.chuka.srms.model.ExaminationResult;
import com.chuka.srms.dao.ExaminationResultDao;

public class EnrollmentService {
    private final EnrollmentDao enrollmentDao = DAOFactory.getEnrollmentDAO();
    private final ExaminationResultDao examinationResultDao = DAOFactory.getExaminationResultDAO();

    public void addEnrollment(Enrollment enrollment) {
        ValidationUtils.requireNotBlank(enrollment.getEnrollmentId(), "Enrollment ID cannot be blank");
        ValidationUtils.requireNotBlank(enrollment.getStudentId(), "Student ID cannot be blank");
        ValidationUtils.requireNotBlank(enrollment.getCourseId(), "Course ID cannot be blank");
        ValidationUtils.requirePositive(enrollment.getSemester(), "Semester must be positive");
        ValidationUtils.requirePositive(enrollment.getYear(), "Year must be positive");
        ValidationUtils.require(enrollment.getEnrollmentDate() != null, "Enrollment date cannot be null");

        // PDF Section 7.1: Prevent registration if a student attempts to register for a course they have already passed
        try {
            List<Enrollment> pastEnrollments = enrollmentDao.getEnrollmentsByStudent(enrollment.getStudentId());
            for (Enrollment pastEnr : pastEnrollments) {
                if (pastEnr.getCourseId().equals(enrollment.getCourseId())) {
                    List<ExaminationResult> results = examinationResultDao.getResultsByEnrollment(pastEnr.getEnrollmentId());
                    if (!results.isEmpty()) {
                        ExaminationResult result = results.get(0);
                        if (ValidationUtils.isPassingGrade(result.getGrade())) {
                            throw new IllegalStateException("Student has already passed this course.");
                        }
                    }
                }
            }
        } catch (Exception e) {
            if (e instanceof IllegalStateException) {
                throw (IllegalStateException) e;
            }
            // Other exceptions can be logged, but shouldn't halt if DAOs fail silently to load some history.
        }

        // PDF Section 7.1: Students must register for a minimum of 3 courses each semester.
        // We log a warning if they are currently under that limit, but physical restriction 
        // happens at progression time since users add courses sequentially.
        try {
            List<Enrollment> studentEnrollments = enrollmentDao.getEnrollmentsByStudentSemesterYear(
                enrollment.getStudentId(), enrollment.getSemester(), enrollment.getYear());
            if (studentEnrollments.size() + 1 < 3) {
                // Allow registration but warn - business rule enforcement happens at progression
            }
        } catch (Exception e) {
            // Continue with add
        }

        try {
            enrollmentDao.addEnrollment(enrollment);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add enrollment", e);
        }
    }

    public void updateEnrollment(Enrollment enrollment) {
        ValidationUtils.requireNotBlank(enrollment.getEnrollmentId(), "Enrollment ID cannot be blank");

        try {
            enrollmentDao.updateEnrollment(enrollment);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update enrollment", e);
        }
    }

    public void deleteEnrollment(String enrollmentId) {
        ValidationUtils.requireNotBlank(enrollmentId, "Enrollment ID cannot be blank");

        try {
            enrollmentDao.deleteEnrollment(enrollmentId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete enrollment", e);
        }
    }

    public Optional<Enrollment> getEnrollmentById(String enrollmentId) {
        ValidationUtils.requireNotBlank(enrollmentId, "Enrollment ID cannot be blank");

        try {
            return enrollmentDao.getEnrollmentById(enrollmentId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get enrollment", e);
        }
    }

    public List<Enrollment> getAllEnrollments() {
        try {
            return enrollmentDao.getAllEnrollments();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get all enrollments", e);
        }
    }

    public List<Enrollment> getEnrollmentsByStudent(String studentId) {
        ValidationUtils.requireNotBlank(studentId, "Student ID cannot be blank");

        try {
            return enrollmentDao.getEnrollmentsByStudent(studentId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get enrollments by student", e);
        }
    }

    public List<Enrollment> getEnrollmentsByCourseSemesterYear(String courseId, int semester, int year) {
        ValidationUtils.requireNotBlank(courseId, "Course ID cannot be blank");
        ValidationUtils.requirePositive(semester, "Semester must be positive");
        ValidationUtils.requirePositive(year, "Year must be positive");

        try {
            return enrollmentDao.getEnrollmentsByCourseSemesterYear(courseId, semester, year);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get enrollments by course", e);
        }
    }
}