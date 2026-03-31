package com.chuka.srms.service;

import com.chuka.srms.dao.DAOFactory;
import com.chuka.srms.dao.TutorDao;
import com.chuka.srms.model.Tutor;
import com.chuka.srms.util.ValidationUtils;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * LAYER: Application Logic Layer (Service Layer)
 * FILE:  TutorService.java
 * ============================================================
 *
 * This class is the BUSINESS LOGIC GATEWAY for all Tutor operations.
 *
 * How it works:
 * - Called by TutorPanel (GUI) when the admin adds, updates, or deletes tutors.
 * - Validates that all required fields (tutorId, firstName, lastName, department)
 *   are not blank before attempting to save.
 * - Delegates data operations to the TutorDAO (either DatabaseDAO or FileDAO).
 *
 * Architecture Flow:
 *   TutorPanel (GUI)  →  TutorService (here)  →  TutorDAO (DB or File)
 *
 * Department Admin Use Case (PDF Section 8.2):
 *   Department admins use this service to maintain tutor records,
 *   which are then used by CourseAllocationService to assign tutors to courses.
 */
public class TutorService {
    // DAOFactory auto-selects TutorDAOImpl (DB) or FileTutorDao (File)
    private final TutorDao tutorDao = DAOFactory.getTutorDAO();

    public void addTutor(Tutor tutor) {
        ValidationUtils.requireNotBlank(tutor.getTutorId(), "Tutor ID cannot be blank");
        ValidationUtils.requireNotBlank(tutor.getFirstName(), "First name cannot be blank");
        ValidationUtils.requireNotBlank(tutor.getLastName(), "Last name cannot be blank");
        ValidationUtils.requireNotBlank(tutor.getDepartment(), "Department cannot be blank");

        try {
            tutorDao.addTutor(tutor);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add tutor", e);
        }
    }

    public void updateTutor(Tutor tutor) {
        ValidationUtils.requireNotBlank(tutor.getTutorId(), "Tutor ID cannot be blank");

        try {
            tutorDao.updateTutor(tutor);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update tutor", e);
        }
    }

    public void deleteTutor(String tutorId) {
        ValidationUtils.requireNotBlank(tutorId, "Tutor ID cannot be blank");

        try {
            tutorDao.deleteTutor(tutorId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete tutor", e);
        }
    }

    public Optional<Tutor> getTutorById(String tutorId) {
        ValidationUtils.requireNotBlank(tutorId, "Tutor ID cannot be blank");

        try {
            return tutorDao.getTutorById(tutorId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get tutor", e);
        }
    }

    public List<Tutor> getAllTutors() {
        try {
            return tutorDao.getAllTutors();
        } catch (Exception e) {
            throw new RuntimeException("Failed to get all tutors", e);
        }
    }
}