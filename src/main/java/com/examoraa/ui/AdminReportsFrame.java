package com.examoraa.ui;

import com.examoraa.util.DBConnection;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

/**
 * Admin Reports
 *
 * Single-page professional report dashboard.
 * All information is loaded directly from the Examorra database.
 */
public class AdminReportsFrame extends JFrame {

    private final String username;

    // ---------------------------------------------------------
    // COLORS
    // ---------------------------------------------------------

    private final Color PRIMARY_COLOR = new Color(108, 92, 231);
    private final Color PRIMARY_LIGHT = new Color(241, 239, 255);

    private final Color TEXT_COLOR = new Color(35, 35, 50);
    private final Color SECONDARY_TEXT = new Color(105, 105, 120);

    private final Color BACKGROUND_COLOR = new Color(246, 247, 250);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color BORDER_COLOR = new Color(228, 229, 235);

    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color WARNING_COLOR = new Color(243, 156, 18);
    private final Color DANGER_COLOR = new Color(220, 70, 70);

    // ---------------------------------------------------------
    // CONSTRUCTOR
    // ---------------------------------------------------------

    public AdminReportsFrame(String username) {

        this.username = username;

        setTitle("Examorra - Admin Reports");

        /*
         * Full-screen desktop application view.
         */
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setMinimumSize(
                new Dimension(1100, 700)
        );

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        buildUI();
    }

    // =========================================================
    // BUILD MAIN UI
    // =========================================================

    private void buildUI() {

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(
                BACKGROUND_COLOR
        );

        // -----------------------------------------------------
        // HEADER
        // -----------------------------------------------------

        JPanel headerPanel =
                createHeader();

        mainPanel.add(
                headerPanel,
                BorderLayout.NORTH
        );

        // -----------------------------------------------------
        // SCROLLABLE REPORT
        // -----------------------------------------------------

        JPanel reportPanel =
                new JPanel();

        reportPanel.setLayout(
                new BoxLayout(
                        reportPanel,
                        BoxLayout.Y_AXIS
                )
        );

        reportPanel.setBackground(
                BACKGROUND_COLOR
        );

        reportPanel.setBorder(
                new EmptyBorder(
                        25,
                        35,
                        40,
                        35
                )
        );

        // -----------------------------------------------------
        // USER OVERVIEW
        // -----------------------------------------------------

        reportPanel.add(
                createSectionTitle(
                        "User Overview",
                        "System user distribution"
                )
        );

        reportPanel.add(
                Box.createVerticalStrut(12)
        );

        JPanel userCards =
                createUserOverviewCards();

        reportPanel.add(userCards);

        reportPanel.add(
                Box.createVerticalStrut(28)
        );

        // -----------------------------------------------------
        // EXAMINATION OVERVIEW
        // -----------------------------------------------------

        reportPanel.add(
                createSectionTitle(
                        "Examination Overview",
                        "Overall examination statistics"
                )
        );

        reportPanel.add(
                Box.createVerticalStrut(12)
        );

        JPanel examCards =
                createExaminationOverviewCards();

        reportPanel.add(examCards);

        reportPanel.add(
                Box.createVerticalStrut(28)
        );

        // -----------------------------------------------------
        // ATTENDANCE + RESULTS
        // -----------------------------------------------------

        JPanel middlePanel =
                new JPanel(
                        new GridLayout(
                                1,
                                2,
                                20,
                                0
                        )
                );

        middlePanel.setOpaque(false);

        JPanel attendancePanel =
                createAttendanceOverview();

        JPanel resultsPanel =
                createResultsOverview();

        middlePanel.add(
                attendancePanel
        );

        middlePanel.add(
                resultsPanel
        );

        reportPanel.add(
                middlePanel
        );

        reportPanel.add(
                Box.createVerticalStrut(28)
        );

        // -----------------------------------------------------
        // ACADEMIC OVERVIEW
        // -----------------------------------------------------

        reportPanel.add(
                createSectionTitle(
                        "Academic Overview",
                        "Current academic structure"
                )
        );

        reportPanel.add(
                Box.createVerticalStrut(12)
        );

        JPanel academicCards =
                createAcademicOverview();

        reportPanel.add(
                academicCards
        );

        reportPanel.add(
                Box.createVerticalStrut(28)
        );

        // -----------------------------------------------------
        // EXAMINATION DETAILS
        // -----------------------------------------------------

        reportPanel.add(
                createSectionTitle(
                        "Examination Details",
                        "Detailed overview of examinations"
                )
        );

        reportPanel.add(
                Box.createVerticalStrut(12)
        );

        JPanel examDetails =
                createExamDetailsTable();

        reportPanel.add(
                examDetails
        );

        JScrollPane scrollPane =
                new JScrollPane(
                        reportPanel
                );

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        scrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(18);

        mainPanel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        setContentPane(mainPanel);
    }

    // =========================================================
    // HEADER
    // =========================================================

    private JPanel createHeader() {

        JPanel headerPanel =
                new JPanel(
                        new BorderLayout()
                );

        headerPanel.setBackground(
                Color.WHITE
        );

        headerPanel.setBorder(
                new EmptyBorder(
                        18,
                        30,
                        18,
                        30
                )
        );

        // -----------------------------------------------------
        // LEFT SIDE
        // -----------------------------------------------------

        JPanel titlePanel =
                new JPanel();

        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS
                )
        );

        titlePanel.setOpaque(false);

        JLabel title =
                new JLabel(
                        "Admin Reports"
                );

        title.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        26
                )
        );

        title.setForeground(
                TEXT_COLOR
        );

        JLabel subtitle =
                new JLabel(
                        "Comprehensive overview of the Examorra examination system"
                );

        subtitle.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        subtitle.setForeground(
                SECONDARY_TEXT
        );

        titlePanel.add(title);

        titlePanel.add(
                Box.createVerticalStrut(4)
        );

        titlePanel.add(subtitle);

        headerPanel.add(
                titlePanel,
                BorderLayout.WEST
        );

        // -----------------------------------------------------
        // RIGHT SIDE
        // -----------------------------------------------------

        JButton backButton =
                new JButton(
                        "← Dashboard"
                );

        styleSecondaryButton(
                backButton
        );

        backButton.addActionListener(
                e -> {

                    new AdminDashboard(
                            username
                    ).setVisible(true);

                    dispose();
                }
        );

        headerPanel.add(
                backButton,
                BorderLayout.EAST
        );

        return headerPanel;
    }

    // =========================================================
    // USER OVERVIEW
    // =========================================================

    private JPanel createUserOverviewCards() {

        JPanel panel =
                new JPanel(
                        new GridLayout(
                                1,
                                3,
                                18,
                                0
                        )
                );

        panel.setOpaque(false);

        int totalUsers =
                getCount(
                        "SELECT COUNT(*) FROM users"
                );

        int totalStudents =
                getCount(
                        "SELECT COUNT(*) FROM students"
                );

        int totalFaculty =
                getCount(
                        "SELECT COUNT(*) FROM faculty"
                );

        panel.add(
                createStatCard(
                        "Total Users",
                        String.valueOf(
                                totalUsers
                        ),
                        "Registered system accounts",
                        PRIMARY_COLOR
                )
        );

        panel.add(
                createStatCard(
                        "Students",
                        String.valueOf(
                                totalStudents
                        ),
                        "Registered students",
                        SUCCESS_COLOR
                )
        );

        panel.add(
                createStatCard(
                        "Faculty",
                        String.valueOf(
                                totalFaculty
                        ),
                        "Registered faculty members",
                        WARNING_COLOR
                )
        );

        return panel;
    }

    // =========================================================
    // EXAMINATION OVERVIEW
    // =========================================================

    private JPanel createExaminationOverviewCards() {

        JPanel panel =
                new JPanel(
                        new GridLayout(
                                1,
                                5,
                                15,
                                0
                        )
                );

        panel.setOpaque(false);

        int totalExams =
                getCount(
                        "SELECT COUNT(*) FROM exams"
                );

        int upcomingExams =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM exams
                        WHERE status = 'UPCOMING'
                        """
                );

        int completedExams =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM exams
                        WHERE status = 'COMPLETED'
                        """
                );

        int semesterExams =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM exams
                        WHERE exam_type =
                              'Semester Examination'
                        """
                );

        int midTermExams =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM exams
                        WHERE exam_type =
                              'Mid-Term Examination'
                        """
                );

        panel.add(
                createCompactStatCard(
                        "Total Exams",
                        String.valueOf(
                                totalExams
                        ),
                        PRIMARY_COLOR
                )
        );

        panel.add(
                createCompactStatCard(
                        "Upcoming",
                        String.valueOf(
                                upcomingExams
                        ),
                        WARNING_COLOR
                )
        );

        panel.add(
                createCompactStatCard(
                        "Completed",
                        String.valueOf(
                                completedExams
                        ),
                        SUCCESS_COLOR
                )
        );

        panel.add(
                createCompactStatCard(
                        "Semester Exams",
                        String.valueOf(
                                semesterExams
                        ),
                        PRIMARY_COLOR
                )
        );

        panel.add(
                createCompactStatCard(
                        "Mid-Term Exams",
                        String.valueOf(
                                midTermExams
                        ),
                        DANGER_COLOR
                )
        );

        return panel;
    }

    // =========================================================
    // ATTENDANCE OVERVIEW
    // =========================================================

    private JPanel createAttendanceOverview() {

        JPanel outer =
                createReportCard();

        JPanel content =
                new JPanel();

        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS
                )
        );

        content.setOpaque(false);

        JLabel title =
                new JLabel(
                        "Registration & Attendance"
                );

        title.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        title.setForeground(
                TEXT_COLOR
        );

        content.add(title);

        content.add(
                Box.createVerticalStrut(16)
        );

        int registrations =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM exam_registrations
                        """
                );

        int present =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM exam_attendance
                        WHERE status = 'PRESENT'
                        """
                );

        int absent =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM exam_attendance
                        WHERE status = 'ABSENT'
                        """
                );

        int recorded =
                present + absent;

        int notRecorded =
                Math.max(
                        0,
                        registrations - recorded
                );

        double attendancePercentage =
                recorded == 0
                        ? 0
                        : (present * 100.0)
                        / recorded;

        content.add(
                createReportRow(
                        "Total Registrations",
                        String.valueOf(
                                registrations
                        ),
                        TEXT_COLOR
                )
        );

        content.add(
                createReportRow(
                        "Present",
                        String.valueOf(
                                present
                        ),
                        SUCCESS_COLOR
                )
        );

        content.add(
                createReportRow(
                        "Absent",
                        String.valueOf(
                                absent
                        ),
                        DANGER_COLOR
                )
        );

        content.add(
                createReportRow(
                        "Not Recorded",
                        String.valueOf(
                                notRecorded
                        ),
                        WARNING_COLOR
                )
        );

        content.add(
                createReportRow(
                        "Attendance Rate",
                        String.format(
                                "%.1f%%",
                                attendancePercentage
                        ),
                        PRIMARY_COLOR
                )
        );

        outer.add(
                content,
                BorderLayout.CENTER
        );

        return outer;
    }

    // =========================================================
    // RESULTS OVERVIEW
    // =========================================================

    private JPanel createResultsOverview() {

        JPanel outer =
                createReportCard();

        JPanel content =
                new JPanel();

        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS
                )
        );

        content.setOpaque(false);

        JLabel title =
                new JLabel(
                        "Results Overview"
                );

        title.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        title.setForeground(
                TEXT_COLOR
        );

        content.add(title);

        content.add(
                Box.createVerticalStrut(16)
        );

        int resultsEntered =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM results
                        """
                );

        int pending =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM results
                        WHERE verification_status =
                              'PENDING'
                        """
                );

        int verified =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM results
                        WHERE verification_status IN
                              ('VERIFIED', 'PUBLISHED')
                        """
                );

        content.add(
                createReportRow(
                        "Results Entered",
                        String.valueOf(
                                resultsEntered
                        ),
                        TEXT_COLOR
                )
        );

        content.add(
                createReportRow(
                        "Pending Verification",
                        String.valueOf(
                                pending
                        ),
                        WARNING_COLOR
                )
        );

        content.add(
                createReportRow(
                        "Verified / Published",
                        String.valueOf(
                                verified
                        ),
                        SUCCESS_COLOR
                )
        );

        outer.add(
                content,
                BorderLayout.CENTER
        );

        return outer;
    }

    // =========================================================
    // ACADEMIC OVERVIEW
    // =========================================================

    private JPanel createAcademicOverview() {

        JPanel panel =
                new JPanel(
                        new GridLayout(
                                1,
                                3,
                                18,
                                0
                        )
                );

        panel.setOpaque(false);

        int departments =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM departments
                        """
                );

        int courses =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM courses
                        """
                );

        int semesters =
                getCount(
                        """
                        SELECT COUNT(*)
                        FROM semesters
                        """
                );

        panel.add(
                createStatCard(
                        "Departments",
                        String.valueOf(
                                departments
                        ),
                        "Academic departments",
                        PRIMARY_COLOR
                )
        );

        panel.add(
                createStatCard(
                        "Courses",
                        String.valueOf(
                                courses
                        ),
                        "Courses in the system",
                        SUCCESS_COLOR
                )
        );

        panel.add(
                createStatCard(
                        "Semesters",
                        String.valueOf(
                                semesters
                        ),
                        "Configured semesters",
                        WARNING_COLOR
                )
        );

        return panel;
    }

    // =========================================================
    // EXAM DETAILS TABLE
    // =========================================================

    private JPanel createExamDetailsTable() {

        JPanel outer =
                new JPanel(
                        new BorderLayout()
                );

        outer.setBackground(
                CARD_COLOR
        );

        outer.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                0,
                                0,
                                0,
                                0
                        )
                )
        );

        String[] columns = {

                "Exam",
                "Course",
                "Exam Type",
                "Assigned Faculty",
                "Date",
                "Total Marks",
                "Registered",
                "Status"

        };

        DefaultTableModel model =
                new DefaultTableModel(
                        columns,
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {

                        return false;
                    }
                };

        String sql =
                """
                SELECT
                    e.exam_name,
                    c.course_code,
                    c.course_name,
                    e.exam_type,
                    COALESCE(
                        f.name,
                        'Not Assigned'
                    ) AS faculty_name,
                    e.exam_date,
                    e.total_marks,
                    e.status,
                    (
                        SELECT COUNT(*)
                        FROM exam_registrations er
                        WHERE er.exam_id =
                              e.exam_id
                    ) AS registered_count
                FROM exams e
                JOIN courses c
                    ON e.course_id =
                       c.course_id
                LEFT JOIN faculty f
                    ON e.assigned_faculty_id =
                       f.faculty_id
                ORDER BY
                    e.exam_date,
                    e.start_time,
                    e.exam_id
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        );

                ResultSet rs =
                        statement.executeQuery()
        ) {

            while (rs.next()) {

                String course =
                        rs.getString(
                                "course_code"
                        )
                                + " - "
                                + rs.getString(
                                "course_name"
                        );

                model.addRow(
                        new Object[]{

                                rs.getString(
                                        "exam_name"
                                ),

                                course,

                                rs.getString(
                                        "exam_type"
                                ),

                                rs.getString(
                                        "faculty_name"
                                ),

                                rs.getDate(
                                        "exam_date"
                                ),

                                rs.getInt(
                                        "total_marks"
                                ),

                                rs.getInt(
                                        "registered_count"
                                ),

                                rs.getString(
                                        "status"
                                )

                        }
                );
            }

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to load examination details.",
                    e
            );
        }

        JTable table =
                new JTable(model);

        table.setRowHeight(34);

        table.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        table.setForeground(
                TEXT_COLOR
        );

        table.setBackground(
                Color.WHITE
        );

        table.setGridColor(
                new Color(
                        238,
                        239,
                        244
                )
        );

        table.setShowVerticalLines(false);

        table.setAutoCreateRowSorter(
                true
        );

        table.getTableHeader()
                .setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                12
                        )
                );

        table.getTableHeader()
                .setForeground(
                        TEXT_COLOR
                );

        table.getTableHeader()
                .setBackground(
                        new Color(
                                248,
                                248,
                                251
                        )
                );

        table.getTableHeader()
                .setPreferredSize(
                        new Dimension(
                                0,
                                38
                        )
                );

        // -----------------------------------------------------
        // CENTER ALIGNMENT FOR NUMERIC COLUMNS
        // -----------------------------------------------------

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        table.getColumnModel()
                .getColumn(5)
                .setCellRenderer(
                        centerRenderer
                );

        table.getColumnModel()
                .getColumn(6)
                .setCellRenderer(
                        centerRenderer
                );

        // -----------------------------------------------------
        // STATUS RENDERER
        // -----------------------------------------------------

        table.getColumnModel()
                .getColumn(7)
                .setCellRenderer(
                        new StatusCellRenderer()
                );

        // -----------------------------------------------------
        // COLUMN WIDTHS
        // -----------------------------------------------------

        table.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(180);

        table.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(190);

        table.getColumnModel()
                .getColumn(2)
                .setPreferredWidth(160);

        table.getColumnModel()
                .getColumn(3)
                .setPreferredWidth(150);

        table.getColumnModel()
                .getColumn(4)
                .setPreferredWidth(100);

        table.getColumnModel()
                .getColumn(5)
                .setPreferredWidth(90);

        table.getColumnModel()
                .getColumn(6)
                .setPreferredWidth(100);

        table.getColumnModel()
                .getColumn(7)
                .setPreferredWidth(110);

        JScrollPane scrollPane =
                new JScrollPane(
                        table
                );

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        scrollPane.setPreferredSize(
                new Dimension(
                        1000,
                        300
                )
        );

        outer.add(
                scrollPane,
                BorderLayout.CENTER
        );

        return outer;
    }

    // =========================================================
    // LARGE STAT CARD
    // =========================================================

    private JPanel createStatCard(
            String title,
            String value,
            String description,
            Color accent
    ) {

        JPanel card =
                new JPanel(
                        new BorderLayout()
                );

        card.setBackground(
                CARD_COLOR
        );

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                18,
                                20,
                                18,
                                20
                        )
                )
        );

        JPanel leftAccent =
                new JPanel();

        leftAccent.setBackground(
                accent
        );

        leftAccent.setPreferredSize(
                new Dimension(
                        4,
                        0
                )
        );

        card.add(
                leftAccent,
                BorderLayout.WEST
        );

        JPanel content =
                new JPanel();

        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS
                )
        );

        content.setOpaque(false);

        JLabel titleLabel =
                new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        titleLabel.setForeground(
                SECONDARY_TEXT
        );

        JLabel valueLabel =
                new JLabel(value);

        valueLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        30
                )
        );

        valueLabel.setForeground(
                TEXT_COLOR
        );

        JLabel descriptionLabel =
                new JLabel(description);

        descriptionLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        11
                )
        );

        descriptionLabel.setForeground(
                SECONDARY_TEXT
        );

        content.add(titleLabel);

        content.add(
                Box.createVerticalStrut(6)
        );

        content.add(valueLabel);

        content.add(
                Box.createVerticalStrut(3)
        );

        content.add(descriptionLabel);

        card.add(
                content,
                BorderLayout.CENTER
        );

        return card;
    }

    // =========================================================
    // COMPACT STAT CARD
    // =========================================================

    private JPanel createCompactStatCard(
            String title,
            String value,
            Color accent
    ) {

        JPanel card =
                new JPanel(
                        new BorderLayout()
                );

        card.setBackground(
                CARD_COLOR
        );

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                16,
                                16,
                                16,
                                16
                        )
                )
        );

        JPanel accentPanel =
                new JPanel();

        accentPanel.setBackground(
                accent
        );

        accentPanel.setPreferredSize(
                new Dimension(
                        4,
                        0
                )
        );

        card.add(
                accentPanel,
                BorderLayout.WEST
        );

        JPanel content =
                new JPanel();

        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS
                )
        );

        content.setOpaque(false);

        JLabel titleLabel =
                new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        11
                )
        );

        titleLabel.setForeground(
                SECONDARY_TEXT
        );

        JLabel valueLabel =
                new JLabel(value);

        valueLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        26
                )
        );

        valueLabel.setForeground(
                TEXT_COLOR
        );

        content.add(titleLabel);

        content.add(
                Box.createVerticalStrut(5)
        );

        content.add(valueLabel);

        card.add(
                content,
                BorderLayout.CENTER
        );

        return card;
    }

    // =========================================================
    // REPORT CARD
    // =========================================================

    private JPanel createReportCard() {

        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );

        panel.setBackground(
                CARD_COLOR
        );

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                20,
                                22,
                                20,
                                22
                        )
                )
        );

        return panel;
    }

    // =========================================================
    // REPORT ROW
    // =========================================================

    private JPanel createReportRow(
            String label,
            String value,
            Color valueColor
    ) {

        JPanel row =
                new JPanel(
                        new BorderLayout()
                );

        row.setOpaque(false);

        row.setBorder(
                new EmptyBorder(
                        7,
                        0,
                        7,
                        0
                )
        );

        JLabel labelLabel =
                new JLabel(label);

        labelLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        labelLabel.setForeground(
                SECONDARY_TEXT
        );

        JLabel valueLabel =
                new JLabel(value);

        valueLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        14
                )
        );

        valueLabel.setForeground(
                valueColor
        );

        row.add(
                labelLabel,
                BorderLayout.WEST
        );

        row.add(
                valueLabel,
                BorderLayout.EAST
        );

        return row;
    }

    // =========================================================
    // SECTION TITLE
    // =========================================================

    private JPanel createSectionTitle(
            String title,
            String subtitle
    ) {

        JPanel panel =
                new JPanel();

        panel.setLayout(
                new BoxLayout(
                        panel,
                        BoxLayout.Y_AXIS
                )
        );

        panel.setOpaque(false);

        JLabel titleLabel =
                new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        19
                )
        );

        titleLabel.setForeground(
                TEXT_COLOR
        );

        JLabel subtitleLabel =
                new JLabel(subtitle);

        subtitleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        subtitleLabel.setForeground(
                SECONDARY_TEXT
        );

        panel.add(titleLabel);

        panel.add(
                Box.createVerticalStrut(3)
        );

        panel.add(subtitleLabel);

        return panel;
    }

    // =========================================================
    // DATABASE COUNT
    // =========================================================

    private int getCount(
            String sql
    ) {

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        );

                ResultSet rs =
                        statement.executeQuery()
        ) {

            if (rs.next()) {

                return rs.getInt(1);
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return 0;
    }

    // =========================================================
    // SECONDARY BUTTON
    // =========================================================

    private void styleSecondaryButton(
            JButton button
    ) {

        button.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    // =========================================================
    // STATUS RENDERER
    // =========================================================

    private static class StatusCellRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {

            Component component =
                    super.getTableCellRendererComponent(
                            table,
                            value,
                            isSelected,
                            hasFocus,
                            row,
                            column
                    );

            setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            if (!isSelected) {

                String status =
                        value == null
                                ? ""
                                : value.toString();

                if (
                        status.equalsIgnoreCase(
                                "COMPLETED"
                        )
                ) {

                    setForeground(
                            new Color(
                                    39,
                                    174,
                                    96
                            )
                    );

                } else if (
                        status.equalsIgnoreCase(
                                "UPCOMING"
                        )
                ) {

                    setForeground(
                            new Color(
                                    243,
                                    156,
                                    18
                            )
                    );

                } else {

                    setForeground(
                            new Color(
                                    90,
                                    90,
                                    105
                            )
                    );
                }

            }

            return component;
        }
    }

    // =========================================================
    // DATABASE ERROR
    // =========================================================

    private void showDatabaseError(
            String message,
            SQLException e
    ) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                message
                        + "\n\n"
                        + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================================================
    // MAIN
    // =========================================================

    public static void main(
            String[] args
    ) {

        try {

            FlatLightLaf.setup();

        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(
                () -> {

                    AdminReportsFrame frame =
                            new AdminReportsFrame(
                                    "admin1"
                            );

                    frame.setVisible(true);
                }
        );
    }
}