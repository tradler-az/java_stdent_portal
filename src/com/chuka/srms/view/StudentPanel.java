package com.chuka.srms.view;

import com.chuka.srms.service.StudentService;
import com.chuka.srms.service.AcademicProgressionService;
import com.chuka.srms.model.Student;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class StudentPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField idField, firstNameField, lastNameField, majorField, semesterField, yearField, statusField;
    private JFormattedTextField dateField;
    private StudentService studentService = new StudentService();
    private AcademicProgressionService progressionService = new AcademicProgressionService();

    public StudentPanel() {
        setLayout(new BorderLayout());

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(15);
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1;
        firstNameField = new JTextField(15);
        formPanel.add(firstNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1;
        lastNameField = new JTextField(15);
        formPanel.add(lastNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Date of Birth (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        dateField = new JFormattedTextField();
        dateField.setColumns(15);
        formPanel.add(dateField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Major:"), gbc);
        gbc.gridx = 1;
        majorField = new JTextField(15);
        formPanel.add(majorField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Current Semester:"), gbc);
        gbc.gridx = 1;
        semesterField = new JTextField(15);
        formPanel.add(semesterField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Current Year:"), gbc);
        gbc.gridx = 1;
        yearField = new JTextField(15);
        formPanel.add(yearField, gbc);

        gbc.gridx = 0; gbc.gridy = 7;
        formPanel.add(new JLabel("Academic Status:"), gbc);
        gbc.gridx = 1;
        statusField = new JTextField(15);
        formPanel.add(statusField, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "DOB", "Major", "Semester", "Year", "Status"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add Student");
        addBtn.addActionListener(e -> addStudent());
        JButton updateBtn = new JButton("Update Student");
        updateBtn.addActionListener(e -> updateStudent());
        JButton deleteBtn = new JButton("Delete Student");
        deleteBtn.addActionListener(e -> deleteStudent());
        JButton viewAllBtn = new JButton("View All Students");
        viewAllBtn.addActionListener(e -> loadStudents());
        JButton promoteBtn = new JButton("Promote Student");
        promoteBtn.addActionListener(e -> promoteStudent());
        JButton graduationBtn = new JButton("Clear Graduation");
        graduationBtn.addActionListener(e -> clearGraduation());
        JButton clearBtn = new JButton("Clear Form");
        clearBtn.addActionListener(e -> clearForm());

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(viewAllBtn);
        buttonPanel.add(promoteBtn);
        buttonPanel.add(graduationBtn);
        buttonPanel.add(clearBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        loadStudents();
    }

    private void addStudent() {
        try {
            Student student = createStudentFromForm();
            studentService.addStudent(student);
            loadStudents();
            clearForm();
            JOptionPane.showMessageDialog(this, "Student added successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudent() {
        try {
            Student student = createStudentFromForm();
            studentService.updateStudent(student);
            loadStudents();
            clearForm();
            JOptionPane.showMessageDialog(this, "Student updated successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteStudent() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Student ID to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            studentService.deleteStudent(id);
            loadStudents();
            clearForm();
            JOptionPane.showMessageDialog(this, "Student deleted successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStudents() {
        try {
            List<Student> students = studentService.getAllStudents();
            tableModel.setRowCount(0);
            for (Student student : students) {
                tableModel.addRow(new Object[]{
                    student.getStudentId(),
                    student.getFullName(),
                    student.getDateOfBirth(),
                    student.getMajor(),
                    student.getCurrentSemester(),
                    student.getCurrentYear(),
                    student.getAcademicStatus()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void promoteStudent() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Student ID to promote", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            progressionService.promoteStudent(id);
            loadStudents();
            JOptionPane.showMessageDialog(this, "Student promoted successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error promoting student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearGraduation() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Student ID to clear for graduation", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            progressionService.clearForGraduation(id);
            loadStudents();
            JOptionPane.showMessageDialog(this, "Student cleared for graduation!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error clearing graduation: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        idField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        dateField.setText("");
        majorField.setText("");
        semesterField.setText("");
        yearField.setText("");
        statusField.setText("");
    }

    private Student createStudentFromForm() throws Exception {
        String id = idField.getText().trim();
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String dateStr = dateField.getText().trim();
        String major = majorField.getText().trim();
        String semesterStr = semesterField.getText().trim();
        String yearStr = yearField.getText().trim();
        String status = statusField.getText().trim();

        LocalDate dateOfBirth;
        try {
            dateOfBirth = LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD");
        }

        int semester = Integer.parseInt(semesterStr);
        int year = Integer.parseInt(yearStr);

        return new Student(id, firstName, lastName, dateOfBirth, major, semester, year, status);
    }
}

