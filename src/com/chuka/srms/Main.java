package com.chuka.srms;

import com.chuka.srms.service.StudentService;
import com.chuka.srms.model.Student;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        StudentService service = new StudentService();
        List<Student> students = service.getAllStudents();
        System.out.println("Loaded " + students.size() + " students from data/students.txt using file persistence.");
        if (!students.isEmpty()) {
            System.out.println("First student: " + students.get(0).toString());
        }
    }
}

