package com.chuka.srms.view;

import com.chuka.srms.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ReportPanel extends JPanel {
    private JTextArea reportArea;
    private JTextField studentIdField, courseIdField, tutorIdField, semesterField, yearField;
    private JComboBox<String> reportTypeCombo;
    private ReportService reportService = new ReportService();

    public ReportPanel() {
        setLayout(new BorderLayout());

        // Control panel
        JPanel controlPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        controlPanel.add(new JLabel("Report Type:"), gbc);
        gbc.gridx = 1;
        reportTypeCombo = new JComboBox<>(new String[]{
            "Student Transcript",
            "Course Enrollment Report",
            "Tutor Course Load Report",
            "Graduation Eligibility Report",
            "Probation Report"
        });
        controlPanel.add(reportTypeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        controlPanel.add(new JLabel("Student ID (for transcript):"), gbc);
        gbc.gridx = 1;
        studentIdField = new JTextField(15);
        controlPanel.add(studentIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        controlPanel.add(new JLabel("Course ID (for enrollment report):"), gbc);
        gbc.gridx = 1;
        courseIdField = new JTextField(15);
        controlPanel.add(courseIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        controlPanel.add(new JLabel("Tutor ID (for course load report):"), gbc);
        gbc.gridx = 1;
        tutorIdField = new JTextField(15);
        controlPanel.add(tutorIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        controlPanel.add(new JLabel("Semester (for enrollment report):"), gbc);
        gbc.gridx = 1;
        semesterField = new JTextField(15);
        controlPanel.add(semesterField, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        controlPanel.add(new JLabel("Year (for enrollment report):"), gbc);
        gbc.gridx = 1;
        yearField = new JTextField(15);
        controlPanel.add(yearField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        gbc.gridwidth = 2;
        JButton generateButton = new JButton("Generate Report");
        controlPanel.add(generateButton, gbc);

        // Report display area
        reportArea = new JTextArea(20, 60);
        reportArea.setEditable(false);
        reportArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(reportArea);

        // Add components
        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Button action
        generateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                generateReport();
            }
        });

        // Initial message
        reportArea.setText("Select a report type and click 'Generate Report' to view results.");
    }

    private void generateReport() {
        try {
            String reportType = (String) reportTypeCombo.getSelectedItem();
            String report = "";

            switch (reportType) {
                case "Student Transcript":
                    String studentId = studentIdField.getText().trim();
                    if (studentId.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter a Student ID for transcript generation.",
                                                    "Input Required", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    report = reportService.generateStudentTranscript(studentId);
                    break;

                case "Course Enrollment Report":
                    String courseId = courseIdField.getText().trim();
                    String semesterStr = semesterField.getText().trim();
                    String yearStr = yearField.getText().trim();
                    if (courseId.isEmpty() || semesterStr.isEmpty() || yearStr.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter Course ID, Semester, and Year for enrollment report.",
                                                    "Input Required", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    try {
                        int semester = Integer.parseInt(semesterStr);
                        int year = Integer.parseInt(yearStr);
                        report = reportService.generateCourseEnrollmentReport(courseId, semester, year);
                    } catch (NumberFormatException e) {
                        JOptionPane.showMessageDialog(this, "Semester and Year must be valid numbers.",
                                                    "Input Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    break;

                case "Tutor Course Load Report":
                    String tutorId = tutorIdField.getText().trim();
                    if (tutorId.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Please enter a Tutor ID for course load report.",
                                                    "Input Required", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    report = reportService.generateTutorCourseLoadReport(tutorId);
                    break;

                case "Graduation Eligibility Report":
                    report = reportService.generateGraduationEligibilityReport();
                    break;

                case "Probation Report":
                    report = reportService.generateProbationReport();
                    break;

                default:
                    report = "Unknown report type selected.";
            }

            reportArea.setText(report);
            reportArea.setCaretPosition(0); // Scroll to top

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
            reportArea.setText("Error generating report: " + e.getMessage());
        }
    }
}