package com.chuka.srms.view;

import com.chuka.srms.service.ExaminationResultService;
import com.chuka.srms.model.ExaminationResult;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ExaminationResultPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField idField, enrollmentIdField, scoreField, gradeField, semesterField, yearField;
    private ExaminationResultService resultService = new ExaminationResultService();

    public ExaminationResultPanel() {
        setLayout(new BorderLayout());

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Result ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(15);
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Enrollment ID:"), gbc);
        gbc.gridx = 1;
        enrollmentIdField = new JTextField(15);
        formPanel.add(enrollmentIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Score:"), gbc);
        gbc.gridx = 1;
        scoreField = new JTextField(15);
        formPanel.add(scoreField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Grade:"), gbc);
        gbc.gridx = 1;
        gradeField = new JTextField(15);
        formPanel.add(gradeField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        semesterField = new JTextField(15);
        formPanel.add(semesterField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        yearField = new JTextField(15);
        formPanel.add(yearField, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Result");
        JButton updateButton = new JButton("Update Result");
        JButton deleteButton = new JButton("Delete Result");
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
        String[] columnNames = {"Result ID", "Enrollment ID", "Score", "Grade", "Semester", "Year"};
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
                loadSelectedResult();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addResult());
        updateButton.addActionListener(e -> updateResult());
        deleteButton.addActionListener(e -> deleteResult());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadResults());

        // Load initial data
        loadResults();
    }

    private void loadResults() {
        try {
            List<ExaminationResult> results = resultService.getAllExaminationResults();
            tableModel.setRowCount(0);
            for (ExaminationResult result : results) {
                Object[] row = {
                    result.getResultId(),
                    result.getEnrollmentId(),
                    result.getScore(),
                    result.getGrade(),
                    result.getSemester(),
                    result.getYear()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading results: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedResult() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            idField.setText((String) tableModel.getValueAt(selectedRow, 0));
            enrollmentIdField.setText((String) tableModel.getValueAt(selectedRow, 1));
            scoreField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 2)));
            gradeField.setText((String) tableModel.getValueAt(selectedRow, 3));
            semesterField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 4)));
            yearField.setText(String.valueOf(tableModel.getValueAt(selectedRow, 5)));
        }
    }

    private void addResult() {
        try {
            if (validateForm()) {
                ExaminationResult result = new ExaminationResult(
                    idField.getText().trim(),
                    enrollmentIdField.getText().trim(),
                    Integer.parseInt(scoreField.getText().trim()),
                    gradeField.getText().trim(),
                    Integer.parseInt(semesterField.getText().trim()),
                    Integer.parseInt(yearField.getText().trim())
                );

                resultService.addExaminationResult(result);
                clearForm();
                loadResults();
                JOptionPane.showMessageDialog(this, "Result added successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding result: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateResult() {
        try {
            if (validateForm()) {
                ExaminationResult result = new ExaminationResult(
                    idField.getText().trim(),
                    enrollmentIdField.getText().trim(),
                    Integer.parseInt(scoreField.getText().trim()),
                    gradeField.getText().trim(),
                    Integer.parseInt(semesterField.getText().trim()),
                    Integer.parseInt(yearField.getText().trim())
                );

                resultService.updateExaminationResult(result);
                clearForm();
                loadResults();
                JOptionPane.showMessageDialog(this, "Result updated successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating result: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteResult() {
        try {
            String resultId = idField.getText().trim();
            if (resultId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a result to delete.",
                                            "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this result?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                resultService.deleteExaminationResult(resultId);
                clearForm();
                loadResults();
                JOptionPane.showMessageDialog(this, "Result deleted successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting result: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        idField.setText("");
        enrollmentIdField.setText("");
        scoreField.setText("");
        gradeField.setText("");
        semesterField.setText("");
        yearField.setText("");
        table.clearSelection();
    }

    private boolean validateForm() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Result ID is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (enrollmentIdField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enrollment ID is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            int score = Integer.parseInt(scoreField.getText().trim());
            if (score < 0 || score > 100) {
                JOptionPane.showMessageDialog(this, "Score must be between 0 and 100.",
                                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Score must be a valid number.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (gradeField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Grade is required.",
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