package com.chuka.srms.view;

import com.chuka.srms.service.CourseAllocationService;
import com.chuka.srms.model.CourseAllocation;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CourseAllocationPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField idField, courseIdField, tutorIdField, semesterField, yearField;
    private CourseAllocationService allocationService = new CourseAllocationService();

    public CourseAllocationPanel() {
        setLayout(new BorderLayout());

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Allocation ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(15);
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Course ID:"), gbc);
        gbc.gridx = 1;
        courseIdField = new JTextField(15);
        formPanel.add(courseIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Tutor ID:"), gbc);
        gbc.gridx = 1;
        tutorIdField = new JTextField(15);
        formPanel.add(tutorIdField, gbc);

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

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Allocation");
        JButton updateButton = new JButton("Update Allocation");
        JButton deleteButton = new JButton("Delete Allocation");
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
        String[] columnNames = {"Allocation ID", "Course ID", "Tutor ID", "Semester", "Year"};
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
                loadSelectedAllocation();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addAllocation());
        updateButton.addActionListener(e -> updateAllocation());
        deleteButton.addActionListener(e -> deleteAllocation());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadAllocations());

        // Load initial data
        loadAllocations();
    }

    private void loadAllocations() {
        try {
            List<CourseAllocation> allocations = allocationService.getAllCourseAllocations();
            tableModel.setRowCount(0);
            for (CourseAllocation allocation : allocations) {
                Object[] row = {
                    allocation.getAllocationId(),
                    allocation.getCourseId(),
                    allocation.getTutorId(),
                    allocation.getSemester(),
                    allocation.getYear()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading allocations: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedAllocation() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            idField.setText((String) tableModel.getValueAt(selectedRow, 0));
            courseIdField.setText((String) tableModel.getValueAt(selectedRow, 1));
            tutorIdField.setText((String) tableModel.getValueAt(selectedRow, 2));
            semesterField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 3)));
            yearField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 4)));
        }
    }

    private void addAllocation() {
        try {
            if (validateForm()) {
                CourseAllocation allocation = new CourseAllocation(
                    idField.getText().trim(),
                    courseIdField.getText().trim(),
                    tutorIdField.getText().trim(),
                    Integer.parseInt(semesterField.getText().trim()),
                    Integer.parseInt(yearField.getText().trim())
                );

                allocationService.addCourseAllocation(allocation);
                clearForm();
                loadAllocations();
                JOptionPane.showMessageDialog(this, "Allocation added successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding allocation: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateAllocation() {
        try {
            if (validateForm()) {
                CourseAllocation allocation = new CourseAllocation(
                    idField.getText().trim(),
                    courseIdField.getText().trim(),
                    tutorIdField.getText().trim(),
                    Integer.parseInt(semesterField.getText().trim()),
                    Integer.parseInt(yearField.getText().trim())
                );

                allocationService.updateCourseAllocation(allocation);
                clearForm();
                loadAllocations();
                JOptionPane.showMessageDialog(this, "Allocation updated successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating allocation: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteAllocation() {
        try {
            String allocationId = idField.getText().trim();
            if (allocationId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select an allocation to delete.",
                                            "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this allocation?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                allocationService.deleteCourseAllocation(allocationId);
                clearForm();
                loadAllocations();
                JOptionPane.showMessageDialog(this, "Allocation deleted successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting allocation: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        idField.setText("");
        courseIdField.setText("");
        tutorIdField.setText("");
        semesterField.setText("");
        yearField.setText("");
        table.clearSelection();
    }

    private boolean validateForm() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Allocation ID is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (courseIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course ID is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (tutorIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tutor ID is required.",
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
        return true;
    }
}