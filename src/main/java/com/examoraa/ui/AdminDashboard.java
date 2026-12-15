package com.examoraa.ui;

import com.examoraa.dao.ResultDAO;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {

    private final String username;

    private final Color PRIMARY_COLOR = new Color(108, 92, 231);
    private final Color TEXT_COLOR = new Color(35, 35, 50);
    private final Color SECONDARY_TEXT = new Color(110, 110, 125);
    private final Color BACKGROUND_COLOR = new Color(248, 248, 252);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color BORDER_COLOR = new Color(230, 230, 238);
    private final Color NOTIFICATION_COLOR = new Color(210, 55, 65);

    private JButton notificationButton;
    private int lastPendingMarksCount = 0;
    private Timer notificationTimer;

    public AdminDashboard(String username) {
        this.username = username;

        setTitle("Examorra - Admin Dashboard");
        setSize(1150, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        buildUI();

        lastPendingMarksCount = getPendingMarksCount();

        // Show notification when Admin opens the dashboard
        if (lastPendingMarksCount > 0) {
            SwingUtilities.invokeLater(
                    this::showPendingMarksNotification
            );
        }

        startNotificationTimer();
    }

    // =============================================================
    // BUILD UI
    // =============================================================

    private void buildUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        // =========================================================
        // TOP BAR
        // =========================================================

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        30,
                        18,
                        30
                )
        );

        // =========================================================
        // BRAND
        // =========================================================

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS
                )
        );

        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Examorra");

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        24
                )
        );

        titleLabel.setForeground(PRIMARY_COLOR);

        JLabel subtitleLabel =
                new JLabel("Admin Dashboard");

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

        titlePanel.add(titleLabel);
        titlePanel.add(
                Box.createVerticalStrut(3)
        );
        titlePanel.add(subtitleLabel);

        topBar.add(
                titlePanel,
                BorderLayout.WEST
        );

        // =========================================================
        // RIGHT SIDE - NOTIFICATION + PROFILE
        // =========================================================

        JPanel rightPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        8,
                        0
                )
        );

        rightPanel.setOpaque(false);

        int pendingMarks =
                getPendingMarksCount();

        notificationButton =
                new JButton(
                        "🔔 " + pendingMarks
                );

        notificationButton.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        notificationButton.setForeground(
                pendingMarks > 0
                        ? NOTIFICATION_COLOR
                        : SECONDARY_TEXT
        );

        notificationButton.setBackground(
                Color.WHITE
        );

        notificationButton.setBorderPainted(false);
        notificationButton.setFocusPainted(false);

        notificationButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        notificationButton.setToolTipText(
                pendingMarks > 0
                        ? "Marks waiting for Admin approval"
                        : "No marks waiting for approval"
        );

        notificationButton.addActionListener(
                e -> showPendingMarksNotification()
        );

        // =========================================================
        // PROFILE BUTTON
        // =========================================================

        JButton profileButton =
                new JButton("●");

        profileButton.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        20
                )
        );

        profileButton.setForeground(
                PRIMARY_COLOR
        );

        profileButton.setBackground(
                Color.WHITE
        );

        profileButton.setBorderPainted(false);
        profileButton.setFocusPainted(false);

        profileButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        profileButton.setToolTipText(
                "Admin Account"
        );

        profileButton.addActionListener(
                e -> showProfileMenu(profileButton)
        );

        rightPanel.add(notificationButton);
        rightPanel.add(profileButton);

        topBar.add(
                rightPanel,
                BorderLayout.EAST
        );

        mainPanel.add(
                topBar,
                BorderLayout.NORTH
        );

        // =========================================================
        // CENTER CONTENT
        // =========================================================

        JPanel contentPanel = new JPanel();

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
                        32,
                        45,
                        32,
                        45
                )
        );

        // =========================================================
        // WELCOME
        // =========================================================

        JLabel welcomeLabel =
                new JLabel(
                        "Welcome, " + username
                );

        welcomeLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        28
                )
        );

        welcomeLabel.setForeground(
                TEXT_COLOR
        );

        welcomeLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        contentPanel.add(welcomeLabel);

        contentPanel.add(
                Box.createVerticalStrut(7)
        );

        JLabel descriptionLabel =
                new JLabel(
                        "Manage the complete examination system from one place."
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

        descriptionLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        contentPanel.add(descriptionLabel);

        contentPanel.add(
                Box.createVerticalStrut(30)
        );

        // =========================================================
        // FIRST ROW
        // =========================================================

        JPanel firstRow =
                new JPanel(
                        new GridLayout(
                                1,
                                3,
                                20,
                                0
                        )
                );

        firstRow.setOpaque(false);

        firstRow.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        firstRow.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        190
                )
        );

        // =========================================================
        // MANAGE USERS
        // =========================================================

        firstRow.add(
                createCard(
                        "Manage Users",
                        "Add, edit and delete users, students and faculty.",
                        "●",
                        e -> openManageUsers()
                )
        );

        // =========================================================
        // MANAGE COURSES
        // =========================================================

        firstRow.add(
                createCard(
                        "Manage Courses",
                        "Add, edit and remove courses from the system.",
                        "▣",
                        e -> openManageCourses()
                )
        );

        // =========================================================
        // MANAGE EXAMS
        // =========================================================

        firstRow.add(
                createCard(
                        "Manage Exams",
                        "Create, edit, schedule and manage examinations.",
                        "✎",
                        e -> openManageExams()
                )
        );

        contentPanel.add(firstRow);

        contentPanel.add(
                Box.createVerticalStrut(20)
        );

        // =========================================================
        // SECOND ROW
        // =========================================================

        JPanel secondRow =
                new JPanel(
                        new GridLayout(
                                1,
                                3,
                                20,
                                0
                        )
                );

        secondRow.setOpaque(false);

        secondRow.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        secondRow.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        190
                )
        );

        // =========================================================
        // VERIFY MARKS
        // =========================================================

        secondRow.add(
                createCard(
                        "Verify Marks",
                        "Review and verify marks uploaded by faculty.",
                        "✓",
                        e -> openVerifyMarks()
                )
        );

        // =========================================================
        // SEATING ARRANGEMENTS
        // =========================================================

        secondRow.add(
                createCard(
                        "Seating Arrangements",
                        "Manage student room and seat assignments for exams.",
                        "▤",
                        e -> openSeatingArrangements()
                )
        );

        // =========================================================
        // REPORTS
        // =========================================================

        secondRow.add(
                createCard(
                        "Reports",
                        "View the complete examination system report.",
                        "▥",
                        e -> openReports()
                )
        );

        contentPanel.add(secondRow);

        contentPanel.add(
                Box.createVerticalStrut(22)
        );

        // =========================================================
        // ADMIN CONTROL INFORMATION
        // =========================================================

        JPanel informationCard =
                new JPanel(
                        new BorderLayout()
                );

        informationCard.setBackground(
                CARD_COLOR
        );

        informationCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        BorderFactory.createEmptyBorder(
                                18,
                                22,
                                18,
                                22
                        )
                )
        );

        informationCard.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        JLabel informationTitle =
                new JLabel(
                        "Administrator Controls"
                );

        informationTitle.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        15
                )
        );

        informationTitle.setForeground(
                TEXT_COLOR
        );

        JLabel informationText =
                new JLabel(
                        "<html>"
                                + "The administrator manages user accounts, "
                                + "courses, examinations, seating arrangements "
                                + "and result verification."
                                + "</html>"
                );

        informationText.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        informationText.setForeground(
                SECONDARY_TEXT
        );

        JPanel informationContent =
                new JPanel();

        informationContent.setLayout(
                new BoxLayout(
                        informationContent,
                        BoxLayout.Y_AXIS
                )
        );

        informationContent.setOpaque(false);

        informationContent.add(
                informationTitle
        );

        informationContent.add(
                Box.createVerticalStrut(6)
        );

        informationContent.add(
                informationText
        );

        informationCard.add(
                informationContent,
                BorderLayout.CENTER
        );

        contentPanel.add(
                informationCard
        );

        // =========================================================
        // SCROLL PANE
        // =========================================================

        JScrollPane scrollPane =
                new JScrollPane(
                        contentPanel
                );

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        mainPanel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        setContentPane(mainPanel);
    }

    // =============================================================
    // PENDING MARKS NOTIFICATION
    // =============================================================

    private void startNotificationTimer() {

        notificationTimer =
                new Timer(
                        5000,
                        e -> refreshNotification()
                );

        notificationTimer.start();
    }

    private void refreshNotification() {

        int currentPendingMarks =
                getPendingMarksCount();

        notificationButton.setText(
                "🔔 " + currentPendingMarks
        );

        notificationButton.setForeground(
                currentPendingMarks > 0
                        ? NOTIFICATION_COLOR
                        : SECONDARY_TEXT
        );

        notificationButton.setToolTipText(
                currentPendingMarks > 0
                        ? "Marks waiting for Admin approval"
                        : "No marks waiting for approval"
        );

        if (currentPendingMarks >
                lastPendingMarksCount) {

            int newMarks =
                    currentPendingMarks
                            - lastPendingMarksCount;

            lastPendingMarksCount =
                    currentPendingMarks;

            JOptionPane.showMessageDialog(
                    this,
                    "New marks submission received."
                            + "\n\n"
                            + newMarks
                            + " mark submission(s) are waiting for Admin approval.",
                    "New Marks Notification",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } else {

            lastPendingMarksCount =
                    currentPendingMarks;
        }
    }

    private int getPendingMarksCount() {

        try {

            return new ResultDAO()
                    .getPendingResultsCount();

        } catch (Exception e) {

            e.printStackTrace();

            return 0;
        }
    }

    private void showPendingMarksNotification() {

        int pendingMarks =
                getPendingMarksCount();

        if (pendingMarks <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "There are currently no marks waiting for approval.",
                    "Notifications",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Marks waiting for approval: "
                        + pendingMarks
                        + "\n\nFaculty has submitted marks that require Admin verification.",
                "Marks Waiting for Approval",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // =============================================================
    // MANAGE USERS
    // =============================================================

    private void openManageUsers() {

        new AdminManageUsersFrame(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // MANAGE COURSES
    // =============================================================

    private void openManageCourses() {

        new AdminManageCoursesFrame(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // MANAGE EXAMS
    // =============================================================

    private void openManageExams() {

        new AdminManageExamsFrame(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // VERIFY MARKS
    // =============================================================

    private void openVerifyMarks() {

        new AdminVerifyMarksFrame(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // SEATING ARRANGEMENTS
    // =============================================================

    private void openSeatingArrangements() {

        new AdminGenerateSeatingFrame(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // REPORTS
    // =============================================================

    private void openReports() {

        new AdminReportsFrame(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // CREATE CARD
    // =============================================================

    private JPanel createCard(
            String title,
            String description,
            String icon,
            java.awt.event.ActionListener action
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
                        BorderFactory.createEmptyBorder(
                                18,
                                20,
                                18,
                                20
                        )
                )
        );

        // =========================================================
        // ICON
        // =========================================================

        JLabel iconLabel =
                new JLabel(icon);

        iconLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        27
                )
        );

        iconLabel.setForeground(
                PRIMARY_COLOR
        );

        JPanel iconPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                0,
                                0
                        )
                );

        iconPanel.setOpaque(false);

        iconPanel.add(iconLabel);

        card.add(
                iconPanel,
                BorderLayout.NORTH
        );

        // =========================================================
        // TEXT
        // =========================================================

        JPanel textPanel =
                new JPanel();

        textPanel.setLayout(
                new BoxLayout(
                        textPanel,
                        BoxLayout.Y_AXIS
                )
        );

        textPanel.setOpaque(false);

        JLabel titleLabel =
                new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        titleLabel.setForeground(
                TEXT_COLOR
        );

        JLabel descriptionLabel =
                new JLabel(
                        "<html>"
                                + description
                                + "</html>"
                );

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

        textPanel.add(
                Box.createVerticalStrut(8)
        );

        textPanel.add(titleLabel);

        textPanel.add(
                Box.createVerticalStrut(6)
        );

        textPanel.add(descriptionLabel);

        card.add(
                textPanel,
                BorderLayout.CENTER
        );

        // =========================================================
        // OPEN BUTTON
        // =========================================================

        JButton openButton =
                new JButton("Open");

        openButton.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        11
                )
        );

        openButton.setForeground(
                Color.WHITE
        );

        openButton.setBackground(
                PRIMARY_COLOR
        );

        openButton.setFocusPainted(false);
        openButton.setBorderPainted(false);

        openButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        openButton.addActionListener(
                action
        );

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                0,
                                0
                        )
                );

        buttonPanel.setOpaque(false);

        buttonPanel.add(openButton);

        card.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        return card;
    }

    // =============================================================
    // PROFILE MENU
    // =============================================================

    private void showProfileMenu(
            JButton profileButton
    ) {

        JPopupMenu popupMenu =
                new JPopupMenu();

        JMenuItem profileItem =
                new JMenuItem(
                        "View Profile"
                );

        JMenuItem logoutItem =
                new JMenuItem(
                        "Logout"
                );

        profileItem.addActionListener(
                e -> JOptionPane.showMessageDialog(
                        this,
                        "Admin profile will be available here.",
                        "View Profile",
                        JOptionPane.INFORMATION_MESSAGE
                )
        );

        logoutItem.addActionListener(
                e -> {

                    int choice =
                            JOptionPane.showConfirmDialog(
                                    this,
                                    "Are you sure you want to logout?",
                                    "Logout",
                                    JOptionPane.YES_NO_OPTION
                            );

                    if (choice ==
                            JOptionPane.YES_OPTION) {

                        new LoginFrame()
                                .setVisible(true);

                        if (notificationTimer != null) {
                            notificationTimer.stop();
                        }

                        dispose();
                    }
                }
        );

        popupMenu.add(profileItem);
        popupMenu.addSeparator();
        popupMenu.add(logoutItem);

        popupMenu.show(
                profileButton,
                0,
                profileButton.getHeight()
        );
    }

    // =============================================================
    // TEMPORARY ACTION
    // =============================================================

    private void showComingSoon(
            String feature
    ) {

        JOptionPane.showMessageDialog(
                this,
                feature
                        + " module will be implemented next.",
                feature,
                JOptionPane.INFORMATION_MESSAGE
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
                () -> new AdminDashboard(
                        "admin1"
                ).setVisible(true)
        );
    }
}