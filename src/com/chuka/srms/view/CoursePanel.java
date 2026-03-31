package com.chuka.srms.view;

import com.chuka.srms.service.CourseService;
import com.chuka.srms.model.Course;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CoursePanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField idField, nameField, creditsField, departmentField;
    private CourseService courseService = new CourseService();

    public CoursePanel() {
        setLayout(new BorderLayout());

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Course ID:"), gbc);
        gbc.gridx = 1;
        idField = new JTextField(15);
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(15);
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Credits:"), gbc);
        gbc.gridx = 1;
        creditsField = new JTextField(15);
        formPanel.add(creditsField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        departmentField = new JTextField(15);
        formPanel.add(departmentField, gbc);

        add(formPanel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Credits", "Department"}, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add Course");
        addBtn.addActionListener(e -> addCourse());
        JButton updateBtn = new JButton("Update Course");
        updateBtn.addActionListener(e -> updateCourse());
        JButton deleteBtn = new JButton("Delete Course");
        deleteBtn.addActionListener(e -> deleteCourse());
        JButton viewAllBtn = new JButton("View All Courses");
        viewAllBtn.addActionListener(e -> loadCourses());
        JButton clearBtn = new JButton("Clear Form");
        clearBtn.addActionListener(e -> clearForm());

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(viewAllBtn);
        buttonPanel.add(clearBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        loadCourses();
    }

    private void addCourse() {
        try {
            Course course = createCourseFromForm();
            courseService.addCourse(course);
            loadCourses();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course added successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding course: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCourse() {
        try {
            Course course = createCourseFromForm();
            courseService.updateCourse(course);
            loadCourses();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course updated successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating course: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteCourse() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Course ID to delete", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            courseService.deleteCourse(id);
            loadCourses();
            clearForm();
            JOptionPane.showMessageDialog(this, "Course deleted successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting course: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadCourses() {
        try {
            List<Course> courses = courseService.getAllCourses();
            tableModel.setRowCount(0);
            for (Course course : courses) {
                tableModel.addRow(new Object[]{
                    course.getCourseId(),
                    course.getCourseName(),
                    course.getCredits(),
                    course.getDepartment()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        creditsField.setText("");
        departmentField.setText("");
    }

    private Course createCourseFromForm() throws Exception {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String creditsStr = creditsField.getText().trim();
        String department = departmentField.getText().trim();

        int credits = Integer.parseInt(creditsStr);

        return new Course(id, name, credits, department);
    }
}

