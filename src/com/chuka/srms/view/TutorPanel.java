package com.chuka.srms.view;

import com.chuka.srms.service.TutorService;
import com.chuka.srms.model.Tutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TutorPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField idField, firstNameField, lastNameField, departmentField;
    private TutorService tutorService = new TutorService();

    public TutorPanel() {
        setLayout(new BorderLayout());

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Tutor ID:"), gbc);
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
        formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        departmentField = new JTextField(15);
        formPanel.add(departmentField, gbc);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add Tutor");
        JButton updateButton = new JButton("Update Tutor");
        JButton deleteButton = new JButton("Delete Tutor");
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
        String[] columnNames = {"Tutor ID", "First Name", "Last Name", "Department"};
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
                loadSelectedTutor();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        // Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addTutor());
        updateButton.addActionListener(e -> updateTutor());
        deleteButton.addActionListener(e -> deleteTutor());
        clearButton.addActionListener(e -> clearForm());
        refreshButton.addActionListener(e -> loadTutors());

        // Load initial data
        loadTutors();
    }

    private void loadTutors() {
        try {
            List<Tutor> tutors = tutorService.getAllTutors();
            tableModel.setRowCount(0);
            for (Tutor tutor : tutors) {
                Object[] row = {
                    tutor.getTutorId(),
                    tutor.getFirstName(),
                    tutor.getLastName(),
                    tutor.getDepartment()
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading tutors: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedTutor() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            idField.setText((String) tableModel.getValueAt(selectedRow, 0));
            firstNameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            lastNameField.setText((String) tableModel.getValueAt(selectedRow, 2));
            departmentField.setText((String) tableModel.getValueAt(selectedRow, 3));
        }
    }

    private void addTutor() {
        try {
            if (validateForm()) {
                Tutor tutor = new Tutor(
                    idField.getText().trim(),
                    firstNameField.getText().trim(),
                    lastNameField.getText().trim(),
                    departmentField.getText().trim()
                );

                tutorService.addTutor(tutor);
                clearForm();
                loadTutors();
                JOptionPane.showMessageDialog(this, "Tutor added successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding tutor: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateTutor() {
        try {
            if (validateForm()) {
                Tutor tutor = new Tutor(
                    idField.getText().trim(),
                    firstNameField.getText().trim(),
                    lastNameField.getText().trim(),
                    departmentField.getText().trim()
                );

                tutorService.updateTutor(tutor);
                clearForm();
                loadTutors();
                JOptionPane.showMessageDialog(this, "Tutor updated successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error updating tutor: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteTutor() {
        try {
            String tutorId = idField.getText().trim();
            if (tutorId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a tutor to delete.",
                                            "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this tutor?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                tutorService.deleteTutor(tutorId);
                clearForm();
                loadTutors();
                JOptionPane.showMessageDialog(this, "Tutor deleted successfully!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting tutor: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        idField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        departmentField.setText("");
        table.clearSelection();
    }

    private boolean validateForm() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tutor ID is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (firstNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "First name is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (lastNameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Last name is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (departmentField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department is required.",
                                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
}