package com.examoraa.ui;

import com.examoraa.dao.ExamDAO;
import com.examoraa.dao.SeatingArrangementDAO;
import com.examoraa.model.Exam;
import com.examoraa.model.ExamHall;
import com.examoraa.model.Student;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AdminGenerateSeatingFrame extends JFrame {

    private final String username;

    private final ExamDAO examDAO = new ExamDAO();

    private final SeatingArrangementDAO seatingDAO =
            new SeatingArrangementDAO();

    private JComboBox<ExamItem> examComboBox;

    private JLabel examDateLabel;
    private JLabel deadlineLabel;
    private JLabel registrationStatusLabel;
    private JLabel registeredStudentsLabel;
    private JLabel availableSeatsLabel;
    private JLabel currentSeatingLabel;

    private JTable roomTable;

    private DefaultTableModel roomTableModel;

    private JButton generateButton;
    private JButton viewSeatingButton;
    private JButton roomManagementButton;

    private final Color PRIMARY_COLOR =
            new Color(108, 92, 231);

    private final Color TEXT_COLOR =
            new Color(35, 35, 50);

    private final Color SECONDARY_TEXT =
            new Color(110, 110, 125);

    private final Color BACKGROUND_COLOR =
            new Color(248, 248, 252);

    private final Color BORDER_COLOR =
            new Color(230, 230, 238);

    private final Color SUCCESS_COLOR =
            new Color(40, 150, 90);

    private final Color WARNING_COLOR =
            new Color(190, 130, 30);

    private final Color DANGER_COLOR =
            new Color(210, 55, 65);

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public AdminGenerateSeatingFrame(
            String username
    ) {

        this.username = username;

        setTitle(
                "Examorra - Generate Seating"
        );

        setSize(
                1100,
                760
        );

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setResizable(false);

        buildUI();

        loadExams();

        loadRooms();
    }

    // =============================================================
    // BUILD UI
    // =============================================================

    private void buildUI() {

        JPanel mainPanel =
                new JPanel(
                        new BorderLayout()
                );

        mainPanel.setBackground(
                BACKGROUND_COLOR
        );

        // =========================================================
        // TOP BAR
        // =========================================================

        JPanel topBar =
                new JPanel(
                        new BorderLayout()
                );

        topBar.setBackground(
                Color.WHITE
        );

        topBar.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        30,
                        18,
                        30
                )
        );

        JPanel titlePanel =
                new JPanel();

        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS
                )
        );

        titlePanel.setOpaque(false);

        JLabel titleLabel =
                new JLabel(
                        "Generate Seating"
                );

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        24
                )
        );

        titleLabel.setForeground(
                PRIMARY_COLOR
        );

        JLabel subtitleLabel =
                new JLabel(
                        "Automatically assign registered students to examination rooms and seats"
                );

        subtitleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        subtitleLabel.setForeground(
                SECONDARY_TEXT
        );

        titlePanel.add(
                titleLabel
        );

        titlePanel.add(
                Box.createVerticalStrut(
                        4
                )
        );

        titlePanel.add(
                subtitleLabel
        );

        topBar.add(
                titlePanel,
                BorderLayout.WEST
        );

        JButton backButton =
                new JButton(
                        "← Back"
                );

        styleSecondaryButton(
                backButton
        );

        backButton.addActionListener(
                e -> goBack()
        );

        topBar.add(
                backButton,
                BorderLayout.EAST
        );

        mainPanel.add(
                topBar,
                BorderLayout.NORTH
        );

        // =========================================================
        // CONTENT
        // =========================================================

        JPanel contentPanel =
                new JPanel();

        contentPanel.setLayout(
                new BoxLayout(
                        contentPanel,
                        BoxLayout.Y_AXIS
                )
        );

        contentPanel.setBackground(
                BACKGROUND_COLOR
        );

        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25,
                        30,
                        30,
                        30
                )
        );

        // =========================================================
        // EXAM SELECTION
        // =========================================================

        JPanel examCard =
                createCardPanel();

        JLabel examTitle =
                new JLabel(
                        "Select Examination"
                );

        examTitle.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        examTitle.setForeground(
                TEXT_COLOR
        );

        examCard.add(
                examTitle,
                BorderLayout.NORTH
        );

        JPanel examPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                10,
                                15
                        )
                );

        examPanel.setOpaque(false);

        JLabel examLabel =
                new JLabel(
                        "Examination:"
                );

        examLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        examComboBox =
                new JComboBox<>();

        examComboBox.setPreferredSize(
                new Dimension(
                        500,
                        36
                )
        );

        examComboBox.addActionListener(
                e -> loadSelectedExamDetails()
        );

        examPanel.add(
                examLabel
        );

        examPanel.add(
                examComboBox
        );

        examCard.add(
                examPanel,
                BorderLayout.CENTER
        );

        contentPanel.add(
                examCard
        );

        contentPanel.add(
                Box.createVerticalStrut(
                        18
                )
        );

        // =========================================================
        // EXAM INFORMATION
        // =========================================================

        JPanel informationCard =
                createCardPanel();

        JLabel informationTitle =
                new JLabel(
                        "Examination Information"
                );

        informationTitle.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        informationTitle.setForeground(
                TEXT_COLOR
        );

        informationCard.add(
                informationTitle,
                BorderLayout.NORTH
        );

        JPanel informationPanel =
                new JPanel(
                        new GridLayout(
                                2,
                                3,
                                25,
                                15
                        )
                );

        informationPanel.setOpaque(false);

        examDateLabel =
                createValueLabel(
                        "—"
                );

        deadlineLabel =
                createValueLabel(
                        "—"
                );

        registrationStatusLabel =
                createValueLabel(
                        "—"
                );

        registeredStudentsLabel =
                createValueLabel(
                        "—"
                );

        availableSeatsLabel =
                createValueLabel(
                        "—"
                );

        currentSeatingLabel =
                createValueLabel(
                        "—"
                );

        informationPanel.add(
                createInfoItem(
                        "Exam Date",
                        examDateLabel
                )
        );

        informationPanel.add(
                createInfoItem(
                        "Registration Deadline",
                        deadlineLabel
                )
        );

        informationPanel.add(
                createInfoItem(
                        "Registration Status",
                        registrationStatusLabel
                )
        );

        informationPanel.add(
                createInfoItem(
                        "Registered Students",
                        registeredStudentsLabel
                )
        );

        informationPanel.add(
                createInfoItem(
                        "Available Seats",
                        availableSeatsLabel
                )
        );

        informationPanel.add(
                createInfoItem(
                        "Current Seating",
                        currentSeatingLabel
                )
        );

        informationCard.add(
                informationPanel,
                BorderLayout.CENTER
        );

        contentPanel.add(
                informationCard
        );

        contentPanel.add(
                Box.createVerticalStrut(
                        18
                )
        );

        // =========================================================
        // ROOM TABLE
        // =========================================================

        JPanel roomCard =
                createCardPanel();

        JLabel roomTitle =
                new JLabel(
                        "Available Examination Rooms"
                );

        roomTitle.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        roomTitle.setForeground(
                TEXT_COLOR
        );

        roomCard.add(
                roomTitle,
                BorderLayout.NORTH
        );

        roomTableModel =
                new DefaultTableModel(
                        new Object[]{
                                "Room Number",
                                "Floor",
                                "Capacity"
                        },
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

        roomTable =
                new JTable(
                        roomTableModel
                );

        roomTable.setRowHeight(
                30
        );

        roomTable.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        roomTable.getTableHeader()
                .setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                12
                        )
                );

        roomTable.setAutoCreateRowSorter(
                true
        );

        JScrollPane roomScrollPane =
                new JScrollPane(
                        roomTable
                );

        roomScrollPane.setPreferredSize(
                new Dimension(
                        0,
                        150
                )
        );

        roomScrollPane.setBorder(
                BorderFactory.createLineBorder(
                        BORDER_COLOR
                )
        );

        roomCard.add(
                roomScrollPane,
                BorderLayout.CENTER
        );

        contentPanel.add(
                roomCard
        );

        contentPanel.add(
                Box.createVerticalStrut(
                        18
                )
        );

        // =========================================================
        // BUTTONS
        // =========================================================

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                10,
                                0
                        )
                );

        buttonPanel.setBackground(
                BACKGROUND_COLOR
        );

        // ---------------------------------------------------------
        // GENERATE SEATING
        // ---------------------------------------------------------

        generateButton =
                new JButton(
                        "Generate Seating"
                );

        stylePrimaryButton(
                generateButton
        );

        generateButton.addActionListener(
                e -> generateSeating()
        );

        // ---------------------------------------------------------
        // VIEW SEATING
        // ---------------------------------------------------------

        viewSeatingButton =
                new JButton(
                        "View Seating"
                );

        styleSecondaryButton(
                viewSeatingButton
        );

        viewSeatingButton.addActionListener(
                e -> viewSeating()
        );

        // ---------------------------------------------------------
        // ROOM MANAGEMENT
        // ---------------------------------------------------------

        roomManagementButton =
                new JButton(
                        "Room Management"
                );

        styleSecondaryButton(
                roomManagementButton
        );

        roomManagementButton.addActionListener(
                e -> openRoomManagement()
        );

        buttonPanel.add(
                generateButton
        );

        buttonPanel.add(
                viewSeatingButton
        );

        buttonPanel.add(
                roomManagementButton
        );

        contentPanel.add(
                buttonPanel
        );

        // =========================================================
        // SCROLL
        // =========================================================

        JScrollPane scrollPane =
                new JScrollPane(
                        contentPanel
                );

        scrollPane.setBorder(
                null
        );

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(
                        16
                );

        mainPanel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        setContentPane(
                mainPanel
        );
    }

    // =============================================================
    // LOAD EXAMS
    // =============================================================

    private void loadExams() {

        examComboBox.removeAllItems();

        List<Exam> exams =
                examDAO.getAllExams();

        /*
         * Seating arrangements are required only for physical
         * Semester Examinations.
         *
         * Mid-Term Examinations are conducted online and therefore
         * must not appear in this seating generation screen.
         */
        for (Exam exam : exams) {

            if (
                    exam.getExamType() == null
                            || !exam.getExamType()
                            .equalsIgnoreCase(
                                    "Semester Examination"
                            )
            ) {

                continue;
            }

            examComboBox.addItem(
                    new ExamItem(
                            exam
                    )
            );
        }

        if (
                examComboBox.getItemCount()
                        == 0
        ) {

            clearDetails();

            JOptionPane.showMessageDialog(
                    this,
                    "No Semester Examinations are available.",
                    "No Semester Exams",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        examComboBox.setSelectedIndex(
                0
        );
    }

    // =============================================================
    // LOAD ROOMS
    // =============================================================

    private void loadRooms() {

        roomTableModel.setRowCount(
                0
        );

        List<ExamHall> rooms =
                seatingDAO.getAllRooms();

        rooms.sort(
                Comparator.comparingInt(
                        room ->
                                parseRoomNumber(
                                        room.getRoomNumber()
                                )
                )
        );

        for (ExamHall room : rooms) {

            roomTableModel.addRow(
                    new Object[]{
                            room.getRoomNumber(),
                            getFloorName(
                                    room.getRoomNumber()
                            ),
                            room.getCapacity()
                    }
            );
        }

        updateAvailableSeats();
    }

    // =============================================================
    // LOAD SELECTED EXAM
    // =============================================================

    private void loadSelectedExamDetails() {

        ExamItem selectedItem =
                (ExamItem)
                        examComboBox.getSelectedItem();

        if (selectedItem == null) {

            clearDetails();

            return;
        }

        Exam exam =
                selectedItem.getExam();

        if (exam == null) {

            clearDetails();

            return;
        }

        // ---------------------------------------------------------
        // EXAM DATE
        // ---------------------------------------------------------

        if (exam.getExamDate() != null) {

            examDateLabel.setText(
                    exam.getExamDate()
                            .format(
                                    dateFormatter
                            )
            );

        } else {

            examDateLabel.setText(
                    "—"
            );
        }

        // ---------------------------------------------------------
        // REGISTRATION DEADLINE
        // ---------------------------------------------------------

        if (
                exam.getRegistrationDeadline()
                        != null
        ) {

            deadlineLabel.setText(
                    exam.getRegistrationDeadline()
                            .format(
                                    dateFormatter
                            )
            );

        } else {

            deadlineLabel.setText(
                    "—"
            );
        }

        // ---------------------------------------------------------
        // REGISTRATION STATUS
        // ---------------------------------------------------------

        /*
         * The registration deadline is still displayed and
         * registration status is still calculated from the
         * current date.
         *
         * IMPORTANT:
         * This status no longer controls whether Admin can
         * generate seating.
         */

        LocalDate deadline =
                exam.getRegistrationDeadline();

        if (deadline == null) {

            registrationStatusLabel.setText(
                    "Unknown"
            );

            registrationStatusLabel.setForeground(
                    WARNING_COLOR
            );

        } else if (
                LocalDate.now()
                        .isAfter(
                                deadline
                        )
        ) {

            registrationStatusLabel.setText(
                    "Closed"
            );

            registrationStatusLabel.setForeground(
                    SUCCESS_COLOR
            );

        } else if (
                LocalDate.now()
                        .isEqual(
                                deadline
                        )
        ) {

            registrationStatusLabel.setText(
                    "Closes Today"
            );

            registrationStatusLabel.setForeground(
                    WARNING_COLOR
            );

        } else {

            registrationStatusLabel.setText(
                    "Open"
            );

            registrationStatusLabel.setForeground(
                    DANGER_COLOR
            );
        }

        // ---------------------------------------------------------
        // REGISTERED STUDENTS
        // ---------------------------------------------------------

        int registeredStudents =
                seatingDAO.getRegisteredStudentCount(
                        exam.getExamId()
                );

        registeredStudentsLabel.setText(
                String.valueOf(
                        registeredStudents
                )
        );

        // ---------------------------------------------------------
        // CURRENT SEATING
        // ---------------------------------------------------------

        int currentSeating =
                seatingDAO.getSeatingCountByExamId(
                        exam.getExamId()
                );

        currentSeatingLabel.setText(
                currentSeating
                        + " assigned"
        );

        currentSeatingLabel.setForeground(
                currentSeating > 0
                        ? SUCCESS_COLOR
                        : SECONDARY_TEXT
        );

        updateAvailableSeats();

        updateGenerateButton();
    }

    // =============================================================
    // UPDATE AVAILABLE SEATS
    // =============================================================

    private void updateAvailableSeats() {

        int totalCapacity = 0;

        for (
                int row = 0;
                row < roomTableModel.getRowCount();
                row++
        ) {

            Object value =
                    roomTableModel.getValueAt(
                            row,
                            2
                    );

            if (value != null) {

                totalCapacity +=
                        Integer.parseInt(
                                value.toString()
                        );
            }
        }

        availableSeatsLabel.setText(
                String.valueOf(
                        totalCapacity
                )
        );
    }

    // =============================================================
    // GENERATE SEATING
    // =============================================================

    private void generateSeating() {

        ExamItem selectedItem =
                (ExamItem)
                        examComboBox.getSelectedItem();

        if (selectedItem == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an examination.",
                    "No Examination Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Exam exam =
                selectedItem.getExam();

        if (exam == null) {

            return;
        }

        /*
         * Registration deadline is intentionally NOT checked here.
         *
         * Admin can generate seating whenever the registered
         * student list is ready.
         *
         * The deadline still controls student registration
         * elsewhere in the application.
         */

        // ---------------------------------------------------------
        // REGISTERED STUDENTS
        // ---------------------------------------------------------

        List<Student> students =
                examDAO.getRegisteredStudentsByExamId(
                        exam.getExamId()
                );

        if (
                students == null
                        || students.isEmpty()
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "There are no registered students for this examination.",
                    "No Registered Students",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        // ---------------------------------------------------------
        // ROOMS
        // ---------------------------------------------------------

        List<ExamHall> rooms =
                seatingDAO.getAllRooms();

        rooms.sort(
                Comparator.comparingInt(
                        room ->
                                parseRoomNumber(
                                        room.getRoomNumber()
                                )
                )
        );

        if (rooms.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No examination rooms are available."
                            + "\n\n"
                            + "Add a room before generating seating.",
                    "No Rooms",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // ---------------------------------------------------------
        // TOTAL CAPACITY
        // ---------------------------------------------------------

        int totalCapacity = 0;

        for (ExamHall room : rooms) {

            totalCapacity +=
                    room.getCapacity();
        }

        int registeredCount =
                students.size();

        if (
                totalCapacity
                        < registeredCount
        ) {

            int additionalSeats =
                    registeredCount
                            - totalCapacity;

            JOptionPane.showMessageDialog(
                    this,
                    "Insufficient seating capacity."
                            + "\n\n"
                            + "Registered students: "
                            + registeredCount
                            + "\n"
                            + "Available seats: "
                            + totalCapacity
                            + "\n"
                            + "Additional seats required: "
                            + additionalSeats,
                    "Insufficient Capacity",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // ---------------------------------------------------------
        // EXISTING SEATING
        // ---------------------------------------------------------

        int existingSeating =
                seatingDAO.getSeatingCountByExamId(
                        exam.getExamId()
                );

        if (
                existingSeating > 0
        ) {

            int choice =
                    JOptionPane.showConfirmDialog(
                            this,
                            "Seating has already been generated for this exam."
                                    + "\n\n"
                                    + "Existing assignments: "
                                    + existingSeating
                                    + "\n\n"
                                    + "Regenerating will replace them."
                                    + "\n\n"
                                    + "Continue?",
                            "Regenerate Seating",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

            if (
                    choice
                            != JOptionPane.YES_OPTION
            ) {

                return;
            }
        }

        // ---------------------------------------------------------
        // CONFIRM
        // ---------------------------------------------------------

        int confirmation =
                JOptionPane.showConfirmDialog(
                        this,
                        "Generate seating for "
                                + registeredCount
                                + " registered student(s)?"
                                + "\n\n"
                                + "Students will be assigned in registration order."
                                + "\n"
                                + "Rooms will be filled according to room number.",
                        "Generate Seating",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

        if (
                confirmation
                        != JOptionPane.YES_OPTION
        ) {

            return;
        }

        // ---------------------------------------------------------
        // CREATE ASSIGNMENTS
        // ---------------------------------------------------------

        List<SeatingArrangementDAO.SeatingAssignmentData>
                assignments =
                new ArrayList<>();

        int studentIndex = 0;

        for (ExamHall room : rooms) {

            for (
                    int seat = 1;
                    seat <= room.getCapacity();
                    seat++
            ) {

                if (
                        studentIndex
                                >= students.size()
                ) {

                    break;
                }

                Student student =
                        students.get(
                                studentIndex
                        );

                String seatNumber =
                        String.valueOf(
                                seat
                        );

                boolean conflict =
                        seatingDAO
                                .isSeatOccupiedDuringOverlappingExam(
                                        exam.getExamId(),
                                        room.getRoomNumber(),
                                        seatNumber
                                );

                if (conflict) {

                    JOptionPane.showMessageDialog(
                            this,
                            "A seating conflict was found."
                                    + "\n\n"
                                    + "Room: "
                                    + room.getRoomNumber()
                                    + "\n"
                                    + "Seat: "
                                    + seatNumber
                                    + "\n\n"
                                    + "This seat is already used by another overlapping examination."
                                    + "\n\n"
                                    + "No seating was changed.",
                            "Seat Conflict",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                assignments.add(
                        new SeatingArrangementDAO
                                .SeatingAssignmentData(
                                exam.getExamId(),
                                student.getStudentId(),
                                seatNumber,
                                room.getRoomNumber()
                        )
                );

                studentIndex++;
            }

            if (
                    studentIndex
                            >= students.size()
            ) {

                break;
            }
        }

        // ---------------------------------------------------------
        // SAFETY CHECK
        // ---------------------------------------------------------

        if (
                assignments.size()
                        != students.size()
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Not every registered student could be assigned a seat."
                            + "\n\n"
                            + "Registered students: "
                            + students.size()
                            + "\n"
                            + "Assignments created: "
                            + assignments.size(),
                    "Generation Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // ---------------------------------------------------------
        // DELETE OLD SEATING
        // ---------------------------------------------------------

        if (
                existingSeating > 0
        ) {

            boolean deleted =
                    seatingDAO.deleteSeatingByExamId(
                            exam.getExamId()
                    );

            if (!deleted) {

                JOptionPane.showMessageDialog(
                        this,
                        "Existing seating could not be removed."
                                + "\n\n"
                                + "No new seating was generated.",
                        "Generation Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }
        }

        // ---------------------------------------------------------
        // SAVE NEW SEATING
        // ---------------------------------------------------------

        boolean saved =
                seatingDAO.saveSeatingBatch(
                        assignments
                );

        if (!saved) {

            JOptionPane.showMessageDialog(
                    this,
                    "The seating arrangement could not be saved.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // ---------------------------------------------------------
        // SUCCESS
        // ---------------------------------------------------------

        JOptionPane.showMessageDialog(
                this,
                "Seating generated successfully."
                        + "\n\n"
                        + "Exam: "
                        + exam.getExamName()
                        + "\n"
                        + "Students assigned: "
                        + assignments.size(),
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );

        loadSelectedExamDetails();
    }

    // =============================================================
    // VIEW SEATING
    // =============================================================

    private void viewSeating() {

        ExamItem selectedItem =
                (ExamItem)
                        examComboBox.getSelectedItem();

        if (selectedItem == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an examination.",
                    "No Examination Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Exam exam =
                selectedItem.getExam();

        if (exam == null) {

            return;
        }

        int count =
                seatingDAO.getSeatingCountByExamId(
                        exam.getExamId()
                );

        if (
                count == 0
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "No seating arrangement has been generated for this exam yet.",
                    "No Seating",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        new AdminViewSeatingFrame(
                username,
                exam
        ).setVisible(true);
    }

    // =============================================================
    // ROOM MANAGEMENT
    // =============================================================

    private void openRoomManagement() {

        new AdminRoomManagementFrame(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // UPDATE BUTTON
    // =============================================================

    private void updateGenerateButton() {

        ExamItem selectedItem =
                (ExamItem)
                        examComboBox.getSelectedItem();

        if (selectedItem == null) {

            generateButton.setEnabled(
                    false
            );

            return;
        }

        Exam exam =
                selectedItem.getExam();

        /*
         * The Generate Seating button is now controlled by
         * whether an exam and registered students exist,
         * rather than by the real-world registration deadline.
         */

        if (exam == null) {

            generateButton.setEnabled(
                    false
            );

            return;
        }

        int registeredStudents =
                seatingDAO.getRegisteredStudentCount(
                        exam.getExamId()
                );

        generateButton.setEnabled(
                registeredStudents > 0
        );
    }

    // =============================================================
    // CLEAR
    // =============================================================

    private void clearDetails() {

        examDateLabel.setText(
                "—"
        );

        deadlineLabel.setText(
                "—"
        );

        registrationStatusLabel.setText(
                "—"
        );

        registeredStudentsLabel.setText(
                "—"
        );

        availableSeatsLabel.setText(
                "—"
        );

        currentSeatingLabel.setText(
                "—"
        );

        registrationStatusLabel.setForeground(
                SECONDARY_TEXT
        );

        currentSeatingLabel.setForeground(
                SECONDARY_TEXT
        );

        if (generateButton != null) {

            generateButton.setEnabled(
                    false
            );
        }
    }

    // =============================================================
    // BACK
    // =============================================================

    private void goBack() {

        new AdminDashboard(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // CARD
    // =============================================================

    private JPanel createCardPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        panel.setBackground(
                Color.WHITE
        );

        panel.setBorder(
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

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        return panel;
    }

    // =============================================================
    // INFO ITEM
    // =============================================================

    private JPanel createInfoItem(
            String title,
            JLabel value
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
                new JLabel(
                        title
                );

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

        panel.add(
                titleLabel
        );

        panel.add(
                Box.createVerticalStrut(
                        4
                )
        );

        panel.add(
                value
        );

        return panel;
    }

    // =============================================================
    // VALUE LABEL
    // =============================================================

    private JLabel createValueLabel(
            String text
    ) {

        JLabel label =
                new JLabel(
                        text
                );

        label.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        label.setForeground(
                TEXT_COLOR
        );

        return label;
    }

    // =============================================================
    // ROOM NUMBER
    // =============================================================

    private int parseRoomNumber(
            String roomNumber
    ) {

        if (
                roomNumber == null
        ) {

            return Integer.MAX_VALUE;
        }

        try {

            return Integer.parseInt(
                    roomNumber.trim()
            );

        } catch (
                NumberFormatException e
        ) {

            return Integer.MAX_VALUE;
        }
    }

    // =============================================================
    // FLOOR
    // =============================================================

    private String getFloorName(
            String roomNumber
    ) {

        if (
                roomNumber == null
                        || roomNumber.trim().isEmpty()
        ) {

            return "—";
        }

        try {

            int room =
                    Integer.parseInt(
                            roomNumber.trim()
                    );

            int floor =
                    room / 100;

            if (
                    floor <= 0
            ) {

                return "Ground Floor";
            }

            if (
                    floor % 100 >= 11
                            && floor % 100 <= 13
            ) {

                return floor + "th Floor";
            }

            switch (
                    floor % 10
            ) {

                case 1:

                    return floor
                            + "st Floor";

                case 2:

                    return floor
                            + "nd Floor";

                case 3:

                    return floor
                            + "rd Floor";

                default:

                    return floor
                            + "th Floor";
            }

        } catch (
                NumberFormatException e
        ) {

            return "Invalid Room";
        }
    }

    // =============================================================
    // PRIMARY BUTTON
    // =============================================================

    private void stylePrimaryButton(
            JButton button
    ) {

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

        button.setFocusPainted(
                false
        );

        button.setBorderPainted(
                false
        );

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    // =============================================================
    // SECONDARY BUTTON
    // =============================================================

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

        button.setForeground(
                TEXT_COLOR
        );

        button.setBackground(
                Color.WHITE
        );

        button.setFocusPainted(
                false
        );

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    // =============================================================
    // EXAM COMBO ITEM
    // =============================================================

    private static class ExamItem {

        private final Exam exam;

        public ExamItem(
                Exam exam
        ) {

            this.exam = exam;
        }

        public Exam getExam() {

            return exam;
        }

        @Override
        public String toString() {

            if (exam == null) {

                return "";
            }

            return exam.getExamName();
        }
    }

    // =============================================================
    // MAIN
    // =============================================================

    public static void main(
            String[] args
    ) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(
                () ->
                        new AdminGenerateSeatingFrame(
                                "admin1"
                        ).setVisible(true)
        );
    }
}