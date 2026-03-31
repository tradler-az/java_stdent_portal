package com.chuka.srms.dao.file;

import com.chuka.srms.dao.ExaminationResultDao;
import com.chuka.srms.model.ExaminationResult;
import com.chuka.srms.model.Enrollment;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FileExaminationResultDao extends AbstractFileDao<ExaminationResult> implements ExaminationResultDao {
    public FileExaminationResultDao(Path dataDir) {
        super(dataDir, dataDir.resolve("examination_results.txt"), ExaminationResult::fromString, ExaminationResult::toString,
                ExaminationResult::getResultId);
    }

    @Override
    public void addResult(ExaminationResult result) throws Exception {
        addEntity(result);
    }

    @Override
    public void updateResult(ExaminationResult result) throws Exception {
        updateEntity(result);
    }

    @Override
    public void deleteResult(String resultId) throws Exception {
        deleteEntity(resultId);
    }

    @Override
    public Optional<ExaminationResult> getResultById(String resultId) throws Exception {
        return findEntityById(resultId);
    }

    @Override
    public List<ExaminationResult> getAllResults() throws Exception {
        return readEntities();
    }

    @Override
    public List<ExaminationResult> getResultsByEnrollment(String enrollmentId) throws Exception {
        return findBy(result -> result.getEnrollmentId().equalsIgnoreCase(enrollmentId));
    }

    @Override
    public List<ExaminationResult> getResultsByStudent(String studentId) throws Exception {
        // Need to join through enrollments
        FileEnrollmentDao enrollmentDao = new FileEnrollmentDao(dataDir);
        List<Enrollment> studentEnrollments = enrollmentDao.getEnrollmentsByStudent(studentId);

        List<ExaminationResult> results = new ArrayList<>();
        for (Enrollment enrollment : studentEnrollments) {
            results.addAll(getResultsByEnrollment(enrollment.getEnrollmentId()));
        }

        return results;
    }
}
