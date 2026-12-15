package com.examoraa.ui;

import com.examoraa.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class AdminManageExamsFrame extends JFrame {

    private final String username;

    private final Color PRIMARY_COLOR = new Color(108, 92, 231);
    private final Color TEXT_COLOR = new Color(35, 35, 50);
    private final Color SECONDARY_TEXT = new Color(110, 110, 125);
    private final Color BACKGROUND_COLOR = new Color(248, 248, 252);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color BORDER_COLOR = new Color(230, 230, 238);

    private JTable examTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private static final String SEMESTER_EXAMINATION =
            "Semester Examination";

    private static final String MID_TERM_EXAMINATION =
            "Mid-Term Examination";

    /*
     * =========================================================
     * EXAM MARK RULES
     * =========================================================
     *
     * Semester Examination = exactly 80 marks
     * Mid-Term Examination = 2 marks per question
     *
     * Final Result will therefore be:
     *
     * Semester Exam / 80
     * +
     * Mid-Term / 20
     * =
     * Final Result / 100
     *
     * =========================================================
     */

    private static final int SEMESTER_EXAMINATION_TOTAL_MARKS = 80;

    private static final int MID_TERM_MARKS_PER_QUESTION = 2;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    public AdminManageExamsFrame(String username) {
        this.username = username;

        setTitle("Examorra - Manage Exams");
        setSize(1400, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        buildUI();
        loadExams();
    }

    private void buildUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(
                BorderFactory.createEmptyBorder(18, 25, 18, 25)
        );

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Manage Exams");
        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 24)
        );
        titleLabel.setForeground(TEXT_COLOR);

        JLabel subtitleLabel = new JLabel(
                "Create, schedule and manage examinations."
        );
        subtitleLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        subtitleLabel.setForeground(SECONDARY_TEXT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitleLabel);

        topBar.add(titlePanel, BorderLayout.WEST);

        JButton backButton = new JButton("← Dashboard");
        styleSecondaryButton(backButton);

        backButton.addActionListener(e -> {
            new AdminDashboard(username).setVisible(true);
            dispose();
        });

        topBar.add(backButton, BorderLayout.EAST);

        mainPanel.add(topBar, BorderLayout.NORTH);

        JPanel content = new JPanel(
                new BorderLayout(0, 15)
        );
        content.setBackground(BACKGROUND_COLOR);
        content.setBorder(
                new EmptyBorder(22, 25, 25, 25)
        );

        JPanel toolbar = new JPanel(
                new BorderLayout(12, 0)
        );
        toolbar.setOpaque(false);

        searchField = new JTextField();
        searchField.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search by exam, course, department, year, semester or faculty..."
        );

        searchField.addActionListener(
                e -> searchExams()
        );

        JButton searchButton =
                createPrimaryButton("Search");

        searchButton.addActionListener(
                e -> searchExams()
        );

        JButton clearButton =
                new JButton("Clear");

        styleSecondaryButton(clearButton);

        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadExams();
        });

        JPanel searchButtons = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        8,
                        0
                )
        );
        searchButtons.setOpaque(false);

        searchButtons.add(clearButton);
        searchButtons.add(searchButton);

        toolbar.add(
                searchField,
                BorderLayout.CENTER
        );

        toolbar.add(
                searchButtons,
                BorderLayout.EAST
        );

        content.add(
                toolbar,
                BorderLayout.NORTH
        );

        String[] columns = {
                "ID",
                "Exam Name",
                "Type",
                "Course",
                "Department",
                "Year",
                "Semester",
                "Date",
                "Start",
                "Duration",
                "Total Marks",
                "Deadline",
                "Assigned Faculty",
                "Status"
        };

        tableModel = new DefaultTableModel(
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

        examTable = new JTable(tableModel);
        examTable.setRowHeight(30);
        examTable.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        examTable.getTableHeader().setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        examTable.getTableHeader()
                .setBackground(Color.WHITE);

        examTable.getTableHeader()
                .setForeground(TEXT_COLOR);

        examTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        examTable.setAutoCreateRowSorter(true);

        int[] widths = {
                45,
                190,
                125,
                150,
                120,
                85,
                85,
                95,
                75,
                75,
                85,
                100,
                160,
                90
        };

        for (int i = 0; i < widths.length; i++) {
            examTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }

        JScrollPane tableScroll =
                new JScrollPane(examTable);

        tableScroll.setBorder(
                BorderFactory.createLineBorder(
                        BORDER_COLOR
                )
        );

        content.add(
                tableScroll,
                BorderLayout.CENTER
        );

        JPanel bottom = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        10,
                        0
                )
        );

        bottom.setOpaque(false);

        JButton addButton =
                createPrimaryButton("+ Add Exam");

        JButton editButton =
                new JButton("Edit Exam");

        JButton deleteButton =
                new JButton("Delete Exam");

        JButton manageQuestionsButton =
                new JButton("Manage Questions");

        styleSecondaryButton(editButton);
        styleDangerButton(deleteButton);
        styleSecondaryButton(manageQuestionsButton);

        addButton.addActionListener(
                e -> showExamTypeSelection()
        );

        editButton.addActionListener(
                e -> editSelectedExam()
        );

        deleteButton.addActionListener(
                e -> deleteSelectedExam()
        );

        manageQuestionsButton.addActionListener(
                e -> manageSelectedQuestions()
        );

        bottom.add(addButton);
        bottom.add(editButton);
        bottom.add(manageQuestionsButton);
        bottom.add(deleteButton);

        content.add(
                bottom,
                BorderLayout.SOUTH
        );

        mainPanel.add(
                content,
                BorderLayout.CENTER
        );

        setContentPane(mainPanel);
    }

    private void loadExams() {
        loadExamsWithSearch("");
    }

    private void searchExams() {
        loadExamsWithSearch(
                searchField.getText().trim()
        );
    }

    private void loadExamsWithSearch(
            String search
    ) {

        tableModel.setRowCount(0);

        String sql = """
                SELECT
                    e.exam_id,
                    e.exam_name,
                    e.exam_type,
                    e.course_id,
                    c.course_code,
                    c.course_name,
                    d.department_name,
                    y.year_name,
                    s.semester_name,
                    e.exam_date,
                    e.start_time,
                    e.duration,
                    e.total_marks,
                    e.registration_deadline,
                    e.status,
                    e.assigned_faculty_id,
                    f.name AS faculty_name
                FROM exams e
                JOIN courses c
                    ON e.course_id = c.course_id
                JOIN departments d
                    ON c.department_id = d.department_id
                JOIN semesters s
                    ON c.semester_id = s.semester_id
                JOIN years y
                    ON s.year_id = y.year_id
                LEFT JOIN faculty f
                    ON e.assigned_faculty_id = f.faculty_id
                WHERE
                    ? = ''
                    OR CAST(e.exam_id AS CHAR) LIKE ?
                    OR e.exam_name LIKE ?
                    OR e.exam_type LIKE ?
                    OR c.course_code LIKE ?
                    OR c.course_name LIKE ?
                    OR d.department_name LIKE ?
                    OR y.year_name LIKE ?
                    OR s.semester_name LIKE ?
                    OR f.name LIKE ?
                    OR CAST(e.assigned_faculty_id AS CHAR) LIKE ?
                ORDER BY
                    e.exam_date,
                    e.start_time,
                    e.exam_id
                """;

        String value = "%" + search + "%";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, search);

            for (int i = 2; i <= 11; i++) {
                statement.setString(i, value);
            }

            try (ResultSet rs =
                         statement.executeQuery()) {

                while (rs.next()) {

                    String facultyDisplay = "—";

                    int facultyId =
                            rs.getInt(
                                    "assigned_faculty_id"
                            );

                    if (!rs.wasNull()) {

                        String facultyName =
                                rs.getString(
                                        "faculty_name"
                                );

                        facultyDisplay =
                                "F"
                                        + String.format(
                                        "%03d",
                                        facultyId
                                )
                                        + " - "
                                        + facultyName;
                    }

                    tableModel.addRow(
                            new Object[]{
                                    rs.getInt("exam_id"),
                                    rs.getString("exam_name"),
                                    rs.getString("exam_type"),
                                    rs.getString("course_code")
                                            + " - "
                                            + rs.getString("course_name"),
                                    rs.getString("department_name"),
                                    rs.getString("year_name"),
                                    rs.getString("semester_name"),
                                    rs.getDate("exam_date"),
                                    rs.getTime("start_time"),
                                    rs.getInt("duration")
                                            + " min",
                                    rs.getInt("total_marks"),
                                    rs.getDate(
                                            "registration_deadline"
                                    ),
                                    facultyDisplay,
                                    rs.getString("status")
                            }
                    );
                }
            }

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to load exams.",
                    e
            );
        }
    }

    /*
     * ---------------------------------------------------------
     * EXAM TYPE SELECTION
     * ---------------------------------------------------------
     */

    private void showExamTypeSelection() {

        JDialog dialog = new JDialog(
                this,
                "Create Examination",
                true
        );

        dialog.setSize(520, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel main = new JPanel();

        main.setLayout(
                new BoxLayout(
                        main,
                        BoxLayout.Y_AXIS
                )
        );

        main.setBorder(
                new EmptyBorder(
                        25,
                        30,
                        25,
                        30
                )
        );

        main.setBackground(Color.WHITE);

        JLabel title =
                new JLabel("Create Examination");

        title.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        22
                )
        );

        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        JLabel subtitle =
                new JLabel(
                        "Select the type of examination you want to create."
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

        subtitle.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(title);

        main.add(
                Box.createVerticalStrut(5)
        );

        main.add(subtitle);

        main.add(
                Box.createVerticalStrut(22)
        );

        JButton semesterButton =
                createPrimaryButton(
                        "Semester Examination"
                );

        semesterButton.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        semesterButton.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        42
                )
        );

        JButton midTermButton =
                new JButton(
                        "Mid-Term Examination"
                );

        styleSecondaryButton(midTermButton);

        midTermButton.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        midTermButton.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        42
                )
        );

        JLabel semesterDescription =
                new JLabel(
                        "Physical examination with seating and attendance."
                );

        styleDescriptionLabel(
                semesterDescription
        );

        JLabel midTermDescription =
                new JLabel(
                        "Online examination with questions and automatic evaluation."
                );

        styleDescriptionLabel(
                midTermDescription
        );

        semesterButton.addActionListener(e -> {

            dialog.dispose();

            showExamDialog(
                    -1,
                    SEMESTER_EXAMINATION
            );
        });

        midTermButton.addActionListener(e -> {

            dialog.dispose();

            showMidTermExamDialog(-1);
        });

        main.add(semesterButton);

        main.add(
                Box.createVerticalStrut(5)
        );

        main.add(semesterDescription);

        main.add(
                Box.createVerticalStrut(16)
        );

        main.add(midTermButton);

        main.add(
                Box.createVerticalStrut(5)
        );

        main.add(midTermDescription);

        main.add(
                Box.createVerticalStrut(22)
        );

        JButton cancel =
                new JButton("Cancel");

        styleSecondaryButton(cancel);

        cancel.setAlignmentX(
                Component.RIGHT_ALIGNMENT
        );

        cancel.addActionListener(
                e -> dialog.dispose()
        );

        main.add(cancel);

        dialog.setContentPane(main);
        dialog.setVisible(true);
    }

    private void styleDescriptionLabel(
            JLabel label
    ) {

        label.setFont(
                new Font(
                        "SansSerif",
                        Font.ITALIC,
                        11
                )
        );

        label.setForeground(
                SECONDARY_TEXT
        );

        label.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );
    }

    /*
     * ---------------------------------------------------------
     * SEMESTER EXAM CREATION / EDITING
     * ---------------------------------------------------------
     */

    private void showExamDialog(
            int examId,
            String examType
    ) {

        boolean editing =
                examId != -1;

        ExamData existing =
                editing
                        ? getExamData(examId)
                        : null;

        if (editing && existing == null) {
            return;
        }

        if (editing
                && !isSemesterExamination(
                existing.examType
        )) {

            showMidTermExamDialog(examId);
            return;
        }

        JDialog dialog = new JDialog(
                this,
                editing
                        ? "Edit Semester Examination"
                        : "Add Semester Examination",
                true
        );

        dialog.setSize(650, 720);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel main = createDialogPanel();

        JTextField examNameField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.examName
                );

        JComboBox<CourseItem> courseCombo =
                new JComboBox<>();

        JTextField examDateField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.examDate.toString()
                );

        JTextField startTimeField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.startTime.format(
                                TIME_FORMAT
                        )
                );

        JTextField durationField =
                new JTextField(
                        existing == null
                                ? "180"
                                : String.valueOf(
                                existing.duration
                        )
                );

        /*
         * Semester Examination is always 80 marks.
         */
        JTextField totalMarksField =
                new JTextField(
                        String.valueOf(
                                SEMESTER_EXAMINATION_TOTAL_MARKS
                        )
                );

        /*
         * The total marks are fixed at 80.
         */
        totalMarksField.setEditable(false);

        totalMarksField.setToolTipText(
                "Semester Examination is fixed at 80 marks."
        );

        JTextField deadlineField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.registrationDeadline
                                .toString()
                );

        JComboBox<String> statusCombo =
                new JComboBox<>(
                        new String[]{
                                "UPCOMING",
                                "ONGOING",
                                "COMPLETED",
                                "CANCELLED"
                        }
                );

        JComboBox<FacultyItem> facultyCombo =
                new JComboBox<>();

        loadCourses(courseCombo);
        loadFaculty(facultyCombo);

        if (existing != null) {

            selectCourse(
                    courseCombo,
                    existing.courseId
            );

            statusCombo.setSelectedItem(
                    existing.status
            );

            if (existing.assignedFacultyId != null) {

                selectFaculty(
                        facultyCombo,
                        existing.assignedFacultyId
                );
            }
        }

        addField(
                main,
                "Exam Name",
                examNameField
        );

        JLabel typeLabel =
                new JLabel("Exam Type");

        styleFieldLabel(typeLabel);

        JLabel typeValue =
                new JLabel(
                        SEMESTER_EXAMINATION
                );

        typeValue.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        typeValue.setForeground(
                TEXT_COLOR
        );

        typeValue.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(typeLabel);
        main.add(Box.createVerticalStrut(5));
        main.add(typeValue);
        main.add(Box.createVerticalStrut(11));

        addField(
                main,
                "Assigned Faculty",
                facultyCombo
        );

        JLabel facultyHint =
                new JLabel(
                        "Required for Semester Examination. One faculty member can be assigned to one Semester Examination."
                );

        facultyHint.setFont(
                new Font(
                        "SansSerif",
                        Font.ITALIC,
                        11
                )
        );

        facultyHint.setForeground(
                SECONDARY_TEXT
        );

        facultyHint.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(facultyHint);

        main.add(
                Box.createVerticalStrut(11)
        );

        addField(
                main,
                "Course",
                courseCombo
        );

        JLabel contextLabel =
                new JLabel(
                        "Department / Year / Semester are derived from the selected course."
                );

        contextLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.ITALIC,
                        11
                )
        );

        contextLabel.setForeground(
                SECONDARY_TEXT
        );

        contextLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(contextLabel);

        main.add(
                Box.createVerticalStrut(12)
        );

        addField(
                main,
                "Exam Date (YYYY-MM-DD)",
                examDateField
        );

        addField(
                main,
                "Start Time (HH:MM)",
                startTimeField
        );

        addField(
                main,
                "Duration (minutes)",
                durationField
        );

        addField(
                main,
                "Total Marks",
                totalMarksField
        );

        JLabel marksHint =
                new JLabel(
                        "Semester Examination total marks are fixed at 80."
                );

        marksHint.setFont(
                new Font(
                        "SansSerif",
                        Font.ITALIC,
                        11
                )
        );

        marksHint.setForeground(
                SECONDARY_TEXT
        );

        marksHint.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(marksHint);

        main.add(
                Box.createVerticalStrut(11)
        );

        addField(
                main,
                "Registration Deadline (YYYY-MM-DD)",
                deadlineField
        );

        addField(
                main,
                "Status",
                statusCombo
        );

        addDialogButtons(
                main,
                dialog,
                editing
                        ? "Save Changes"
                        : "Add Exam",
                () -> {

                    String name =
                            examNameField.getText()
                                    .trim();

                    CourseItem course =
                            (CourseItem)
                                    courseCombo
                                            .getSelectedItem();

                    String examDateText =
                            examDateField.getText()
                                    .trim();

                    String timeText =
                            startTimeField.getText()
                                    .trim();

                    String durationText =
                            durationField.getText()
                                    .trim();

                    String deadlineText =
                            deadlineField.getText()
                                    .trim();

                    String status =
                            String.valueOf(
                                    statusCombo
                                            .getSelectedItem()
                            );

                    if (name.isEmpty()) {

                        showError(
                                dialog,
                                "Exam name is required."
                        );

                        return;
                    }

                    if (course == null) {

                        showError(
                                dialog,
                                "Please select a course."
                        );

                        return;
                    }

                    FacultyItem selectedFaculty =
                            (FacultyItem)
                                    facultyCombo
                                            .getSelectedItem();

                    if (selectedFaculty == null) {

                        showError(
                                dialog,
                                "Please select a faculty member for the Semester Examination."
                        );

                        return;
                    }

                    if (isFacultyAlreadyAssigned(
                            selectedFaculty.facultyId,
                            editing
                                    ? examId
                                    : -1
                    )) {

                        showError(
                                dialog,
                                "Faculty already assigned to an exam.\n\n"
                                        + selectedFaculty
                                        .getDisplayName()
                                        + "\n\n"
                                        + "Please select another faculty member."
                        );

                        return;
                    }

                    LocalDate examDate;
                    LocalTime startTime;
                    LocalDate deadline;

                    int duration;

                    try {

                        examDate =
                                LocalDate.parse(
                                        examDateText,
                                        DATE_FORMAT
                                );

                    } catch (DateTimeParseException ex) {

                        showError(
                                dialog,
                                "Exam date must be in YYYY-MM-DD format."
                        );

                        return;
                    }

                    try {

                        startTime =
                                LocalTime.parse(
                                        timeText,
                                        TIME_FORMAT
                                );

                    } catch (DateTimeParseException ex) {

                        showError(
                                dialog,
                                "Start time must be in HH:MM format."
                        );

                        return;
                    }

                    try {

                        deadline =
                                LocalDate.parse(
                                        deadlineText,
                                        DATE_FORMAT
                                );

                    } catch (DateTimeParseException ex) {

                        showError(
                                dialog,
                                "Registration deadline must be in YYYY-MM-DD format."
                        );

                        return;
                    }

                    try {

                        duration =
                                Integer.parseInt(
                                        durationText
                                );

                    } catch (NumberFormatException ex) {

                        showError(
                                dialog,
                                "Duration must be a valid number."
                        );

                        return;
                    }

                    if (duration <= 0) {

                        showError(
                                dialog,
                                "Duration must be greater than 0 minutes."
                        );

                        return;
                    }

                    /*
                     * Semester Examination marks are fixed at 80.
                     */
                    int totalMarks =
                            SEMESTER_EXAMINATION_TOTAL_MARKS;

                    if (deadline.isAfter(examDate)) {

                        showError(
                                dialog,
                                "Registration deadline cannot be after the exam date."
                        );

                        return;
                    }

                    boolean success;

                    if (editing) {

                        success =
                                updateExam(
                                        examId,
                                        name,
                                        SEMESTER_EXAMINATION,
                                        course.id,
                                        examDate,
                                        startTime,
                                        duration,
                                        totalMarks,
                                        deadline,
                                        status,
                                        selectedFaculty.facultyId
                                );

                    } else {

                        success =
                                addExam(
                                        name,
                                        SEMESTER_EXAMINATION,
                                        course.id,
                                        examDate,
                                        startTime,
                                        duration,
                                        totalMarks,
                                        deadline,
                                        status,
                                        selectedFaculty.facultyId
                                );
                    }

                    if (success) {

                        JOptionPane.showMessageDialog(
                                dialog,
                                editing
                                        ? "Semester Examination updated successfully.\n\n"
                                        + "Total Marks: 80"
                                        : "Semester Examination added successfully.\n\n"
                                        + "Total Marks: 80",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        dialog.dispose();

                        loadExams();
                    }
                }
        );

        dialog.setContentPane(main);
        dialog.setVisible(true);
    }

    /*
     * ---------------------------------------------------------
     * MID-TERM EXAM CREATION / EDITING
     * ---------------------------------------------------------
     */

    private void showMidTermExamDialog(
            int examId
    ) {

        boolean editing =
                examId != -1;

        ExamData existing =
                editing
                        ? getExamData(examId)
                        : null;

        if (editing && existing == null) {
            return;
        }

        if (editing
                && !isMidTermExamination(
                existing.examType
        )) {

            showExamDialog(
                    examId,
                    SEMESTER_EXAMINATION
            );

            return;
        }

        JDialog dialog = new JDialog(
                this,
                editing
                        ? "Edit Mid-Term Examination"
                        : "Add Mid-Term Examination",
                true
        );

        dialog.setSize(650, 720);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel main = createDialogPanel();

        JTextField examNameField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.examName
                );

        JComboBox<CourseItem> courseCombo =
                new JComboBox<>();

        JTextField examDateField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.examDate.toString()
                );

        JTextField startTimeField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.startTime.format(
                                TIME_FORMAT
                        )
                );

        JTextField durationField =
                new JTextField(
                        existing == null
                                ? "60"
                                : String.valueOf(
                                existing.duration
                        )
                );

        JTextField questionCountField =
                new JTextField();

        if (existing != null) {

            int questionCount =
                    existing.totalMarks
                            / MID_TERM_MARKS_PER_QUESTION;

            questionCountField.setText(
                    String.valueOf(questionCount)
            );

        } else {

            questionCountField.setText("10");
        }

        JTextField deadlineField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.registrationDeadline
                                .toString()
                );

        JComboBox<String> statusCombo =
                new JComboBox<>(
                        new String[]{
                                "UPCOMING",
                                "ONGOING",
                                "COMPLETED",
                                "CANCELLED"
                        }
                );

        loadCourses(courseCombo);

        if (existing != null) {

            selectCourse(
                    courseCombo,
                    existing.courseId
            );

            statusCombo.setSelectedItem(
                    existing.status
            );
        }

        addField(
                main,
                "Exam Name",
                examNameField
        );

        JLabel typeLabel =
                new JLabel("Exam Type");

        styleFieldLabel(typeLabel);

        JLabel typeValue =
                new JLabel(
                        MID_TERM_EXAMINATION
                );

        typeValue.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        typeValue.setForeground(
                TEXT_COLOR
        );

        typeValue.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(typeLabel);
        main.add(Box.createVerticalStrut(5));
        main.add(typeValue);
        main.add(Box.createVerticalStrut(11));

        addField(
                main,
                "Course",
                courseCombo
        );

        JLabel contextLabel =
                new JLabel(
                        "Department / Year / Semester are derived from the selected course."
                );

        contextLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.ITALIC,
                        11
                )
        );

        contextLabel.setForeground(
                SECONDARY_TEXT
        );

        contextLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(contextLabel);

        main.add(
                Box.createVerticalStrut(12)
        );

        addField(
                main,
                "Exam Date (YYYY-MM-DD)",
                examDateField
        );

        addField(
                main,
                "Start Time (HH:MM)",
                startTimeField
        );

        addField(
                main,
                "Duration (minutes)",
                durationField
        );

        addField(
                main,
                "Number of Questions",
                questionCountField
        );

        JLabel marksInfo =
                new JLabel(
                        "Each question carries 2 marks. Total marks = Number of Questions × 2."
                );

        marksInfo.setFont(
                new Font(
                        "SansSerif",
                        Font.ITALIC,
                        11
                )
        );

        marksInfo.setForeground(
                SECONDARY_TEXT
        );

        marksInfo.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(marksInfo);

        main.add(
                Box.createVerticalStrut(11)
        );

        addField(
                main,
                "Registration Deadline (YYYY-MM-DD)",
                deadlineField
        );

        addField(
                main,
                "Status",
                statusCombo
        );

        addDialogButtons(
                main,
                dialog,
                editing
                        ? "Save Changes"
                        : "Create Mid-Term",
                () -> {

                    String name =
                            examNameField.getText()
                                    .trim();

                    CourseItem course =
                            (CourseItem)
                                    courseCombo
                                            .getSelectedItem();

                    String examDateText =
                            examDateField.getText()
                                    .trim();

                    String timeText =
                            startTimeField.getText()
                                    .trim();

                    String durationText =
                            durationField.getText()
                                    .trim();

                    String questionCountText =
                            questionCountField.getText()
                                    .trim();

                    String deadlineText =
                            deadlineField.getText()
                                    .trim();

                    String status =
                            String.valueOf(
                                    statusCombo
                                            .getSelectedItem()
                            );

                    if (name.isEmpty()) {

                        showError(
                                dialog,
                                "Exam name is required."
                        );

                        return;
                    }

                    if (course == null) {

                        showError(
                                dialog,
                                "Please select a course."
                        );

                        return;
                    }

                    LocalDate examDate;
                    LocalTime startTime;
                    LocalDate deadline;

                    int duration;
                    int questionCount;

                    try {

                        examDate =
                                LocalDate.parse(
                                        examDateText,
                                        DATE_FORMAT
                                );

                    } catch (DateTimeParseException ex) {

                        showError(
                                dialog,
                                "Exam date must be in YYYY-MM-DD format."
                        );

                        return;
                    }

                    try {

                        startTime =
                                LocalTime.parse(
                                        timeText,
                                        TIME_FORMAT
                                );

                    } catch (DateTimeParseException ex) {

                        showError(
                                dialog,
                                "Start time must be in HH:MM format."
                        );

                        return;
                    }

                    try {

                        deadline =
                                LocalDate.parse(
                                        deadlineText,
                                        DATE_FORMAT
                                );

                    } catch (DateTimeParseException ex) {

                        showError(
                                dialog,
                                "Registration deadline must be in YYYY-MM-DD format."
                        );

                        return;
                    }

                    try {

                        duration =
                                Integer.parseInt(
                                        durationText
                                );

                        questionCount =
                                Integer.parseInt(
                                        questionCountText
                                );

                    } catch (NumberFormatException ex) {

                        showError(
                                dialog,
                                "Duration and number of questions must be valid numbers."
                        );

                        return;
                    }

                    if (duration <= 0) {

                        showError(
                                dialog,
                                "Duration must be greater than 0 minutes."
                        );

                        return;
                    }

                    if (questionCount <= 0) {

                        showError(
                                dialog,
                                "Number of questions must be greater than 0."
                        );

                        return;
                    }

                    if (questionCount > 100) {

                        showError(
                                dialog,
                                "Number of questions cannot be greater than 100."
                        );

                        return;
                    }

                    if (deadline.isAfter(examDate)) {

                        showError(
                                dialog,
                                "Registration deadline cannot be after the exam date."
                        );

                        return;
                    }

                    int totalMarks =
                            questionCount
                                    * MID_TERM_MARKS_PER_QUESTION;

                    boolean success;

                    if (editing) {

                        success =
                                updateExam(
                                        examId,
                                        name,
                                        MID_TERM_EXAMINATION,
                                        course.id,
                                        examDate,
                                        startTime,
                                        duration,
                                        totalMarks,
                                        deadline,
                                        status,
                                        null
                                );

                    } else {

                        success =
                                addExam(
                                        name,
                                        MID_TERM_EXAMINATION,
                                        course.id,
                                        examDate,
                                        startTime,
                                        duration,
                                        totalMarks,
                                        deadline,
                                        status,
                                        null
                                );
                    }

                    if (success) {

                        JOptionPane.showMessageDialog(
                                dialog,
                                editing
                                        ? "Mid-Term Examination updated successfully."
                                        : "Mid-Term Examination created successfully.\n\n"
                                        + "Total Marks: "
                                        + totalMarks,
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        dialog.dispose();

                        loadExams();
                    }
                }
        );

        dialog.setContentPane(main);
        dialog.setVisible(true);
    }

    /*
     * ---------------------------------------------------------
     * MANAGE QUESTIONS
     * ---------------------------------------------------------
     */

    private void manageSelectedQuestions() {

        int row =
                examTable.getSelectedRow();

        if (row == -1) {

            showError(
                    this,
                    "Please select an exam first."
            );

            return;
        }

        int modelRow =
                examTable.convertRowIndexToModel(
                        row
                );

        int examId =
                (Integer) tableModel.getValueAt(
                        modelRow,
                        0
                );

        String examType =
                String.valueOf(
                        tableModel.getValueAt(
                                modelRow,
                                2
                        )
                );

        if (!isMidTermExamination(examType)) {

            showError(
                    this,
                    "Questions can only be managed for a Mid-Term Examination."
            );

            return;
        }

        ExamData exam =
                getExamData(examId);

        if (exam == null) {
            return;
        }

        try {

            Class<?> questionFrameClass =
                    Class.forName(
                            "com.examoraa.ui.AdminManageQuestionsFrame"
                    );

            java.lang.reflect.Constructor<?> constructor =
                    questionFrameClass.getConstructor(
                            String.class,
                            int.class,
                            String.class,
                            int.class
                    );

            JFrame frame =
                    (JFrame) constructor.newInstance(
                            username,
                            exam.id,
                            exam.examName,
                            exam.totalMarks
                    );

            frame.setVisible(true);
            dispose();

        } catch (ClassNotFoundException e) {

            showError(
                    this,
                    "AdminManageQuestionsFrame has not been created yet."
            );

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open question management.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /*
     * ---------------------------------------------------------
     * DATABASE OPERATIONS
     * ---------------------------------------------------------
     */

    private void loadCourses(
            JComboBox<CourseItem> combo
    ) {

        combo.removeAllItems();

        String sql = """
                SELECT
                    c.course_id,
                    c.course_code,
                    c.course_name,
                    d.department_name,
                    y.year_name,
                    s.semester_name
                FROM courses c
                JOIN departments d
                    ON c.department_id = d.department_id
                JOIN semesters s
                    ON c.semester_id = s.semester_id
                JOIN years y
                    ON s.year_id = y.year_id
                ORDER BY
                    d.department_name,
                    s.semester_id,
                    c.course_code
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet rs =
                        statement.executeQuery()
        ) {

            while (rs.next()) {

                combo.addItem(
                        new CourseItem(
                                rs.getInt("course_id"),
                                rs.getString("course_code"),
                                rs.getString("course_name"),
                                rs.getString("department_name"),
                                rs.getString("year_name"),
                                rs.getString("semester_name")
                        )
                );
            }

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to load courses.",
                    e
            );
        }
    }

    private void loadFaculty(
            JComboBox<FacultyItem> combo
    ) {

        combo.removeAllItems();

        String sql = """
                SELECT
                    faculty_id,
                    name
                FROM faculty
                ORDER BY name
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet rs =
                        statement.executeQuery()
        ) {

            while (rs.next()) {

                combo.addItem(
                        new FacultyItem(
                                rs.getInt("faculty_id"),
                                rs.getString("name")
                        )
                );
            }

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to load faculty members.",
                    e
            );
        }
    }

    private void selectCourse(
            JComboBox<CourseItem> combo,
            int courseId
    ) {

        for (int i = 0;
             i < combo.getItemCount();
             i++) {

            CourseItem item =
                    combo.getItemAt(i);

            if (item.id == courseId) {

                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectFaculty(
            JComboBox<FacultyItem> combo,
            int facultyId
    ) {

        for (int i = 0;
             i < combo.getItemCount();
             i++) {

            FacultyItem item =
                    combo.getItemAt(i);

            if (item.facultyId == facultyId) {

                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private boolean isFacultyAlreadyAssigned(
            int facultyId,
            int currentExamId
    ) {

        String sql = """
                SELECT COUNT(*)
                FROM exams
                WHERE assigned_faculty_id = ?
                  AND exam_type = 'Semester Examination'
                  AND exam_id <> ?
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    facultyId
            );

            statement.setInt(
                    2,
                    currentExamId
            );

            try (ResultSet rs =
                         statement.executeQuery()) {

                if (rs.next()) {

                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to check faculty assignment.",
                    e
            );

            return true;
        }

        return false;
    }

    private boolean addExam(
            String name,
            String type,
            int courseId,
            LocalDate date,
            LocalTime time,
            int duration,
            int totalMarks,
            LocalDate deadline,
            String status,
            Integer assignedFacultyId
    ) {

        String sql = """
                INSERT INTO exams
                    (
                        exam_name,
                        exam_type,
                        course_id,
                        assigned_faculty_id,
                        exam_date,
                        start_time,
                        duration,
                        total_marks,
                        registration_deadline,
                        status
                    )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, name);
            statement.setString(2, type);
            statement.setInt(3, courseId);

            if (assignedFacultyId == null) {

                statement.setNull(
                        4,
                        Types.INTEGER
                );

            } else {

                statement.setInt(
                        4,
                        assignedFacultyId
                );
            }

            statement.setDate(
                    5,
                    Date.valueOf(date)
            );

            statement.setTime(
                    6,
                    Time.valueOf(time)
            );

            statement.setInt(
                    7,
                    duration
            );

            statement.setInt(
                    8,
                    totalMarks
            );

            statement.setDate(
                    9,
                    Date.valueOf(deadline)
            );

            statement.setString(
                    10,
                    status
            );

            statement.executeUpdate();

            return true;

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to add exam.",
                    e
            );

            return false;
        }
    }

    private boolean updateExam(
            int examId,
            String name,
            String type,
            int courseId,
            LocalDate date,
            LocalTime time,
            int duration,
            int totalMarks,
            LocalDate deadline,
            String status,
            Integer assignedFacultyId
    ) {

        String sql = """
                UPDATE exams
                SET
                    exam_name = ?,
                    exam_type = ?,
                    course_id = ?,
                    assigned_faculty_id = ?,
                    exam_date = ?,
                    start_time = ?,
                    duration = ?,
                    total_marks = ?,
                    registration_deadline = ?,
                    status = ?
                WHERE exam_id = ?
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, name);
            statement.setString(2, type);
            statement.setInt(3, courseId);

            if (assignedFacultyId == null) {

                statement.setNull(
                        4,
                        Types.INTEGER
                );

            } else {

                statement.setInt(
                        4,
                        assignedFacultyId
                );
            }

            statement.setDate(
                    5,
                    Date.valueOf(date)
            );

            statement.setTime(
                    6,
                    Time.valueOf(time)
            );

            statement.setInt(
                    7,
                    duration
            );

            statement.setInt(
                    8,
                    totalMarks
            );

            statement.setDate(
                    9,
                    Date.valueOf(deadline)
            );

            statement.setString(
                    10,
                    status
            );

            statement.setInt(
                    11,
                    examId
            );

            statement.executeUpdate();

            return true;

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to update exam.",
                    e
            );

            return false;
        }
    }

    private ExamData getExamData(
            int examId
    ) {

        String sql = """
                SELECT
                    exam_id,
                    exam_name,
                    exam_type,
                    course_id,
                    exam_date,
                    start_time,
                    duration,
                    total_marks,
                    registration_deadline,
                    status,
                    assigned_faculty_id
                FROM exams
                WHERE exam_id = ?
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

            try (ResultSet rs =
                         statement.executeQuery()) {

                if (rs.next()) {

                    int facultyId =
                            rs.getInt(
                                    "assigned_faculty_id"
                            );

                    Integer assignedFacultyId =
                            rs.wasNull()
                                    ? null
                                    : facultyId;

                    return new ExamData(
                            rs.getInt("exam_id"),
                            rs.getString("exam_name"),
                            rs.getString("exam_type"),
                            rs.getInt("course_id"),
                            rs.getDate(
                                    "exam_date"
                            ).toLocalDate(),
                            rs.getTime(
                                    "start_time"
                            ).toLocalTime(),
                            rs.getInt("duration"),
                            rs.getInt("total_marks"),
                            rs.getDate(
                                    "registration_deadline"
                            ).toLocalDate(),
                            rs.getString("status"),
                            assignedFacultyId
                    );
                }
            }

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to load exam details.",
                    e
            );
        }

        return null;
    }

    /*
     * ---------------------------------------------------------
     * EDIT / DELETE
     * ---------------------------------------------------------
     */

    private void editSelectedExam() {

        int row =
                examTable.getSelectedRow();

        if (row == -1) {

            showError(
                    this,
                    "Please select an exam to edit."
            );

            return;
        }

        int modelRow =
                examTable.convertRowIndexToModel(
                        row
                );

        int examId =
                (Integer) tableModel.getValueAt(
                        modelRow,
                        0
                );

        String examType =
                String.valueOf(
                        tableModel.getValueAt(
                                modelRow,
                                2
                        )
                );

        if (isMidTermExamination(examType)) {

            showMidTermExamDialog(examId);

        } else {

            showExamDialog(
                    examId,
                    SEMESTER_EXAMINATION
            );
        }
    }

    /*
     * ---------------------------------------------------------
     * UPDATED DELETE LOGIC
     * ---------------------------------------------------------
     *
     * If the exam has no related records:
     *      -> normal delete
     *
     * If the exam has related records:
     *      -> show warning
     *      -> allow admin to permanently delete the exam
     *         together with its exam-specific records
     *
     * All dependent records are deleted inside one transaction.
     *
     * ---------------------------------------------------------
     */

    private void deleteSelectedExam() {

        int row =
                examTable.getSelectedRow();

        if (row == -1) {

            showError(
                    this,
                    "Please select an exam to delete."
            );

            return;
        }

        int modelRow =
                examTable.convertRowIndexToModel(
                        row
                );

        int examId =
                (Integer) tableModel.getValueAt(
                        modelRow,
                        0
                );

        String examName =
                String.valueOf(
                        tableModel.getValueAt(
                                modelRow,
                                1
                        )
                );

        ExamDependencyInfo dependencies =
                getExamDependencyInfo(examId);

        if (dependencies == null) {
            return;
        }

        if (dependencies.hasAnyRecords()) {

            int choice =
                    JOptionPane.showConfirmDialog(
                            this,
                            "This exam already has related records.\n\n"
                                    + "Exam: "
                                    + examName
                                    + "\n\n"
                                    + "Existing records:\n"
                                    + "• Registrations: "
                                    + dependencies.registrations
                                    + "\n"
                                    + "• Exam Attendance: "
                                    + dependencies.attendance
                                    + "\n"
                                    + "• Results: "
                                    + dependencies.results
                                    + "\n"
                                    + "• Seating Arrangements: "
                                    + dependencies.seating
                                    + "\n"
                                    + "• Exam Questions: "
                                    + dependencies.questions
                                    + "\n"
                                    + "• Online Attempts: "
                                    + dependencies.attempts
                                    + "\n\n"
                                    + "Deleting this exam will permanently delete "
                                    + "these exam-specific records as well.\n\n"
                                    + "This cannot be undone.\n\n"
                                    + "Do you want to continue?",
                            "Delete Exam and Related Data",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

            if (choice != JOptionPane.YES_OPTION) {
                return;
            }

            deleteExamAndRelatedRecords(
                    examId,
                    examName
            );

            return;
        }

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete exam:\n\n"
                                + examName
                                + "?",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        deleteExamOnly(
                examId,
                examName
        );
    }

    /*
     * ---------------------------------------------------------
     * CHECK EXAM DEPENDENCIES
     * ---------------------------------------------------------
     */

    private ExamDependencyInfo getExamDependencyInfo(
            int examId
    ) {

        String sql = """
                SELECT
                    (SELECT COUNT(*)
                     FROM exam_registrations
                     WHERE exam_id = ?) AS registrations_count,

                    (SELECT COUNT(*)
                     FROM exam_attendance
                     WHERE exam_id = ?) AS attendance_count,

                    (SELECT COUNT(*)
                     FROM results
                     WHERE exam_id = ?) AS results_count,

                    (SELECT COUNT(*)
                     FROM seating_arrangements
                     WHERE exam_id = ?) AS seating_count,

                    (SELECT COUNT(*)
                     FROM exam_questions
                     WHERE exam_id = ?) AS questions_count,

                    (SELECT COUNT(*)
                     FROM exam_attempts
                     WHERE exam_id = ?) AS attempts_count
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            for (int i = 1; i <= 6; i++) {

                statement.setInt(
                        i,
                        examId
                );
            }

            try (ResultSet rs =
                         statement.executeQuery()) {

                if (rs.next()) {

                    return new ExamDependencyInfo(
                            rs.getInt(
                                    "registrations_count"
                            ),
                            rs.getInt(
                                    "attendance_count"
                            ),
                            rs.getInt(
                                    "results_count"
                            ),
                            rs.getInt(
                                    "seating_count"
                            ),
                            rs.getInt(
                                    "questions_count"
                            ),
                            rs.getInt(
                                    "attempts_count"
                            )
                    );
                }
            }

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to check exam dependencies.",
                    e
            );

            return null;
        }

        return null;
    }

    /*
     * ---------------------------------------------------------
     * DELETE UNUSED EXAM
     * ---------------------------------------------------------
     */

    private void deleteExamOnly(
            int examId,
            String examName
    ) {

        String sql =
                "DELETE FROM exams WHERE exam_id = ?";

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

            int affected =
                    statement.executeUpdate();

            if (affected == 0) {

                showError(
                        this,
                        "The exam could not be found."
                );

                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Exam deleted successfully.\n\n"
                            + examName,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadExams();

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to delete exam.",
                    e
            );
        }
    }

    /*
     * ---------------------------------------------------------
     * DELETE EXAM + ALL EXAM-SPECIFIC RECORDS
     * ---------------------------------------------------------
     *
     * Important:
     *
     * This uses one transaction.
     *
     * If any DELETE fails:
     *
     *      -> rollback
     *      -> original data remains
     *
     * If every DELETE succeeds:
     *
     *      -> commit
     *
     * Deletion order:
     *
     * 1. exam_answers
     * 2. exam_attempts
     * 3. exam_attendance
     * 4. results
     * 5. seating_arrangements
     * 6. exam_registrations
     * 7. exam_questions
     * 8. exams
     *
     * ---------------------------------------------------------
     */

    private void deleteExamAndRelatedRecords(
            int examId,
            String examName
    ) {

        Connection connection = null;

        try {

            connection =
                    DBConnection.getConnection();

            connection.setAutoCommit(false);

            /*
             * -------------------------------------------------
             * 1. Delete online exam answers
             * -------------------------------------------------
             */

            String deleteAnswersSql = """
                    DELETE ea
                    FROM exam_answers ea
                    JOIN exam_attempts a
                        ON ea.attempt_id = a.attempt_id
                    WHERE a.exam_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteAnswersSql
                            )
            ) {

                statement.setInt(
                        1,
                        examId
                );

                statement.executeUpdate();
            }

            /*
             * -------------------------------------------------
             * 2. Delete online exam attempts
             * -------------------------------------------------
             */

            String deleteAttemptsSql = """
                    DELETE FROM exam_attempts
                    WHERE exam_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteAttemptsSql
                            )
            ) {

                statement.setInt(
                        1,
                        examId
                );

                statement.executeUpdate();
            }

            /*
             * -------------------------------------------------
             * 3. Delete exam attendance
             * -------------------------------------------------
             */

            String deleteAttendanceSql = """
                    DELETE FROM exam_attendance
                    WHERE exam_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteAttendanceSql
                            )
            ) {

                statement.setInt(
                        1,
                        examId
                );

                statement.executeUpdate();
            }

            /*
             * -------------------------------------------------
             * 4. Delete results
             * -------------------------------------------------
             */

            String deleteResultsSql = """
                    DELETE FROM results
                    WHERE exam_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteResultsSql
                            )
            ) {

                statement.setInt(
                        1,
                        examId
                );

                statement.executeUpdate();
            }

            /*
             * -------------------------------------------------
             * 5. Delete seating arrangements
             * -------------------------------------------------
             */

            String deleteSeatingSql = """
                    DELETE FROM seating_arrangements
                    WHERE exam_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteSeatingSql
                            )
            ) {

                statement.setInt(
                        1,
                        examId
                );

                statement.executeUpdate();
            }

            /*
             * -------------------------------------------------
             * 6. Delete exam registrations
             * -------------------------------------------------
             */

            String deleteRegistrationsSql = """
                    DELETE FROM exam_registrations
                    WHERE exam_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteRegistrationsSql
                            )
            ) {

                statement.setInt(
                        1,
                        examId
                );

                statement.executeUpdate();
            }

            /*
             * -------------------------------------------------
             * 7. Delete Mid-Term questions
             * -------------------------------------------------
             */

            String deleteQuestionsSql = """
                    DELETE FROM exam_questions
                    WHERE exam_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteQuestionsSql
                            )
            ) {

                statement.setInt(
                        1,
                        examId
                );

                statement.executeUpdate();
            }

            /*
             * -------------------------------------------------
             * 8. Finally delete the exam itself
             * -------------------------------------------------
             */

            String deleteExamSql = """
                    DELETE FROM exams
                    WHERE exam_id = ?
                    """;

            int affected;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteExamSql
                            )
            ) {

                statement.setInt(
                        1,
                        examId
                );

                affected =
                        statement.executeUpdate();
            }

            if (affected == 0) {

                connection.rollback();

                showError(
                        this,
                        "The exam could not be found."
                );

                return;
            }

            /*
             * -------------------------------------------------
             * Everything succeeded.
             * Commit the transaction.
             * -------------------------------------------------
             */

            connection.commit();

            JOptionPane.showMessageDialog(
                    this,
                    "Exam and all related exam records were deleted successfully.\n\n"
                            + examName,
                    "Exam Deleted",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadExams();

        } catch (SQLException e) {

            /*
             * -------------------------------------------------
             * Something failed.
             * Roll back everything.
             * -------------------------------------------------
             */

            if (connection != null) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            showDatabaseError(
                    "Unable to delete the exam and its related records. "
                            + "No changes were saved.",
                    e
            );

        } finally {

            if (connection != null) {

                try {

                    connection.setAutoCommit(true);
                    connection.close();

                } catch (SQLException closeException) {

                    closeException.printStackTrace();
                }
            }
        }
    }

    /*
     * ---------------------------------------------------------
     * HELPERS
     * ---------------------------------------------------------
     */

    private JPanel createDialogPanel() {

        JPanel main = new JPanel();

        main.setLayout(
                new BoxLayout(
                        main,
                        BoxLayout.Y_AXIS
                )
        );

        main.setBorder(
                new EmptyBorder(
                        22,
                        28,
                        20,
                        28
                )
        );

        main.setBackground(Color.WHITE);

        return main;
    }

    private void addDialogButtons(
            JPanel main,
            JDialog dialog,
            String saveText,
            Runnable saveAction
    ) {

        main.add(
                Box.createVerticalStrut(15)
        );

        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                10,
                                0
                        )
                );

        buttons.setOpaque(false);

        JButton cancel =
                new JButton("Cancel");

        JButton save =
                createPrimaryButton(
                        saveText
                );

        cancel.setFocusPainted(false);

        cancel.addActionListener(
                e -> dialog.dispose()
        );

        save.addActionListener(
                e -> saveAction.run()
        );

        buttons.add(cancel);
        buttons.add(save);

        main.add(buttons);
    }

    private void addField(
            JPanel panel,
            String label,
            JComponent component
    ) {

        JLabel fieldLabel =
                new JLabel(label);

        styleFieldLabel(fieldLabel);

        component.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        34
                )
        );

        component.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        panel.add(fieldLabel);

        panel.add(
                Box.createVerticalStrut(5)
        );

        panel.add(component);

        panel.add(
                Box.createVerticalStrut(11)
        );
    }

    private void styleFieldLabel(
            JLabel label
    ) {

        label.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        label.setForeground(
                TEXT_COLOR
        );

        label.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );
    }

    private boolean isSemesterExamination(
            String examType
    ) {

        return examType != null
                && examType.trim()
                .equalsIgnoreCase(
                        SEMESTER_EXAMINATION
                );
    }

    private boolean isMidTermExamination(
            String examType
    ) {

        return examType != null
                && examType.trim()
                .equalsIgnoreCase(
                        MID_TERM_EXAMINATION
                );
    }

    private JButton createPrimaryButton(
            String text
    ) {

        JButton button =
                new JButton(text);

        button.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        button.setForeground(
                Color.WHITE
        );

        button.setBackground(
                PRIMARY_COLOR
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        return button;
    }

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

    private void styleDangerButton(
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

        button.setForeground(
                new Color(
                        190,
                        45,
                        55
                )
        );

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    private void showError(
            Component parent,
            String message
    ) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Validation",
                JOptionPane.WARNING_MESSAGE
        );
    }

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

    /*
     * ---------------------------------------------------------
     * INNER CLASSES
     * ---------------------------------------------------------
     */

    private static class CourseItem {

        private final int id;
        private final String code;
        private final String name;
        private final String department;
        private final String year;
        private final String semester;

        CourseItem(
                int id,
                String code,
                String name,
                String department,
                String year,
                String semester
        ) {

            this.id = id;
            this.code = code;
            this.name = name;
            this.department = department;
            this.year = year;
            this.semester = semester;
        }

        @Override
        public String toString() {

            return code
                    + " - "
                    + name
                    + "  |  "
                    + department
                    + " | "
                    + year
                    + " | "
                    + semester;
        }
    }

    private static class FacultyItem {

        private final int facultyId;
        private final String name;

        FacultyItem(
                int facultyId,
                String name
        ) {

            this.facultyId = facultyId;
            this.name = name;
        }

        private String getDisplayName() {

            return "F"
                    + String.format(
                    "%03d",
                    facultyId
            )
                    + " - "
                    + name;
        }

        @Override
        public String toString() {
            return getDisplayName();
        }
    }

    private static class ExamData {

        private final int id;
        private final String examName;
        private final String examType;
        private final int courseId;
        private final LocalDate examDate;
        private final LocalTime startTime;
        private final int duration;
        private final int totalMarks;
        private final LocalDate registrationDeadline;
        private final String status;
        private final Integer assignedFacultyId;

        ExamData(
                int id,
                String examName,
                String examType,
                int courseId,
                LocalDate examDate,
                LocalTime startTime,
                int duration,
                int totalMarks,
                LocalDate registrationDeadline,
                String status,
                Integer assignedFacultyId
        ) {

            this.id = id;
            this.examName = examName;
            this.examType = examType;
            this.courseId = courseId;
            this.examDate = examDate;
            this.startTime = startTime;
            this.duration = duration;
            this.totalMarks = totalMarks;
            this.registrationDeadline = registrationDeadline;
            this.status = status;
            this.assignedFacultyId = assignedFacultyId;
        }
    }

    /*
     * ---------------------------------------------------------
     * EXAM DEPENDENCY INFORMATION
     * ---------------------------------------------------------
     */

    private static class ExamDependencyInfo {

        private final int registrations;
        private final int attendance;
        private final int results;
        private final int seating;
        private final int questions;
        private final int attempts;

        ExamDependencyInfo(
                int registrations,
                int attendance,
                int results,
                int seating,
                int questions,
                int attempts
        ) {

            this.registrations = registrations;
            this.attendance = attendance;
            this.results = results;
            this.seating = seating;
            this.questions = questions;
            this.attempts = attempts;
        }

        private boolean hasAnyRecords() {

            return registrations > 0
                    || attendance > 0
                    || results > 0
                    || seating > 0
                    || questions > 0
                    || attempts > 0;
        }
    }

    public static void main(String[] args) {

        try {
            com.formdev.flatlaf.FlatLightLaf.setup();
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(
                () -> new AdminManageExamsFrame(
                        "admin1"
                ).setVisible(true)
        );
    }
}