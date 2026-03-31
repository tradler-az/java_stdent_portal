package com.chuka.srms.view;

import com.chuka.srms.service.EnrollmentService;
import com.chuka.srms.model.Enrollment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class EnrollmentPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField idField, studentIdField, courseIdField, semesterField, yearField;
    private JFormattedTextField dateField;
    private EnrollmentService enrollmentService = new EnrollmentService();

    public EnrollmentPanel() {
        setLayout(new BorderLayout());

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Enrollment ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(15);
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        studentIdField = new JTextField(15);
        formPanel.add(studentIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Course ID:"), gbc);
        gbc.gridx = 1;
        courseIdField = new JTextField(15);
        formPanel.add(courseIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        semesterField = new JTextField(15);
        formPanel.add(semesterField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        yearField = new JTextField(15);
        formPanel.add(yearField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Enrollment Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        dateField = new JFormattedTextField();
        dateField.setColumns(15);
        formPanel.add(dateField, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Enrollment");
        JButton updateButton = new JButton("Update Enrollment");
        JButton deleteButton = new JButton("Delete Enrollment");
        JButton clearButton = new JButton("Clear");
        JButton refreshButton = new JButton("Refresh");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(refreshButton);

        // Form container
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Table
        String[] columnNames = {"Enrollment ID", "Student ID", "Course ID", "Semester", "Year", "Enrollment Date"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedEnrollment();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addEnrollment());
        updateButton.addActionListener(e -> updateEnrollment());
        deleteButton.addActionListener(e -> deleteEnrollment());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadEnrollments());

        // Load initial data
        loadEnrollments();
    }

    private void loadEnrollments() {
        try {
            List<Enrollment> enrollments = enrollmentService.getAllEnrollments();
            tableModel.setRowCount(0);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            for (Enrollment enrollment : enrollments) {
                Object[] row = {
                    enrollment.getEnrollmentId(),
                    enrollment.getStudentId(),
                    enrollment.getCourseId(),
                    enrollment.getSemester(),
                    enrollment.getYear(),
                    enrollment.getEnrollmentDate().format(formatter)
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading enrollments: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedEnrollment() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            idField.setText((String) tableModel.getValueAt(selectedRow, 0));
            studentIdField.setText((String) tableModel.getValueAt(selectedRow, 1));
            courseIdField.setText((String) tableModel.getValueAt(selectedRow, 2));
            semesterField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 3)));
            yearField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 4)));
            dateField.setText((String) tableModel.getValueAt(selectedRow, 5));
        }
    }

    private void addEnrollment() {
        try {
            if (validateForm()) {
                LocalDate enrollmentDate = LocalDate.parse(dateField.getText().trim());
                Enrollment enrollment = new Enrollment(
                    idField.getText().trim(),
                    studentIdField.getText().trim(),
                    courseIdField.getText().trim(),
                    Integer.parseInt(semesterField.getText().trim()),
                    Integer.parseInt(yearField.getText().trim()),
                    enrollmentDate
                );

                enrollmentService.addEnrollment(enrollment);
                clearForm();
                loadEnrollments();
                JOptionPane.showMessageDialog(this, "Enrollment added successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding enrollment: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateEnrollment() {
        try {
            if (validateForm()) {
                LocalDate enrollmentDate = LocalDate.parse(dateField.getText().trim());
                Enrollment enrollment = new Enrollment(
                    idField.getText().trim(),
                    studentIdField.getText().trim(),
                    courseIdField.getText().trim(),
                    Integer.parseInt(semesterField.getText().trim()),
                    Integer.parseInt(yearField.getText().trim()),
                    enrollmentDate
                );

                enrollmentService.updateEnrollment(enrollment);
                clearForm();
                loadEnrollments();
                JOptionPane.showMessageDialog(this, "Enrollment updated successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating enrollment: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteEnrollment() {
        try {
            String enrollmentId = idField.getText().trim();
            if (enrollmentId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select an enrollment to delete.",
                                            "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this enrollment?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                enrollmentService.deleteEnrollment(enrollmentId);
                clearForm();
                loadEnrollments();
                JOptionPane.showMessageDialog(this, "Enrollment deleted successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting enrollment: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        idField.setText("");
        studentIdField.setText("");
        courseIdField.setText("");
        semesterField.setText("");
        yearField.setText("");
        dateField.setText("");
        table.clearSelection();
    }

    private boolean validateForm() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enrollment ID is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (studentIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (courseIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course ID is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Integer.parseInt(semesterField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Semester must be a valid number.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Year must be a valid number.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            LocalDate.parse(dateField.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Enrollment date must be in YYYY-MM-DD format.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
}