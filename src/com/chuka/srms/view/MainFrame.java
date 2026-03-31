package com.chuka.srms.view;

import javax.swing.*;
import java.awt.*;

/**
 * ============================================================
 * LAYER: Presentation Layer (GUI)
 * FILE:  MainFrame.java
 * ============================================================
 *
 * This is the MAIN APPLICATION WINDOW (entry point for the GUI).
 *
 * How it works:
 * - Extends JFrame to create the top-level window for the SRMS.
 * - Uses a JTabbedPane to organise all management sections
 *   into separate tabs, so the user can switch between managing
 *   Students, Courses, Tutors, Enrollments, Results, etc.
 * - Each tab contains a dedicated JPanel (e.g. StudentPanel,
 *   CoursePanel) that handles input and display for that entity.
 *
 * Architecture Role:
 *   MainFrame is the "orchestrator" of the GUI. It does not
 *   contain any business logic — it simply assembles and displays
 *   the panels. All data operations go through the Service Layer.
 *
 * Entry Point:
 *   The main() method launches the window on the Swing Event
 *   Dispatch Thread (EDT), which is the correct way to start
 *   all Swing applications (thread-safety requirement).
 *
 * How to run:
 *   java -Dsrms.persistence=DATABASE -cp "lib/*:classes:src" com.chuka.srms.view.MainFrame
 */
public class MainFrame extends JFrame {

    /**
     * Constructor: builds and assembles the full application window.
     * Called once when the app starts.
     */
    public MainFrame() {
        setTitle("Chuka University - Student Records Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Close app when window is closed
        setLocationRelativeTo(null); // Center the window on screen

        // JTabbedPane organises the app into sections — one tab per entity
        JTabbedPane tabbedPane = new JTabbedPane();

        // Each tab instantiates a dedicated panel for managing that entity
        tabbedPane.addTab("Students", new StudentPanel());             // PDF Section 3.1
        tabbedPane.addTab("Courses", new CoursePanel());               // PDF Section 3.2
        tabbedPane.addTab("Tutors", new TutorPanel());                 // PDF Section 3.3
        tabbedPane.addTab("Enrollments", new EnrollmentPanel());       // PDF Section 3.4
        tabbedPane.addTab("Results", new ExaminationResultPanel());    // PDF Section 3.5
        tabbedPane.addTab("Allocations", new CourseAllocationPanel()); // PDF Section 3.6 (admin)
        tabbedPane.addTab("Reports", new ReportPanel());               // PDF Section 10

        add(tabbedPane); // attach the tabbed pane to the main window
    }

    /**
     * Application entry point.
     * SwingUtilities.invokeLater ensures the GUI is created on the
     * Event Dispatch Thread (EDT) — required for thread safety in Swing.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}