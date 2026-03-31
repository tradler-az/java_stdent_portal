package com.chuka.srms.dao.file;

import com.chuka.srms.dao.TutorDao;
import com.chuka.srms.model.Tutor;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class FileTutorDao extends AbstractFileDao<Tutor> implements TutorDao {
    public FileTutorDao(Path dataDir) {
        super(dataDir, dataDir.resolve("tutors.txt"), Tutor::fromString, Tutor::toString, Tutor::getTutorId);
    }

@Override
    public void addTutor(Tutor tutor) throws Exception {
        addEntity(tutor);
    }

@Override
    public void updateTutor(Tutor tutor) throws Exception {
        updateEntity(tutor);
    }

@Override
    public void deleteTutor(String tutorId) throws Exception {
        deleteEntity(tutorId);
    }

@Override
    public Optional<Tutor> getTutorById(String tutorId) throws Exception {
        return findEntityById(tutorId);
    }

@Override
    public List<Tutor> getAllTutors() throws Exception {
        return readEntities();
    }

    @Override
    public List<Tutor> getTutorsByDepartment(String department) throws Exception {
        return findBy(tutor -> tutor.getDepartment().equalsIgnoreCase(department));
    }
}
