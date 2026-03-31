package com.chuka.srms.service;

import com.chuka.srms.dao.DAOFactory;
import com.chuka.srms.dao.StudentDao;
import com.chuka.srms.dao.CourseDao;
import com.chuka.srms.dao.EnrollmentDao;
import com.chuka.srms.dao.ExaminationResultDao;
import com.chuka.srms.dao.CourseAllocationDao;
import com.chuka.srms.model.Student;
import com.chuka.srms.model.Course;
import com.chuka.srms.model.Enrollment;
import com.chuka.srms.model.ExaminationResult;
import com.chuka.srms.model.CourseAllocation;
import com.chuka.srms.util.ValidationUtils;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ============================================================
 * LAYER: Application Logic Layer (Service Layer)
 * FILE:  ReportService.java
 * ============================================================
 *
 * This class GENERATES ALL ACADEMIC REPORTS for the SRMS (PDF Section 10).
 *
 * How it works:
 * - Aggregates data from MULTIPLE DAOs (Student, Course, Enrollment,
 *   ExaminationResult, CourseAllocation) to produce formatted text reports.
 * - Reports are returned as formatted Strings, which are then displayed
 *   in a JTextArea inside ReportPanel.
 *
 * Architecture Flow:
 *   ReportPanel (GUI)  →  ReportService (here)  →  Multiple DAOs
 *
 * Reports Generated (PDF Section 10):
 * 1. generateStudentTranscript(studentId):
 *    Full academic history for a student — all courses, scores, and grades.
 *
 * 2. generateCourseEnrollmentReport(courseId, semester, year):
 *    Lists all students enrolled in a specific course for a given semester/year.
 *
 * 3. generateTutorCourseLoadReport(tutorId):
 *    Lists all courses a tutor is allocated to teach, with credits.
 *
 * 4. generateGraduationEligibilityReport():
 *    Lists students in Year 4 Semester 2 or with "Cleared for Graduation" status.
 *
 * 5. generateProbationReport():
 *    Lists students whose academicStatus is "On Probation".
 */
public class ReportService {
    // All DAOs needed to pull cross-entity data for reports
    private final StudentDao studentDao = DAOFactory.getStudentDAO();
    private final CourseDao courseDao = DAOFactory.getCourseDAO();
    private final EnrollmentDao enrollmentDao = DAOFactory.getEnrollmentDAO();
    private final ExaminationResultDao examinationResultDao = DAOFactory.getExaminationResultDAO();
    private final CourseAllocationDao courseAllocationDao = DAOFactory.getCourseAllocationDAO();

    public String generateStudentTranscript(String studentId) {
        ValidationUtils.requireNotBlank(studentId, "Student ID cannot be blank");

        try {
            Optional<Student> studentOpt = studentDao.getStudentById(studentId);
            if (studentOpt.isEmpty()) {
                return "Student not found: " + studentId;
            }

            Student student = studentOpt.get();
            StringBuilder transcript = new StringBuilder();
            transcript.append("STUDENT ACADEMIC TRANSCRIPT\n");
            transcript.append("==========================\n\n");
            transcript.append("Student ID: ").append(student.getStudentId()).append("\n");
            transcript.append("Name: ").append(student.getFullName()).append("\n");
            transcript.append("Major: ").append(student.getMajor()).append("\n");
            transcript.append("Current Status: ").append(student.getAcademicStatus()).append("\n\n");

            List<Enrollment> enrollments = enrollmentDao.getEnrollmentsByStudent(studentId);
            transcript.append("COURSE HISTORY:\n");
            transcript.append("---------------\n");

            for (Enrollment enrollment : enrollments) {
                Optional<Course> courseOpt = courseDao.getCourseById(enrollment.getCourseId());
                if (courseOpt.isPresent()) {
                    Course course = courseOpt.get();
                    transcript.append(String.format("%-15s %-40s %2d credits | Semester %d, Year %d\n",
                        course.getCourseId(), course.getCourseName(), course.getCredits(),
                        enrollment.getSemester(), enrollment.getYear()));

                    List<ExaminationResult> results = examinationResultDao.getResultsByEnrollment(enrollment.getEnrollmentId());
                    if (!results.isEmpty()) {
                        ExaminationResult result = results.get(0);
                        transcript.append(String.format("    Result: Score %d, Grade %s\n", result.getScore(), result.getGrade()));
                    } else {
                        transcript.append("    Result: Not available\n");
                    }
                }
            }

            return transcript.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate student transcript", e);
        }
    }

    public String generateCourseEnrollmentReport(String courseId, int semester, int year) {
        ValidationUtils.requireNotBlank(courseId, "Course ID cannot be blank");
        ValidationUtils.requirePositive(semester, "Semester must be positive");
        ValidationUtils.requirePositive(year, "Year must be positive");

        try {
            Optional<Course> courseOpt = courseDao.getCourseById(courseId);
            if (courseOpt.isEmpty()) {
                return "Course not found: " + courseId;
            }

            Course course = courseOpt.get();
            StringBuilder report = new StringBuilder();
            report.append("COURSE ENROLLMENT REPORT\n");
            report.append("========================\n\n");
            report.append("Course: ").append(course.getCourseName()).append(" (").append(course.getCourseId()).append(")\n");
            report.append("Semester: ").append(semester).append(", Year: ").append(year).append("\n\n");

            List<Enrollment> enrollments = enrollmentDao.getEnrollmentsByCourseSemesterYear(courseId, semester, year);
            report.append("Enrolled Students: ").append(enrollments.size()).append("\n\n");

            for (Enrollment enrollment : enrollments) {
                Optional<Student> studentOpt = studentDao.getStudentById(enrollment.getStudentId());
                if (studentOpt.isPresent()) {
                    Student student = studentOpt.get();
                    report.append("- ").append(student.getFullName()).append(" (").append(student.getStudentId()).append(")\n");
                }
            }

            return report.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate course enrollment report", e);
        }
    }

    public String generateTutorCourseLoadReport(String tutorId) {
        ValidationUtils.requireNotBlank(tutorId, "Tutor ID cannot be blank");

        try {
            StringBuilder report = new StringBuilder();
            report.append("TUTOR COURSE LOAD REPORT\n");
            report.append("=========================\n\n");
            report.append("Tutor ID: ").append(tutorId).append("\n\n");

            List<CourseAllocation> allocations = courseAllocationDao.getAllocationsByTutor(tutorId);
            report.append("Allocated Courses: ").append(allocations.size()).append("\n\n");

            for (CourseAllocation allocation : allocations) {
                Optional<Course> courseOpt = courseDao.getCourseById(allocation.getCourseId());
                if (courseOpt.isPresent()) {
                    Course course = courseOpt.get();
                    report.append(String.format("- %s: %s (%d credits) | Semester %d, Year %d\n",
                        course.getCourseId(), course.getCourseName(), course.getCredits(),
                        allocation.getSemester(), allocation.getYear()));
                }
            }

            return report.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate tutor course load report", e);
        }
    }

    public String generateGraduationEligibilityReport() {
        try {
            StringBuilder report = new StringBuilder();
            report.append("GRADUATION ELIGIBILITY REPORT\n");
            report.append("==============================\n\n");

            List<Student> allStudents = studentDao.getAllStudents();
            List<Student> eligibleStudents = allStudents.stream()
                .filter(student -> "Cleared for Graduation".equals(student.getAcademicStatus()) ||
                                 (student.getCurrentYear() >= 4 && student.getCurrentSemester() >= 2))
                .collect(Collectors.toList());

            report.append("Students Eligible for Graduation: ").append(eligibleStudents.size()).append("\n\n");

            for (Student student : eligibleStudents) {
                report.append("- ").append(student.getFullName()).append(" (").append(student.getStudentId()).append(")\n");
                report.append("  Major: ").append(student.getMajor()).append("\n");
                report.append("  Status: ").append(student.getAcademicStatus()).append("\n\n");
            }

            return report.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate graduation eligibility report", e);
        }
    }

    public String generateProbationReport() {
        try {
            StringBuilder report = new StringBuilder();
            report.append("STUDENTS ON PROBATION REPORT\n");
            report.append("=============================\n\n");

            List<Student> allStudents = studentDao.getAllStudents();
            List<Student> probationStudents = allStudents.stream()
                .filter(student -> "On Probation".equals(student.getAcademicStatus()))
                .collect(Collectors.toList());

            report.append("Students on Probation: ").append(probationStudents.size()).append("\n\n");

            for (Student student : probationStudents) {
                report.append("- ").append(student.getFullName()).append(" (").append(student.getStudentId()).append(")\n");
                report.append("  Major: ").append(student.getMajor()).append("\n");
                report.append("  Current: Year ").append(student.getCurrentYear()).append(", Semester ").append(student.getCurrentSemester()).append("\n\n");
            }

            return report.toString();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate probation report", e);
        }
    }
}