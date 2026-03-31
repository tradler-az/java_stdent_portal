package com.chuka.srms.dao.file;

import com.chuka.srms.dao.CourseAllocationDao;
import com.chuka.srms.model.CourseAllocation;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class FileCourseAllocationDao extends AbstractFileDao<CourseAllocation> implements CourseAllocationDao {
    public FileCourseAllocationDao(Path dataDir) {
        super(dataDir, dataDir.resolve("course_allocations.txt"), CourseAllocation::fromString, CourseAllocation::toString,
                CourseAllocation::getAllocationId);
    }

    @Override
    public void addAllocation(CourseAllocation allocation) throws Exception {
        addEntity(allocation);
    }

    @Override
    public void updateAllocation(CourseAllocation allocation) throws Exception {
        updateEntity(allocation);
    }

    @Override
    public void deleteAllocation(String allocationId) throws Exception {
        deleteEntity(allocationId);
    }

    @Override
    public Optional<CourseAllocation> getAllocationById(String allocationId) throws Exception {
        return findEntityById(allocationId);
    }

    @Override
    public List<CourseAllocation> getAllAllocations() throws Exception {
        return readEntities();
    }

    @Override
    public List<CourseAllocation> getAllocationsByCourse(String courseId) throws Exception {
        return findBy(allocation -> allocation.getCourseId().equalsIgnoreCase(courseId));
    }

    @Override
    public List<CourseAllocation> getAllocationsByTutor(String tutorId) throws Exception {
        return findBy(allocation -> allocation.getTutorId().equalsIgnoreCase(tutorId));
    }
}

