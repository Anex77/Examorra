package com.examoraa.ui;

import com.examoraa.dao.ResultDAO;
import com.examoraa.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class AdminVerifyMarksFrame extends JFrame {

    private final String username;

    private final Color PRIMARY_COLOR = new Color(108, 92, 231);
    private final Color TEXT_COLOR = new Color(35, 35, 50);
    private final Color SECONDARY_TEXT = new Color(110, 110, 125);
    private final Color BACKGROUND_COLOR = new Color(248, 248, 252);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color BORDER_COLOR = new Color(230, 230, 238);
    private final Color SUCCESS_COLOR = new Color(35, 150, 85);

    private JPanel mainPanel;
    private JPanel contentPanel;
    private JLabel titleLabel;
    private JLabel subtitleLabel;

    private JTable marksTable;
    private DefaultTableModel marksTableModel;

    private int currentExamId = -1;

    public AdminVerifyMarksFrame(String username) {

        this.username = username;

        setTitle("Examorra - Verify Marks");
        setSize(1250, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        buildUI();
        showExamList();

        setVisible(true);
    }

    // =========================================================
    // MAIN UI
    // =========================================================

    private void buildUI() {

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        // =====================================================
        // HEADER
        // =====================================================

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(
                new EmptyBorder(20, 30, 20, 30)
        );

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS
                )
        );
        titlePanel.setOpaque(false);

        titleLabel = new JLabel("Verify Marks");
        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        25
                )
        );
        titleLabel.setForeground(PRIMARY_COLOR);

        subtitleLabel = new JLabel(
                "Review faculty-submitted marks before approval."
        );
        subtitleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                )
        );
        subtitleLabel.setForeground(SECONDARY_TEXT);

        titlePanel.add(titleLabel);
        titlePanel.add(
                Box.createVerticalStrut(5)
        );
        titlePanel.add(subtitleLabel);

        headerPanel.add(
                titlePanel,
                BorderLayout.WEST
        );

        mainPanel.add(
                headerPanel,
                BorderLayout.NORTH
        );

        // =====================================================
        // CONTENT
        // =====================================================

        contentPanel = new JPanel(
                new BorderLayout()
        );
        contentPanel.setBackground(
                BACKGROUND_COLOR
        );

        mainPanel.add(
                contentPanel,
                BorderLayout.CENTER
        );

        setContentPane(mainPanel);
    }

    // =========================================================
    // SHOW EXAM LIST
    // =========================================================

    private void showExamList() {

        currentExamId = -1;

        titleLabel.setText("Verify Marks");

        subtitleLabel.setText(
                "Exams with marks waiting for Admin approval."
        );

        contentPanel.removeAll();

        JPanel wrapper = new JPanel(
                new BorderLayout()
        );
        wrapper.setBackground(
                BACKGROUND_COLOR
        );
        wrapper.setBorder(
                new EmptyBorder(
                        25,
                        30,
                        25,
                        30
                )
        );

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(
                new BoxLayout(
                        headingPanel,
                        BoxLayout.Y_AXIS
                )
        );
        headingPanel.setOpaque(false);

        JLabel headingLabel = new JLabel(
                "Examinations Awaiting Verification"
        );
        headingLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        23
                )
        );
        headingLabel.setForeground(
                TEXT_COLOR
        );

        JLabel descriptionLabel = new JLabel(
                "Select an examination to review individual marks or verify all submitted marks."
        );
        descriptionLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                )
        );
        descriptionLabel.setForeground(
                SECONDARY_TEXT
        );

        headingPanel.add(headingLabel);
        headingPanel.add(
                Box.createVerticalStrut(6)
        );
        headingPanel.add(descriptionLabel);

        wrapper.add(
                headingPanel,
                BorderLayout.NORTH
        );

        JPanel examListPanel = new JPanel();
        examListPanel.setLayout(
                new BoxLayout(
                        examListPanel,
                        BoxLayout.Y_AXIS
                )
        );
        examListPanel.setBackground(
                BACKGROUND_COLOR
        );

        JScrollPane scrollPane = new JScrollPane(
                examListPanel
        );
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        wrapper.add(
                scrollPane,
                BorderLayout.CENTER
        );

        JPanel bottomPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        10,
                        0
                )
        );
        bottomPanel.setOpaque(false);

        JButton refreshButton =
                createSecondaryButton("Refresh");

        refreshButton.addActionListener(
                e -> showExamList()
        );

        JButton backButton =
                createSecondaryButton("Back");

        backButton.addActionListener(
                e -> goBackToDashboard()
        );

        bottomPanel.add(refreshButton);
        bottomPanel.add(backButton);

        wrapper.add(
                bottomPanel,
                BorderLayout.SOUTH
        );

        contentPanel.add(
                wrapper,
                BorderLayout.CENTER
        );

        loadPendingExams(examListPanel);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // =========================================================
    // LOAD PENDING EXAMS
    // =========================================================

    private void loadPendingExams(
            JPanel examListPanel
    ) {

        String sql = """
                SELECT
                    e.exam_id,
                    e.exam_name,
                    e.exam_type,
                    e.exam_date,
                    e.start_time,
                    e.duration,
                    e.total_marks,
                    c.course_code,
                    c.course_name,
                    d.department_name,
                    y.year_name,
                    s.semester_name,
                    COUNT(r.result_id) AS pending_count
                FROM results r
                JOIN exams e
                    ON r.exam_id = e.exam_id
                JOIN courses c
                    ON e.course_id = c.course_id
                JOIN departments d
                    ON c.department_id = d.department_id
                JOIN semesters s
                    ON c.semester_id = s.semester_id
                JOIN years y
                    ON s.year_id = y.year_id
                JOIN exam_attendance ea
                    ON r.exam_id = ea.exam_id
                    AND r.student_id = ea.student_id
                WHERE r.verification_status = 'PENDING'
                  AND ea.status = 'PRESENT'
                GROUP BY
                    e.exam_id,
                    e.exam_name,
                    e.exam_type,
                    e.exam_date,
                    e.start_time,
                    e.duration,
                    e.total_marks,
                    c.course_code,
                    c.course_name,
                    d.department_name,
                    y.year_name,
                    s.semester_name
                ORDER BY
                    e.exam_date,
                    e.start_time,
                    e.exam_name
                """;

        boolean found = false;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                found = true;

                ExamPendingData data =
                        new ExamPendingData(
                                resultSet.getInt("exam_id"),
                                resultSet.getString("exam_name"),
                                resultSet.getString("exam_type"),
                                resultSet.getDate("exam_date"),
                                resultSet.getTime("start_time"),
                                resultSet.getInt("duration"),
                                resultSet.getInt("total_marks"),
                                resultSet.getString("course_code"),
                                resultSet.getString("course_name"),
                                resultSet.getString("department_name"),
                                resultSet.getString("year_name"),
                                resultSet.getString("semester_name"),
                                resultSet.getInt("pending_count")
                        );

                examListPanel.add(
                        createExamCard(data)
                );

                examListPanel.add(
                        Box.createVerticalStrut(15)
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JLabel errorLabel =
                    new JLabel(
                            "Unable to load pending examinations."
                    );

            errorLabel.setFont(
                    new Font(
                            "SansSerif",
                            Font.PLAIN,
                            15
                    )
            );
            errorLabel.setForeground(
                    Color.RED
            );

            examListPanel.add(errorLabel);

            return;
        }

        if (!found) {

            JPanel emptyPanel =
                    new JPanel();

            emptyPanel.setLayout(
                    new BoxLayout(
                            emptyPanel,
                            BoxLayout.Y_AXIS
                    )
            );

            emptyPanel.setBackground(
                    CARD_COLOR
            );
            emptyPanel.setBorder(
                    new EmptyBorder(
                            40,
                            40,
                            40,
                            40
                    )
            );

            JLabel iconLabel =
                    new JLabel("✓");

            iconLabel.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            40
                    )
            );

            iconLabel.setForeground(
                    SUCCESS_COLOR
            );
            iconLabel.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            JLabel messageLabel =
                    new JLabel(
                            "No marks are waiting for approval."
                    );

            messageLabel.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            18
                    )
            );

            messageLabel.setForeground(
                    TEXT_COLOR
            );

            messageLabel.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            JLabel subLabel =
                    new JLabel(
                            "All submitted marks have been verified."
                    );

            subLabel.setFont(
                    new Font(
                            "SansSerif",
                            Font.PLAIN,
                            14
                    )
            );

            subLabel.setForeground(
                    SECONDARY_TEXT
            );

            subLabel.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            emptyPanel.add(iconLabel);
            emptyPanel.add(
                    Box.createVerticalStrut(10)
            );
            emptyPanel.add(messageLabel);
            emptyPanel.add(
                    Box.createVerticalStrut(5)
            );
            emptyPanel.add(subLabel);

            emptyPanel.setMaximumSize(
                    new Dimension(
                            Integer.MAX_VALUE,
                            180
                    )
            );

            examListPanel.add(emptyPanel);
        }
    }

    // =========================================================
    // CREATE EXAM CARD
    // =========================================================

    private JPanel createExamCard(
            ExamPendingData data
    ) {

        JPanel card =
                new JPanel(
                        new BorderLayout(20, 10)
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
                                20,
                                22,
                                20,
                                22
                        )
                )
        );

        card.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        270
                )
        );

        // =====================================================
        // LEFT - EXAM INFORMATION
        // =====================================================

        JPanel infoPanel =
                new JPanel();

        infoPanel.setLayout(
                new BoxLayout(
                        infoPanel,
                        BoxLayout.Y_AXIS
                )
        );

        infoPanel.setOpaque(false);

        JLabel examNameLabel =
                new JLabel(
                        data.examName
                );

        examNameLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        20
                )
        );

        examNameLabel.setForeground(
                TEXT_COLOR
        );

        JLabel examTypeLabel =
                new JLabel(
                        data.examType
                );

        examTypeLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        examTypeLabel.setForeground(
                PRIMARY_COLOR
        );

        infoPanel.add(examNameLabel);
        infoPanel.add(
                Box.createVerticalStrut(3)
        );
        infoPanel.add(examTypeLabel);
        infoPanel.add(
                Box.createVerticalStrut(14)
        );

        JPanel detailsGrid =
                new JPanel(
                        new GridLayout(
                                0,
                                2,
                                25,
                                7
                        )
                );

        detailsGrid.setOpaque(false);

        addDetail(
                detailsGrid,
                "Course",
                data.courseCode
                        + " - "
                        + data.courseName
        );

        addDetail(
                detailsGrid,
                "Department",
                data.departmentName
        );

        addDetail(
                detailsGrid,
                "Year",
                data.yearName
        );

        addDetail(
                detailsGrid,
                "Semester",
                data.semesterName
        );

        addDetail(
                detailsGrid,
                "Exam Date",
                formatDate(data.examDate)
        );

        addDetail(
                detailsGrid,
                "Start Time",
                formatTime(data.startTime)
        );

        addDetail(
                detailsGrid,
                "Duration",
                data.duration + " minutes"
        );

        addDetail(
                detailsGrid,
                "Total Marks",
                String.valueOf(data.totalMarks)
        );

        infoPanel.add(detailsGrid);

        // =====================================================
        // RIGHT - PENDING COUNT + BUTTONS
        // =====================================================

        JPanel actionPanel =
                new JPanel();

        actionPanel.setLayout(
                new BoxLayout(
                        actionPanel,
                        BoxLayout.Y_AXIS
                )
        );

        actionPanel.setOpaque(false);

        JLabel pendingLabel =
                new JLabel(
                        data.pendingCount
                                + " student"
                                + (
                                data.pendingCount == 1
                                        ? ""
                                        : "s"
                        )
                                + " pending"
                );

        pendingLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        16
                )
        );

        pendingLabel.setForeground(
                PRIMARY_COLOR
        );

        pendingLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        actionPanel.add(pendingLabel);

        actionPanel.add(
                Box.createVerticalStrut(18)
        );

        JButton viewButton =
                createPrimaryButton(
                        "View Marks"
                );

        viewButton.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        viewButton.addActionListener(
                e -> showStudentMarks(
                        data.examId,
                        data.examName,
                        data.courseCode,
                        data.courseName,
                        data.departmentName,
                        data.yearName,
                        data.semesterName,
                        data.examDate,
                        data.startTime,
                        data.totalMarks
                )
        );

        JButton verifyAllButton =
                createSuccessButton(
                        "Verify All"
                );

        verifyAllButton.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        verifyAllButton.addActionListener(
                e -> verifyAllForExam(data)
        );

        actionPanel.add(viewButton);
        actionPanel.add(
                Box.createVerticalStrut(8)
        );
        actionPanel.add(verifyAllButton);

        card.add(
                infoPanel,
                BorderLayout.CENTER
        );

        card.add(
                actionPanel,
                BorderLayout.EAST
        );

        return card;
    }

    // =========================================================
    // ADD DETAIL
    // =========================================================

    private void addDetail(
            JPanel panel,
            String label,
            String value
    ) {

        JPanel detailPanel =
                new JPanel(
                        new BorderLayout(
                                5,
                                0
                        )
                );

        detailPanel.setOpaque(false);

        JLabel labelComponent =
                new JLabel(
                        label + ":"
                );

        labelComponent.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        labelComponent.setForeground(
                SECONDARY_TEXT
        );

        JLabel valueComponent =
                new JLabel(value);

        valueComponent.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        valueComponent.setForeground(
                TEXT_COLOR
        );

        detailPanel.add(
                labelComponent,
                BorderLayout.WEST
        );

        detailPanel.add(
                valueComponent,
                BorderLayout.CENTER
        );

        panel.add(detailPanel);
    }

    // =========================================================
    // SHOW STUDENT MARKS
    // =========================================================

    private void showStudentMarks(
            int examId,
            String examName,
            String courseCode,
            String courseName,
            String departmentName,
            String yearName,
            String semesterName,
            Date examDate,
            Time startTime,
            int totalMarks
    ) {

        currentExamId = examId;

        titleLabel.setText(
                "Marks Verification"
        );

        subtitleLabel.setText(
                examName
                        + " | "
                        + courseCode
                        + " | "
                        + departmentName
                        + " | "
                        + yearName
                        + " | "
                        + semesterName
        );

        contentPanel.removeAll();

        JPanel wrapper =
                new JPanel(
                        new BorderLayout(
                                0,
                                15
                        )
                );

        wrapper.setBackground(
                BACKGROUND_COLOR
        );

        wrapper.setBorder(
                new EmptyBorder(
                        20,
                        30,
                        20,
                        30
                )
        );

        // =====================================================
        // EXAM INFORMATION BAR
        // =====================================================

        JPanel examInfoPanel =
                new JPanel(
                        new GridLayout(
                                2,
                                5,
                                15,
                                5
                        )
                );

        examInfoPanel.setBackground(
                CARD_COLOR
        );

        examInfoPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                12,
                                15,
                                12,
                                15
                        )
                )
        );

        addInfoLabel(
                examInfoPanel,
                "Course",
                courseCode + " - " + courseName
        );

        addInfoLabel(
                examInfoPanel,
                "Department",
                departmentName
        );

        addInfoLabel(
                examInfoPanel,
                "Year",
                yearName
        );

        addInfoLabel(
                examInfoPanel,
                "Semester",
                semesterName
        );

        addInfoLabel(
                examInfoPanel,
                "Total Marks",
                String.valueOf(totalMarks)
        );

        addInfoLabel(
                examInfoPanel,
                "Exam Date",
                formatDate(examDate)
        );

        addInfoLabel(
                examInfoPanel,
                "Start Time",
                formatTime(startTime)
        );

        addInfoLabel(
                examInfoPanel,
                "Duration",
                "As scheduled"
        );

        addInfoLabel(
                examInfoPanel,
                "Status",
                "Pending Verification"
        );

        wrapper.add(
                examInfoPanel,
                BorderLayout.NORTH
        );

        // =====================================================
        // TABLE
        // =====================================================

        marksTableModel =
                new DefaultTableModel(
                        new Object[]{
                                "Select",
                                "Result ID",
                                "Student",
                                "Marks",
                                "Total Marks",
                                "Attendance",
                                "Status",
                                "Action"
                        },
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {

                        return column == 0
                                || column == 7;
                    }

                    @Override
                    public Class<?> getColumnClass(
                            int column
                    ) {

                        if (column == 0) {
                            return Boolean.class;
                        }

                        return Object.class;
                    }
                };

        marksTable =
                new JTable(
                        marksTableModel
                );

        marksTable.setRowHeight(36);

        marksTable.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        marksTable.getTableHeader()
                .setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                13
                        )
                );

        marksTable.getTableHeader()
                .setReorderingAllowed(false);

        marksTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        marksTable.setShowGrid(false);

        marksTable.setIntercellSpacing(
                new Dimension(0, 0)
        );

        marksTable.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(60);

        marksTable.getColumnModel()
                .getColumn(1)
                .setMinWidth(0);

        marksTable.getColumnModel()
                .getColumn(1)
                .setMaxWidth(0);

        marksTable.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(0);

        marksTable.getColumnModel()
                .getColumn(2)
                .setPreferredWidth(220);

        marksTable.getColumnModel()
                .getColumn(3)
                .setPreferredWidth(100);

        marksTable.getColumnModel()
                .getColumn(4)
                .setPreferredWidth(110);

        marksTable.getColumnModel()
                .getColumn(5)
                .setPreferredWidth(120);

        marksTable.getColumnModel()
                .getColumn(6)
                .setPreferredWidth(130);

        marksTable.getColumnModel()
                .getColumn(7)
                .setPreferredWidth(100);

        // =====================================================
        // BUTTON COLUMN
        // =====================================================

        marksTable.getColumnModel()
                .getColumn(7)
                .setCellRenderer(
                        new VerifyButtonRenderer()
                );

        marksTable.getColumnModel()
                .getColumn(7)
                .setCellEditor(
                        new VerifyButtonEditor(
                                new JCheckBox()
                        )
                );

        JScrollPane scrollPane =
                new JScrollPane(
                        marksTable
                );

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        BORDER_COLOR
                )
        );

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        wrapper.add(
                scrollPane,
                BorderLayout.CENTER
        );

        // =====================================================
        // BUTTONS
        // =====================================================

        JPanel bottomPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                10,
                                0
                        )
                );

        bottomPanel.setOpaque(false);

        JButton selectAllButton =
                createSecondaryButton(
                        "Select All"
                );

        selectAllButton.addActionListener(
                e -> selectAllStudents()
        );

        JButton clearButton =
                createSecondaryButton(
                        "Clear Selection"
                );

        clearButton.addActionListener(
                e -> clearSelection()
        );

        JButton verifySelectedButton =
                createSuccessButton(
                        "Verify Selected"
                );

        verifySelectedButton.addActionListener(
                e -> verifySelectedMarks()
        );

        JButton backButton =
                createSecondaryButton(
                        "Back to Exams"
                );

        backButton.addActionListener(
                e -> showExamList()
        );

        JButton refreshButton =
                createSecondaryButton(
                        "Refresh"
                );

        refreshButton.addActionListener(
                e -> reloadCurrentExam(
                        examId,
                        examName,
                        courseCode,
                        courseName,
                        departmentName,
                        yearName,
                        semesterName,
                        examDate,
                        startTime,
                        totalMarks
                )
        );

        bottomPanel.add(selectAllButton);
        bottomPanel.add(clearButton);
        bottomPanel.add(verifySelectedButton);
        bottomPanel.add(refreshButton);
        bottomPanel.add(backButton);

        wrapper.add(
                bottomPanel,
                BorderLayout.SOUTH
        );

        contentPanel.add(
                wrapper,
                BorderLayout.CENTER
        );

        loadStudentMarks(examId);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // =========================================================
    // LOAD STUDENT MARKS
    // =========================================================

    private void loadStudentMarks(
            int examId
    ) {

        marksTableModel.setRowCount(0);

        String sql = """
                SELECT
                    r.result_id,
                    s.name AS student_name,
                    r.score,
                    e.total_marks,
                    COALESCE(
                        ea.status,
                        'NOT RECORDED'
                    ) AS attendance_status,
                    r.verification_status
                FROM results r
                JOIN students s
                    ON r.student_id = s.student_id
                JOIN exams e
                    ON r.exam_id = e.exam_id
                LEFT JOIN exam_attendance ea
                    ON r.exam_id = ea.exam_id
                    AND r.student_id = ea.student_id
                WHERE r.exam_id = ?
                  AND r.verification_status = 'PENDING'
                  AND ea.status = 'PRESENT'
                ORDER BY s.name
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    examId
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    int resultId =
                            resultSet.getInt(
                                    "result_id"
                            );

                    String studentName =
                            resultSet.getString(
                                    "student_name"
                            );

                    int score =
                            resultSet.getInt(
                                    "score"
                            );

                    int totalMarks =
                            resultSet.getInt(
                                    "total_marks"
                            );

                    String attendanceStatus =
                            resultSet.getString(
                                    "attendance_status"
                            );

                    String verificationStatus =
                            resultSet.getString(
                                    "verification_status"
                            );

                    marksTableModel.addRow(
                            new Object[]{
                                    false,
                                    resultId,
                                    studentName,
                                    score,
                                    totalMarks,
                                    attendanceStatus,
                                    verificationStatus,
                                    "Verify"
                            }
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load student marks.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // SELECT ALL
    // =========================================================

    private void selectAllStudents() {

        for (
                int row = 0;
                row < marksTableModel.getRowCount();
                row++
        ) {

            marksTableModel.setValueAt(
                    true,
                    row,
                    0
            );
        }
    }

    // =========================================================
    // CLEAR SELECTION
    // =========================================================

    private void clearSelection() {

        for (
                int row = 0;
                row < marksTableModel.getRowCount();
                row++
        ) {

            marksTableModel.setValueAt(
                    false,
                    row,
                    0
            );
        }
    }

    // =========================================================
    // VERIFY SELECTED
    // =========================================================

    private void verifySelectedMarks() {

        List<Integer> resultIds =
                new ArrayList<>();

        for (
                int row = 0;
                row < marksTableModel.getRowCount();
                row++
        ) {

            Boolean selected =
                    (Boolean)
                            marksTableModel.getValueAt(
                                    row,
                                    0
                            );

            if (
                    Boolean.TRUE.equals(
                            selected
                    )
            ) {

                int resultId =
                        Integer.parseInt(
                                String.valueOf(
                                        marksTableModel.getValueAt(
                                                row,
                                                1
                                        )
                                )
                        );

                resultIds.add(
                        resultId
                );
            }
        }

        if (resultIds.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select at least one result.",
                    "No Results Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Verify "
                                + resultIds.size()
                                + " selected result"
                                + (
                                resultIds.size() == 1
                                        ? ""
                                        : "s"
                        )
                                + "?",
                        "Confirm Verification",
                        JOptionPane.YES_NO_OPTION
                );

        if (
                choice
                        != JOptionPane.YES_OPTION
        ) {

            return;
        }

        ResultDAO resultDAO =
                new ResultDAO();

        int verifiedCount =
                resultDAO.verifyResults(
                        resultIds
                );

        JOptionPane.showMessageDialog(
                this,
                verifiedCount
                        + " result"
                        + (
                        verifiedCount == 1
                                ? ""
                                : "s"
                )
                        + " verified successfully.",
                "Verification Complete",
                JOptionPane.INFORMATION_MESSAGE
        );

        if (currentExamId != -1) {

            loadStudentMarks(
                    currentExamId
            );
        }
    }

    // =========================================================
    // VERIFY ALL FOR EXAM
    // =========================================================

    private void verifyAllForExam(
            ExamPendingData data
    ) {

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Verify all "
                                + data.pendingCount
                                + " pending marks for:\n\n"
                                + data.examName
                                + "\n"
                                + data.courseCode
                                + " - "
                                + data.courseName
                                + "\n"
                                + data.departmentName
                                + " | "
                                + data.yearName
                                + " | "
                                + data.semesterName,
                        "Confirm Verify All",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

        if (
                choice
                        != JOptionPane.YES_OPTION
        ) {

            return;
        }

        ResultDAO resultDAO =
                new ResultDAO();

        int verifiedCount =
                resultDAO.verifyResultsForExam(
                        data.examId
                );

        JOptionPane.showMessageDialog(
                this,
                verifiedCount
                        + " result"
                        + (
                        verifiedCount == 1
                                ? ""
                                : "s"
                )
                        + " verified successfully.",
                "Verification Complete",
                JOptionPane.INFORMATION_MESSAGE
        );

        showExamList();
    }

    // =========================================================
    // VERIFY ONE RESULT
    // =========================================================

    private void verifySingleResult(
            int resultId
    ) {

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to verify this result?",
                        "Confirm Verification",
                        JOptionPane.YES_NO_OPTION
                );

        if (
                choice
                        != JOptionPane.YES_OPTION
        ) {

            return;
        }

        ResultDAO resultDAO =
                new ResultDAO();

        boolean verified =
                resultDAO.verifyResult(
                        resultId
                );

        if (verified) {

            JOptionPane.showMessageDialog(
                    this,
                    "Marks verified successfully.",
                    "Verification Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadStudentMarks(
                    currentExamId
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "The marks could not be verified.\n"
                            + "The result may already be verified "
                            + "or the student's attendance may not be PRESENT.",
                    "Verification Failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // =========================================================
    // RELOAD CURRENT EXAM
    // =========================================================

    private void reloadCurrentExam(
            int examId,
            String examName,
            String courseCode,
            String courseName,
            String departmentName,
            String yearName,
            String semesterName,
            Date examDate,
            Time startTime,
            int totalMarks
    ) {

        showStudentMarks(
                examId,
                examName,
                courseCode,
                courseName,
                departmentName,
                yearName,
                semesterName,
                examDate,
                startTime,
                totalMarks
        );
    }

    // =========================================================
    // BACK TO DASHBOARD
    // =========================================================

    private void goBackToDashboard() {

        dispose();

        new AdminDashboard(
                username
        ).setVisible(true);
    }

    // =========================================================
    // INFO LABEL
    // =========================================================

    private void addInfoLabel(
            JPanel panel,
            String label,
            String value
    ) {

        JPanel item =
                new JPanel();

        item.setLayout(
                new BoxLayout(
                        item,
                        BoxLayout.Y_AXIS
                )
        );

        item.setOpaque(false);

        JLabel labelComponent =
                new JLabel(label);

        labelComponent.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        11
                )
        );

        labelComponent.setForeground(
                SECONDARY_TEXT
        );

        JLabel valueComponent =
                new JLabel(value);

        valueComponent.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        valueComponent.setForeground(
                TEXT_COLOR
        );

        item.add(labelComponent);
        item.add(
                Box.createVerticalStrut(3)
        );
        item.add(valueComponent);

        panel.add(item);
    }

    // =========================================================
    // DATE FORMAT
    // =========================================================

    private String formatDate(
            Date date
    ) {

        if (date == null) {
            return "-";
        }

        return new SimpleDateFormat(
                "dd MMM yyyy"
        ).format(date);
    }

    // =========================================================
    // TIME FORMAT
    // =========================================================

    private String formatTime(
            Time time
    ) {

        if (time == null) {
            return "-";
        }

        return new SimpleDateFormat(
                "hh:mm a"
        ).format(time);
    }

    // =========================================================
    // PRIMARY BUTTON
    // =========================================================

    private JButton createPrimaryButton(
            String text
    ) {

        JButton button =
                new JButton(text);

        button.setFocusPainted(false);
        button.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        button.setPreferredSize(
                new Dimension(
                        125,
                        35
                )
        );

        return button;
    }

    // =========================================================
    // SECONDARY BUTTON
    // =========================================================

    private JButton createSecondaryButton(
            String text
    ) {

        JButton button =
                new JButton(text);

        button.setFocusPainted(false);
        button.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        button.setPreferredSize(
                new Dimension(
                        125,
                        35
                )
        );

        return button;
    }

    // =========================================================
    // SUCCESS BUTTON
    // =========================================================

    private JButton createSuccessButton(
            String text
    ) {

        JButton button =
                new JButton(text);

        button.setFocusPainted(false);

        button.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        button.setPreferredSize(
                new Dimension(
                        125,
                        35
                )
        );

        button.setForeground(
                SUCCESS_COLOR
        );

        return button;
    }

    // =========================================================
    // VERIFY BUTTON RENDERER
    // =========================================================

    private class VerifyButtonRenderer
            extends JButton
            implements javax.swing.table.TableCellRenderer {

        public VerifyButtonRenderer() {

            setText("Verify");
            setFocusPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column
        ) {

            setText("Verify");

            return this;
        }
    }

    // =========================================================
    // VERIFY BUTTON EDITOR
    // =========================================================

    private class VerifyButtonEditor
            extends DefaultCellEditor {

        private final JButton button;

        private int resultId;

        public VerifyButtonEditor(
                JCheckBox checkBox
        ) {

            super(checkBox);

            button =
                    new JButton("Verify");

            button.setFocusPainted(false);

            button.addActionListener(
                    e -> {

                        fireEditingStopped();

                        verifySingleResult(
                                resultId
                        );
                    }
            );
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table,
                Object value,
                boolean isSelected,
                int row,
                int column
        ) {

            resultId =
                    Integer.parseInt(
                            String.valueOf(
                                    table.getValueAt(
                                            row,
                                            1
                                    )
                            )
                    );

            return button;
        }

        @Override
        public Object getCellEditorValue() {

            return "Verify";
        }
    }

    // =========================================================
    // EXAM PENDING DATA
    // =========================================================

    private static class ExamPendingData {

        int examId;
        String examName;
        String examType;
        Date examDate;
        Time startTime;
        int duration;
        int totalMarks;
        String courseCode;
        String courseName;
        String departmentName;
        String yearName;
        String semesterName;
        int pendingCount;

        ExamPendingData(
                int examId,
                String examName,
                String examType,
                Date examDate,
                Time startTime,
                int duration,
                int totalMarks,
                String courseCode,
                String courseName,
                String departmentName,
                String yearName,
                String semesterName,
                int pendingCount
        ) {

            this.examId = examId;
            this.examName = examName;
            this.examType = examType;
            this.examDate = examDate;
            this.startTime = startTime;
            this.duration = duration;
            this.totalMarks = totalMarks;
            this.courseCode = courseCode;
            this.courseName = courseName;
            this.departmentName = departmentName;
            this.yearName = yearName;
            this.semesterName = semesterName;
            this.pendingCount = pendingCount;
        }
    }
}