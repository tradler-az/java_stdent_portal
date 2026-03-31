package com.chuka.srms.dao.file;

import com.chuka.srms.dao.StudentDao;
import com.chuka.srms.model.Student;
import com.chuka.srms.model.Enrollment;
import com.chuka.srms.model.ExaminationResult;
import com.chuka.srms.model.Course;
import com.chuka.srms.util.ValidationUtils;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class FileStudentDao extends AbstractFileDao<Student> implements StudentDao {
    public FileStudentDao(Path dataDir) {
        super(dataDir, dataDir.resolve("students.txt"), Student::fromString, Student::toString, Student::getStudentId);
    }

    @Override
    public void addStudent(Student student) throws Exception {
        addEntity(student);
    }

    @Override
    public void updateStudent(Student student) throws Exception {
        updateEntity(student);
    }

    @Override
    public void deleteStudent(String studentId) throws Exception {
        deleteEntity(studentId);
    }

    @Override
    public Optional<Student> getStudentById(String studentId) throws Exception {
        return findEntityById(studentId);
    }

    @Override
    public List<Student> getAllStudents() throws Exception {
        return readEntities();
    }

    @Override
    public int countPassedCourses(String studentId, int semester, int year) throws Exception {
        // Need to join enrollments and exam results
        FileEnrollmentDao enrollmentDao = new FileEnrollmentDao(dataDir);
        FileExaminationResultDao resultDao = new FileExaminationResultDao(dataDir);

        List<Enrollment> enrollments = enrollmentDao.getEnrollmentsByStudentSemesterYear(studentId, semester, year);
        int passedCount = 0;

        for (Enrollment enrollment : enrollments) {
            List<ExaminationResult> results = resultDao.getResultsByEnrollment(enrollment.getEnrollmentId());
            if (!results.isEmpty()) {
                ExaminationResult result = results.get(0);
                if (ValidationUtils.isPassingGrade(result.getGrade())) {
                    passedCount++;
                }
            }
        }

        return passedCount;
    }

    @Override
    public boolean hasMetGraduationRequirements(String studentId) throws Exception {
        FileEnrollmentDao enrollmentDao = new FileEnrollmentDao(dataDir);
        FileExaminationResultDao resultDao = new FileExaminationResultDao(dataDir);
        FileCourseDao courseDao = new FileCourseDao(dataDir);

        List<Enrollment> enrollments = enrollmentDao.getEnrollmentsByStudent(studentId);
        int totalCredits = 0;

        for (Enrollment enrollment : enrollments) {
            List<ExaminationResult> results = resultDao.getResultsByEnrollment(enrollment.getEnrollmentId());
            if (!results.isEmpty()) {
                ExaminationResult result = results.get(0);
                if (ValidationUtils.isPassingGrade(result.getGrade())) {
                    Optional<Course> courseOpt = courseDao.getCourseById(enrollment.getCourseId());
                    if (courseOpt.isPresent()) {
                        totalCredits += courseOpt.get().getCredits();
                    }
                }
            }
        }
        return totalCredits >= 120;
    }
}

