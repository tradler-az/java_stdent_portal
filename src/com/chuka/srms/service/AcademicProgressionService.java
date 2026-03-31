package com.chuka.srms.service;

import com.chuka.srms.dao.DAOFactory;
import com.chuka.srms.dao.StudentDao;
import com.chuka.srms.model.Student;
import com.chuka.srms.util.ValidationUtils;
import java.util.Optional;

public class AcademicProgressionService {
    private final StudentDao studentDao = DAOFactory.getStudentDAO();

    public void promoteStudent(String studentId) {
        ValidationUtils.requireNotBlank(studentId, "Student ID cannot be blank");

        try {
            Optional<Student> studentOpt = studentDao.getStudentById(studentId);
            if (studentOpt.isEmpty()) {
                throw new IllegalArgumentException("Student not found: " + studentId);
            }

            Student student = studentOpt.get();
            int currentSemester = student.getCurrentSemester();
            int currentYear = student.getCurrentYear();

            // PDF Section 7.2: Students must pass at least 3 courses to move to the next class
            int passedCourses = studentDao.countPassedCourses(studentId, currentSemester, currentYear);
            if (passedCourses < 3) {
                throw new IllegalStateException("Student must pass at least 3 courses to progress. Currently passed: " + passedCourses);
            }

            // Promote to next semester/year
            if (currentSemester == 2) {
                student.setCurrentSemester(1);
                student.setCurrentYear(currentYear + 1);
            } else {
                student.setCurrentSemester(currentSemester + 1);
            }

            studentDao.updateStudent(student);
        } catch (Exception e) {
            throw new RuntimeException("Failed to promote student", e);
        }
    }

    public void clearForGraduation(String studentId) {
        ValidationUtils.requireNotBlank(studentId, "Student ID cannot be blank");

        try {
            Optional<Student> studentOpt = studentDao.getStudentById(studentId);
            if (studentOpt.isEmpty()) {
                throw new IllegalArgumentException("Student not found: " + studentId);
            }

            Student student = studentOpt.get();

            // PDF Section 7.3: Graduation clearance via DAO (120 credits check)
            if (!studentDao.hasMetGraduationRequirements(studentId)) {
                throw new IllegalStateException("Student has not met graduation requirements (120 credits passed)");
            }

            student.setAcademicStatus("Cleared for Graduation");
            studentDao.updateStudent(student);
        } catch (Exception e) {
            throw new RuntimeException("Failed to clear student for graduation", e);
        }
    }
}