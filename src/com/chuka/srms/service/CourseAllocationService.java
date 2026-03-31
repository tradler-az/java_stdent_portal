package com.chuka.srms.service;

import com.chuka.srms.dao.DAOFactory;
import com.chuka.srms.dao.CourseAllocationDao;
import com.chuka.srms.model.CourseAllocation;
import com.chuka.srms.util.ValidationUtils;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Application Logic Layer (Service Layer)
 * FILE:  CourseAllocationService.java
 * ============================================================
 *
 * This class manages the ASSIGNMENT OF TUTORS TO COURSES for admin use.
 *
 * How it works:
 * - Called by CourseAllocationPanel (GUI) when department admins assign
 *   a tutor to teach a specific course in a given semester and year.
 * - Validates that allocationId, courseId, tutorId, semester and year are valid.
 * - Delegates to CourseAllocationDAO to persist the record.
 *
 * Architecture Flow:
 *   CourseAllocationPanel (GUI)  →  CourseAllocationService (here)  →  CourseAllocationDAO
 *
 * Admin Use Case (PDF Section 8.3):
 *   Department admin allocates, for example, TUT001 → CSCI223, Semester 1, Year 1.
 *   This allocation then appears in the Tutor Course Load report.
 */
public class CourseAllocationService {
    // Auto-selects DB or File DAO based on -Dsrms.persistence mode
    private final CourseAllocationDao courseAllocationDao = DAOFactory.getCourseAllocationDAO();

    public void addCourseAllocation(CourseAllocation allocation) {
        ValidationUtils.requireNotBlank(allocation.getAllocationId(), "Allocation ID cannot be blank");
        ValidationUtils.requireNotBlank(allocation.getCourseId(), "Course ID cannot be blank");
        ValidationUtils.requireNotBlank(allocation.getTutorId(), "Tutor ID cannot be blank");
        ValidationUtils.requirePositive(allocation.getSemester(), "Semester must be positive");
        ValidationUtils.requirePositive(allocation.getYear(), "Year must be positive");

        try {
            courseAllocationDao.addAllocation(allocation);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add course allocation", e);
        }
    }

    public void updateCourseAllocation(CourseAllocation allocation) {
        ValidationUtils.requireNotBlank(allocation.getAllocationId(), "Allocation ID cannot be blank");

        try {
            courseAllocationDao.updateAllocation(allocation);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update course allocation", e);
        }
    }

    public void deleteCourseAllocation(String allocationId) {
        ValidationUtils.requireNotBlank(allocationId, "Allocation ID cannot be blank");

        try {
            courseAllocationDao.deleteAllocation(allocationId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete course allocation", e);
        }
    }

    public Optional<CourseAllocation> getCourseAllocationById(String allocationId) {
        ValidationUtils.requireNotBlank(allocationId, "Allocation ID cannot be blank");

        try {
            return courseAllocationDao.getAllocationById(allocationId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get course allocation", e);
        }
    }

    public List<CourseAllocation> getAllCourseAllocations() {
        try {
            return courseAllocationDao.getAllAllocations();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get all course allocations", e);
        }
    }

    public List<CourseAllocation> getAllocationsByTutor(String tutorId) {
        ValidationUtils.requireNotBlank(tutorId, "Tutor ID cannot be blank");

        try {
            return courseAllocationDao.getAllocationsByTutor(tutorId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get allocations by tutor", e);
        }
    }

    public List<CourseAllocation> getAllocationsByCourse(String courseId) {
        ValidationUtils.requireNotBlank(courseId, "Course ID cannot be blank");

        try {
            return courseAllocationDao.getAllocationsByCourse(courseId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get allocations by course", e);
        }
    }
}