package com.chuka.srms.dao;

import com.chuka.srms.config.AppConfig;
import com.chuka.srms.config.PersistenceMode;
import com.chuka.srms.dao.db.CourseAllocationDAOImpl;
import com.chuka.srms.dao.db.CourseDAOImpl;
import com.chuka.srms.dao.db.EnrollmentDAOImpl;
import com.chuka.srms.dao.db.ExaminationResultDAOImpl;
import com.chuka.srms.dao.db.StudentDAOImpl;
import com.chuka.srms.dao.db.TutorDAOImpl;
import com.chuka.srms.dao.file.FileCourseAllocationDao;
import com.chuka.srms.dao.file.FileCourseDao;
import com.chuka.srms.dao.file.FileEnrollmentDao;
import com.chuka.srms.dao.file.FileExaminationResultDao;
import com.chuka.srms.dao.file.FileStudentDao;
import com.chuka.srms.dao.file.FileTutorDao;

/**
 * Factory pattern for Data Access Layer (ACW layered architecture).
 * Creates appropriate DAO impl based on AppConfig.persistenceMode (FILE/DB).
 * Promotes modularity/scalability - switch persistence without code changes.
 */
public class DAOFactory {
    private DAOFactory() {}  // Singleton-like, prevent instantiation

    public static StudentDao getStudentDAO() {
        return AppConfig.getPersistenceMode() == PersistenceMode.DATABASE ? new StudentDAOImpl() : new FileStudentDao(AppConfig.getDataDirectory());
    }

    public static CourseDao getCourseDAO() {
        return AppConfig.getPersistenceMode() == PersistenceMode.DATABASE ? new CourseDAOImpl() : new FileCourseDao(AppConfig.getDataDirectory());
    }

    public static TutorDao getTutorDAO() {
        return AppConfig.getPersistenceMode() == PersistenceMode.DATABASE ? new TutorDAOImpl() : new FileTutorDao(AppConfig.getDataDirectory());
    }

    public static EnrollmentDao getEnrollmentDAO() {
        return AppConfig.getPersistenceMode() == PersistenceMode.DATABASE ? new EnrollmentDAOImpl() : new FileEnrollmentDao(AppConfig.getDataDirectory());
    }

    public static ExaminationResultDao getExaminationResultDAO() {
        return AppConfig.getPersistenceMode() == PersistenceMode.DATABASE ? new ExaminationResultDAOImpl() : new FileExaminationResultDao(AppConfig.getDataDirectory());
    }

    public static CourseAllocationDao getCourseAllocationDAO() {
        return AppConfig.getPersistenceMode() == PersistenceMode.DATABASE ? new CourseAllocationDAOImpl() : new FileCourseAllocationDao(AppConfig.getDataDirectory());
    }
}
