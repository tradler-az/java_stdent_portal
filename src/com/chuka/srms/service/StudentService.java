package com.chuka.srms.service;

import com.chuka.srms.dao.DAOFactory;
import com.chuka.srms.dao.StudentDao;
import com.chuka.srms.model.Student;
import com.chuka.srms.util.ValidationUtils;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Application Logic Layer (Service Layer)
 * FILE:  StudentService.java
 * ============================================================
 *
 * This class is the BUSINESS LOGIC GATEWAY for all Student operations.
 *
 * How it works:
 * - Sits between the GUI (StudentPanel) and the database/file (StudentDAO).
 * - Every button click in the GUI (Add, Update, Delete, View) calls a
 *   method in this service.
 * - This service VALIDATES input using ValidationUtils before passing
 *   data down to the DAO layer.
 * - All checked exceptions from the DAO are wrapped in RuntimeException
 *   so the GUI can show them in a JOptionPane dialog.
 *
 * Architecture Flow:
 *   StudentPanel (GUI)  →  StudentService (here)  →  StudentDAO (DB or File)
 *
 * Key Responsibilities (PDF Section 4.2):
 * - addStudent: validates all fields then persists via DAO
 * - updateStudent: updates an existing student record
 * - deleteStudent: removes student by ID
 * - getAllStudents: fetches all records for displaying in the JTable
 * - countPassedCourses / hasMetGraduationRequirements: delegate to DAO
 *   for progression and graduation checks
 */
public class StudentService {
    // DAOFactory automatically picks the right DAO (File or Database)
    // based on the -Dsrms.persistence system property
    private final StudentDao studentDao = DAOFactory.getStudentDAO();

    public void addStudent(Student student) {
        ValidationUtils.requireNotBlank(student.getStudentId(), "Student ID cannot be blank");
        ValidationUtils.requireNotBlank(student.getFirstName(), "First name cannot be blank");
        ValidationUtils.requireNotBlank(student.getLastName(), "Last name cannot be blank");
        ValidationUtils.require(student.getDateOfBirth() != null, "Date of birth cannot be null");
        ValidationUtils.requireNotBlank(student.getMajor(), "Major cannot be blank");
        ValidationUtils.requirePositive(student.getCurrentSemester(), "Current semester must be positive");
        ValidationUtils.requirePositive(student.getCurrentYear(), "Current year must be positive");
        ValidationUtils.requireNotBlank(student.getAcademicStatus(), "Academic status cannot be blank");

        try {
            studentDao.addStudent(student);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add student", e);
        }
    }

    public void updateStudent(Student student) {
        try {
            studentDao.updateStudent(student);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update student", e);
        }
    }

    public void deleteStudent(String studentId) {
        try {
            studentDao.deleteStudent(studentId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete student", e);
        }
    }

    public Optional<Student> getStudentById(String studentId) {
        try {
            return studentDao.getStudentById(studentId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get student", e);
        }
    }

    public List<Student> getAllStudents() {
        try {
            return studentDao.getAllStudents();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get all students", e);
        }
    }

    public int countPassedCourses(String studentId, int semester, int year) {
        try {
            return studentDao.countPassedCourses(studentId, semester, year);
        } catch (Exception e) {
            throw new RuntimeException("Failed to count passed courses", e);
        }
    }

    public boolean hasMetGraduationRequirements(String studentId) {
        try {
            return studentDao.hasMetGraduationRequirements(studentId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to check graduation", e);
        }
    }
}

