package com.chuka.srms.service;

import com.chuka.srms.dao.DAOFactory;
import com.chuka.srms.dao.CourseDao;
import com.chuka.srms.model.Course;
import com.chuka.srms.util.ValidationUtils;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Application Logic Layer (Service Layer)
 * FILE:  CourseService.java
 * ============================================================
 *
 * This class is the BUSINESS LOGIC GATEWAY for all Course operations.
 *
 * How it works:
 * - Called by CoursePanel (GUI) to add, update, delete, and retrieve courses.
 * - Validates all required course fields before delegating to CourseDAO.
 * - Validates that credits are positive (a course cannot have 0 or negative
 *   credit hours).
 *
 * Architecture Flow:
 *   CoursePanel (GUI)  →  CourseService (here)  →  CourseDAO (DB or File)
 *
 * Used by:
 *   - CoursePanel for CRUD operations
 *   - ReportService for looking up course details in reports
 *   - AcademicProgressionService (via DAO) for graduation credit calculations
 */
public class CourseService {
    // DAOFactory selects CourseDAOImpl (DB) or FileCourseDao (File) at runtime
    private final CourseDao courseDao = DAOFactory.getCourseDAO();

    public void addCourse(Course course) {
        ValidationUtils.requireNotBlank(course.getCourseId(), "Course ID cannot be blank");
        ValidationUtils.requireNotBlank(course.getCourseName(), "Course name cannot be blank");
        ValidationUtils.requirePositive(course.getCredits(), "Credits must be positive");
        ValidationUtils.requireNotBlank(course.getDepartment(), "Department cannot be blank");

        try {
            courseDao.addCourse(course);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add course", e);
        }
    }

    public void updateCourse(Course course) {
        ValidationUtils.requireNotBlank(course.getCourseId(), "Course ID cannot be blank");

        try {
            courseDao.updateCourse(course);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update course", e);
        }
    }

    public void deleteCourse(String courseId) {
        ValidationUtils.requireNotBlank(courseId, "Course ID cannot be blank");

        try {
            courseDao.deleteCourse(courseId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete course", e);
        }
    }

    public Optional<Course> getCourseById(String courseId) {
        ValidationUtils.requireNotBlank(courseId, "Course ID cannot be blank");

        try {
            return courseDao.getCourseById(courseId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get course", e);
        }
    }

    public List<Course> getAllCourses() {
        try {
            return courseDao.getAllCourses();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get all courses", e);
        }
    }
}