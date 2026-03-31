package com.chuka.srms;

import com.chuka.srms.service.StudentService;
import com.chuka.srms.model.Student;
import java.time.LocalDate;
import java.util.List;

public class TestApp {
    public static void main(String[] args) {
        try {
            StudentService studentService = new StudentService();

            // Test loading students
            List<Student> students = studentService.getAllStudents();
            System.out.println("Loaded " + students.size() + " students");

            for (Student student : students) {
                System.out.println(student.getFullName() + " - " + student.getAcademicStatus());
            }

            // Test adding a student
            Student newStudent = new Student("TEST001", "Test", "Student", LocalDate.of(2000, 1, 1),
                "Computer Science", 1, 1, "Active");
            studentService.addStudent(newStudent);
            System.out.println("Added test student");

            // Load again
            students = studentService.getAllStudents();
            System.out.println("Now loaded " + students.size() + " students");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}