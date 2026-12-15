package com.examoraa.ui;

import com.examoraa.dao.SeatingArrangementDAO;
import com.examoraa.model.Exam;
import com.examoraa.model.SeatingArrangement;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminViewSeatingFrame extends JFrame {

    private final String username;
    private final Exam exam;

    private final SeatingArrangementDAO seatingDAO =
            new SeatingArrangementDAO();

    // =============================================================
    // COLORS
    // =============================================================

    private final Color PRIMARY_COLOR =
            new Color(108, 92, 231);

    private final Color TEXT_COLOR =
            new Color(35, 35, 50);

    private final Color SECONDARY_TEXT =
            new Color(110, 110, 125);

    private final Color BACKGROUND_COLOR =
            new Color(248, 248, 252);

    private final Color CARD_COLOR =
            Color.WHITE;

    private final Color BORDER_COLOR =
            new Color(230, 230, 238);

    // =============================================================
    // UI
    // =============================================================

    private JTable seatingTable;
    private DefaultTableModel tableModel;

    private JLabel totalStudentsLabel;

    // =============================================================
    // CONSTRUCTOR
    // =============================================================

    public AdminViewSeatingFrame(
            String username,
            Exam exam
    ) {

        this.username = username;
        this.exam = exam;

        setTitle("Examorra - View Seating");
        setSize(1000, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        buildUI();
        loadSeating();
    }

    // =============================================================
    // BUILD UI
    // =============================================================

    private void buildUI() {

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(
                BACKGROUND_COLOR
        );

        // =========================================================
        // TOP BAR
        // =========================================================

        JPanel topBar =
                new JPanel(new BorderLayout());

        topBar.setBackground(Color.WHITE);

        topBar.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        30,
                        18,
                        30
                )
        );

        // ---------------------------------------------------------
        // TITLE
        // ---------------------------------------------------------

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
                new JLabel("Seating Arrangement");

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

        JLabel examLabel =
                new JLabel(
                        exam != null
                                ? exam.getExamName()
                                : "Examination"
                );

        examLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        examLabel.setForeground(
                SECONDARY_TEXT
        );

        titlePanel.add(titleLabel);

        titlePanel.add(
                Box.createVerticalStrut(4)
        );

        titlePanel.add(examLabel);

        topBar.add(
                titlePanel,
                BorderLayout.WEST
        );

        // ---------------------------------------------------------
        // BACK BUTTON
        // ---------------------------------------------------------

        JButton backButton =
                new JButton("← Back");

        styleSecondaryButton(
                backButton
        );

        backButton.addActionListener(
                e -> dispose()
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
                new JPanel(
                        new BorderLayout(
                                0,
                                18
                        )
                );

        contentPanel.setBackground(
                BACKGROUND_COLOR
        );

        contentPanel.setBorder(
                new EmptyBorder(
                        25,
                        30,
                        30,
                        30
                )
        );

        // =========================================================
        // SUMMARY CARD
        // =========================================================

        JPanel summaryCard =
                new JPanel(
                        new BorderLayout()
                );

        summaryCard.setBackground(
                CARD_COLOR
        );

        summaryCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                15,
                                20,
                                15,
                                20
                        )
                )
        );

        JLabel summaryTitle =
                new JLabel("Exam Seating Summary");

        summaryTitle.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        16
                )
        );

        summaryTitle.setForeground(
                TEXT_COLOR
        );

        summaryCard.add(
                summaryTitle,
                BorderLayout.WEST
        );

        totalStudentsLabel =
                new JLabel("Students Assigned: 0");

        totalStudentsLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        14
                )
        );

        totalStudentsLabel.setForeground(
                PRIMARY_COLOR
        );

        summaryCard.add(
                totalStudentsLabel,
                BorderLayout.EAST
        );

        contentPanel.add(
                summaryCard,
                BorderLayout.NORTH
        );

        // =========================================================
        // SEATING TABLE
        // =========================================================

        JPanel tableCard =
                new JPanel(
                        new BorderLayout()
                );

        tableCard.setBackground(
                CARD_COLOR
        );

        tableCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                18,
                                18,
                                18,
                                18
                        )
                )
        );

        tableModel =
                new DefaultTableModel(
                        new Object[]{
                                "Student ID",
                                "Student Name",
                                "Room Number",
                                "Floor",
                                "Seat Number"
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

        seatingTable =
                new JTable(
                        tableModel
                );

        seatingTable.setRowHeight(32);

        seatingTable.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        seatingTable.getTableHeader()
                .setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                12
                        )
                );

        seatingTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        seatingTable.setAutoCreateRowSorter(
                true
        );

        seatingTable.setFillsViewportHeight(
                true
        );

        JScrollPane scrollPane =
                new JScrollPane(
                        seatingTable
                );

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        BORDER_COLOR
                )
        );

        tableCard.add(
                scrollPane,
                BorderLayout.CENTER
        );

        contentPanel.add(
                tableCard,
                BorderLayout.CENTER
        );

        mainPanel.add(
                contentPanel,
                BorderLayout.CENTER
        );

        setContentPane(mainPanel);
    }

    // =============================================================
    // LOAD SEATING
    // =============================================================

    private void loadSeating() {

        tableModel.setRowCount(0);

        if (exam == null) {

            totalStudentsLabel.setText(
                    "Students Assigned: 0"
            );

            return;
        }

        List<SeatingArrangement> seatingArrangements =
                seatingDAO.getSeatingArrangementsByExamId(
                        exam.getExamId()
                );

        for (
                SeatingArrangement seating
                : seatingArrangements
        ) {

            tableModel.addRow(
                    new Object[]{
                            seating.getStudentId(),
                            seating.getStudentName(),
                            seating.getRoomNumber(),
                            getFloorName(
                                    seating.getRoomNumber()
                            ),
                            seating.getSeatNumber()
                    }
            );
        }

        totalStudentsLabel.setText(
                "Students Assigned: "
                        + seatingArrangements.size()
        );
    }

    // =============================================================
    // FLOOR NAME
    // =============================================================

    private String getFloorName(
            String roomNumber
    ) {

        if (roomNumber == null ||
                roomNumber.trim().isEmpty()) {

            return "—";
        }

        try {

            int number =
                    Integer.parseInt(
                            roomNumber.trim()
                    );

            int floor =
                    number / 100;

            if (floor <= 0) {
                return "Ground Floor";
            }

            return getOrdinalFloorName(
                    floor
            );

        } catch (NumberFormatException e) {

            return "Invalid Room";
        }
    }

    // =============================================================
    // ORDINAL FLOOR NAME
    // =============================================================

    private String getOrdinalFloorName(
            int floor
    ) {

        if (floor % 100 >= 11 &&
                floor % 100 <= 13) {

            return floor + "th Floor";
        }

        switch (floor % 10) {

            case 1:
                return floor + "st Floor";

            case 2:
                return floor + "nd Floor";

            case 3:
                return floor + "rd Floor";

            default:
                return floor + "th Floor";
        }
    }

    // =============================================================
    // BUTTON STYLE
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

        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    // =============================================================
    // MAIN - TESTING
    // =============================================================

    public static void main(
            String[] args
    ) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(
                () -> {

                    JOptionPane.showMessageDialog(
                            null,
                            "This screen is opened from Generate Seating.",
                            "Examorra",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
        );
    }
}