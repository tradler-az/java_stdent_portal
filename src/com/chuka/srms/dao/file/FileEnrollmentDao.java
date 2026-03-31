package com.chuka.srms.dao.file;

import com.chuka.srms.dao.EnrollmentDao;
import com.chuka.srms.model.Enrollment;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class FileEnrollmentDao extends AbstractFileDao<Enrollment> implements EnrollmentDao {
    public FileEnrollmentDao(Path dataDir) {
        super(dataDir, dataDir.resolve("enrollments.txt"), Enrollment::fromString, Enrollment::toString, Enrollment::getEnrollmentId);
    }

    @Override
    public void addEnrollment(Enrollment enrollment) throws Exception {
        addEntity(enrollment);
    }

    @Override
    public void updateEnrollment(Enrollment enrollment) throws Exception {
        updateEntity(enrollment);
    }

    @Override
    public void deleteEnrollment(String enrollmentId) throws Exception {
        deleteEntity(enrollmentId);
    }

    @Override
    public Optional<Enrollment> getEnrollmentById(String enrollmentId) throws Exception {
        return findEntityById(enrollmentId);
    }

    @Override
    public List<Enrollment> getAllEnrollments() throws Exception {
        return readEntities();
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudent(String studentId) throws Exception {
        return findBy(e -> e.getStudentId().equalsIgnoreCase(studentId));
    }

    @Override
    public List<Enrollment> getEnrollmentsByCourse(String courseId) throws Exception {
        return findBy(e -> e.getCourseId().equalsIgnoreCase(courseId));
    }

    @Override
    public List<Enrollment> getEnrollmentsByStudentSemesterYear(String studentId, int semester, int year) throws Exception {
        return findBy(e -> e.getStudentId().equalsIgnoreCase(studentId) && e.getSemester() == semester && e.getYear() == year);
    }

    @Override
    public List<Enrollment> getEnrollmentsByCourseSemesterYear(String courseId, int semester, int year) throws Exception {
        return findBy(e -> e.getCourseId().equalsIgnoreCase(courseId) && e.getSemester() == semester && e.getYear() == year);
    }
}