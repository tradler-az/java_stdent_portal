package com.chuka.srms.dao.file;

import com.chuka.srms.dao.CourseDao;
import com.chuka.srms.model.Course;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class FileCourseDao extends AbstractFileDao<Course> implements CourseDao {
    public FileCourseDao(Path dataDir) {
        super(dataDir, dataDir.resolve("courses.txt"), Course::fromString, Course::toString, Course::getCourseId);
    }

    @Override
    public void addCourse(Course course) throws Exception {
        addEntity(course);
    }

    @Override
    public void updateCourse(Course course) throws Exception {
        updateEntity(course);
    }

    @Override
    public void deleteCourse(String courseId) throws Exception {
        deleteEntity(courseId);
    }

    @Override
    public Optional<Course> getCourseById(String courseId) throws Exception {
        return findEntityById(courseId);
    }

    @Override
    public List<Course> getAllCourses() throws Exception {
        return readEntities();
    }

    @Override
    public List<Course> getCoursesByDepartment(String department) throws Exception {
        Predicate<Course> byDept = c -> c.getDepartment().equalsIgnoreCase(department);
        return findBy(byDept);
    }
}

