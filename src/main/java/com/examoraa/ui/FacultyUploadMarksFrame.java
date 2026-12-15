package com.examoraa.ui;

import com.examoraa.dao.ExamDAO;
import com.examoraa.dao.FacultyDAO;
import com.examoraa.dao.ResultDAO;
import com.examoraa.model.Exam;
import com.examoraa.util.DBConnection;
import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FacultyUploadMarksFrame extends JFrame {

    // =========================================================
    // THEME (FacultyDashboard reference)
    // =========================================================

    private static final Color NAVY = new Color(7, 29, 70);
    private static final Color NAVY_LIGHT = new Color(20, 49, 101);
    private static final Color NAVY_ACTIVE = new Color(37, 74, 173);

    private static final Color PURPLE = new Color(82, 67, 170);
    private static final Color GOLD = new Color(245, 184, 45);

    private static final Color BACKGROUND = new Color(245, 248, 255);
    private static final Color WHITE = Color.WHITE;

    private static final Color TEXT = new Color(15, 39, 84);
    private static final Color MUTED = new Color(101, 123, 171);
    private static final Color BORDER = new Color(222, 231, 248);

    private static final String IMAGE_DIRECTORY =
            "src/main/resources/images";

    private static final Font FONT =
            new Font("Segoe UI", Font.PLAIN, 13);

    private static final Font FONT_BOLD =
            new Font("Segoe UI", Font.BOLD, 13);

    // =========================================================
    // EXISTING PAGE-SPECIFIC CONSTANTS
    // =========================================================

    private static final int SEMESTER_EXAM_TOTAL_MARKS = 80;

    private static final Color PAGE_PURPLE =
            new Color(108, 62, 210);

    private static final Color PAGE_DARK_TEXT =
            new Color(30, 35, 60);

    private static final Color PAGE_LIGHT_TEXT =
            new Color(100, 105, 130);

    private static final Color PAGE_BACKGROUND =
            new Color(247, 247, 251);

    private static final Color PAGE_BORDER =
            new Color(232, 232, 238);

    // =========================================================
    // FIELDS
    // =========================================================

    private final String username;

    private JPanel sidebarPanel;

    private JButton homeButton;
    private JButton dashboardButton;
    private JButton assignedExamsButton;
    private JButton attendanceButton;
    private JButton uploadMarksButton;
    private JButton profileButton;

    private boolean sidebarVisible = true;

    private JComboBox<ExamItem> examCombo;

    private JLabel examInfoLabel;

    private JLabel attendanceInfoLabel;

    private JTable studentTable;

    private DefaultTableModel tableModel;

    private JButton editSelectedMarksButton;

    private JButton saveButton;

    /*
     * Internal database student IDs.
     *
     * These are used only when saving results.
     * The UI displays student_code instead.
     */
    private final List<Integer> studentIds =
            new ArrayList<>();

    /*
     * Attendance status corresponding to each
     * table row.
     */
    private final List<String> attendanceStatuses =
            new ArrayList<>();

    private boolean attendanceComplete = false;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public FacultyUploadMarksFrame(
            String username
    ) {

        this.username = username;

        setTitle(
                "Examorra - Upload Marks"
        );

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setMinimumSize(new Dimension(1050, 700));
        setSize(1400, 900);

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        buildInterface();

        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLocationRelativeTo(null);

        loadAssignedExams();
    }


    // =====================================================
    // BUILD INTERFACE
    // =====================================================

    private void buildInterface() {

        sidebarPanel = createSidebar();

        add(sidebarPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());

        rightPanel.setBackground(BACKGROUND);

        rightPanel.add(
                createTopBar(),
                BorderLayout.NORTH
        );

        JPanel mainContent = createMainContent();

        JScrollPane mainScrollPane = new JScrollPane(
                mainContent,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        mainScrollPane.setBorder(null);

        mainScrollPane.setBackground(BACKGROUND);

        mainScrollPane.getViewport().setBackground(BACKGROUND);

        mainScrollPane.getVerticalScrollBar().setUnitIncrement(18);

        rightPanel.add(
                mainScrollPane,
                BorderLayout.CENTER
        );

        add(rightPanel, BorderLayout.CENTER);
    }


    // =========================================================
    // SIDEBAR
    // =========================================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setBackground(NAVY);

        sidebar.setPreferredSize(new Dimension(272, 0));

        // -----------------------------------------------------
        // BRAND
        // -----------------------------------------------------

        JPanel brandPanel = new JPanel(
                new BorderLayout(10, 0)
        );

        brandPanel.setBackground(NAVY);

        brandPanel.setBorder(
                new EmptyBorder(24, 20, 25, 15)
        );

        JLabel logo = new JLabel("◆");

        logo.setFont(
                new Font("Segoe UI Symbol", Font.BOLD, 25)
        );

        logo.setForeground(GOLD);

        logo.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel brandText = new JPanel();

        brandText.setLayout(
                new BoxLayout(brandText, BoxLayout.Y_AXIS)
        );

        brandText.setOpaque(false);

        JLabel brandName = new JLabel("EXAMORRA");

        brandName.setFont(
                new Font("Segoe UI", Font.BOLD, 21)
        );

        brandName.setForeground(WHITE);

        brandName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandSubtitle = new JLabel("FACULTY PORTAL");

        brandSubtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 10)
        );

        brandSubtitle.setForeground(
                new Color(190, 204, 232)
        );

        brandSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandText.add(brandName);

        brandText.add(Box.createVerticalStrut(5));

        brandText.add(brandSubtitle);

        brandPanel.add(logo, BorderLayout.WEST);

        brandPanel.add(brandText, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // -----------------------------------------------------
        // NAVIGATION
        // -----------------------------------------------------

        JPanel navigation = new JPanel();

        navigation.setLayout(
                new BoxLayout(navigation, BoxLayout.Y_AXIS)
        );

        navigation.setBackground(NAVY);

        navigation.setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        JLabel menuLabel = new JLabel("MAIN MENU");

        menuLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 10)
        );

        menuLabel.setForeground(
                new Color(160, 183, 222)
        );

        menuLabel.setBorder(
                new EmptyBorder(4, 13, 15, 0)
        );

        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigation.add(menuLabel);

        homeButton = createNavigationButton(
                "⌂",
                "Home",
                false,
                this::openFacultyHome
        );

        dashboardButton = createNavigationButton(
                "⌂",
                "Dashboard",
                false,
                this::openDashboard
        );

        assignedExamsButton = createNavigationButton(
                "▤",
                "Assigned Exams",
                false,
                this::openAssignedExams
        );

        attendanceButton = createNavigationButton(
                "▦",
                "Manage Attendance",
                false,
                this::openAttendance
        );

        uploadMarksButton = createNavigationButton(
                "▥",
                "Upload Marks",
                true,
                this::openUploadMarks
        );

        profileButton = createNavigationButton(
                "♙",
                "My Profile",
                false,
                this::openProfile
        );

        navigation.add(homeButton);

        navigation.add(Box.createVerticalStrut(8));

        navigation.add(dashboardButton);

        navigation.add(Box.createVerticalStrut(8));

        navigation.add(assignedExamsButton);

        navigation.add(Box.createVerticalStrut(8));

        navigation.add(attendanceButton);

        navigation.add(Box.createVerticalStrut(8));

        navigation.add(uploadMarksButton);

        navigation.add(Box.createVerticalStrut(8));

        // Separator
        JSeparator separator = new JSeparator();

        separator.setForeground(
                new Color(49, 72, 119)
        );

        separator.setBackground(
                new Color(49, 72, 119)
        );

        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

        separator.setAlignmentX(Component.CENTER_ALIGNMENT);

        navigation.add(Box.createVerticalStrut(15));

        navigation.add(separator);

        navigation.add(Box.createVerticalStrut(15));

        navigation.add(profileButton);

        sidebar.add(navigation, BorderLayout.CENTER);

        // -----------------------------------------------------
        // UNIVERSITY FOOTER
        // -----------------------------------------------------

        JPanel footer = new JPanel(new BorderLayout());

        footer.setBackground(NAVY);

        footer.setBorder(
                new EmptyBorder(5, 20, 15, 20)
        );

        JPanel universityInfo = new JPanel();

        universityInfo.setLayout(
                new BoxLayout(universityInfo, BoxLayout.Y_AXIS)
        );

        universityInfo.setBackground(NAVY);

        JSeparator footerSeparator = new JSeparator();

        footerSeparator.setForeground(
                new Color(49, 72, 119)
        );

        footerSeparator.setBackground(
                new Color(49, 72, 119)
        );

        footerSeparator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

        footerSeparator.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        JLabel motto = new JLabel(
                "LEARN  ·  GROW  ·  EXCEL"
        );

        motto.setFont(
                new Font("Segoe UI", Font.BOLD, 10)
        );

        motto.setForeground(GOLD);

        motto.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel university = new JLabel(
                "Kristu Jayanti University"
        );

        university.setFont(
                new Font("Georgia", Font.BOLD, 13)
        );

        university.setForeground(WHITE);

        university.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel location = new JLabel(
                "Bengaluru, India"
        );

        location.setFont(
                new Font("Segoe UI", Font.PLAIN, 11)
        );

        location.setForeground(
                new Color(190, 204, 232)
        );

        location.setAlignmentX(Component.CENTER_ALIGNMENT);

        universityInfo.add(footerSeparator);

        universityInfo.add(Box.createVerticalStrut(10));

        universityInfo.add(motto);

        universityInfo.add(Box.createVerticalStrut(7));

        universityInfo.add(university);

        universityInfo.add(Box.createVerticalStrut(4));

        universityInfo.add(location);

        // Logout button
        JButton logoutButton = createNavigationButton(
                "⇥",
                "Logout",
                false,
                this::logout
        );

        JPanel logoutPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 0)
        );

        logoutPanel.setBackground(NAVY);

        logoutPanel.setBorder(
                new EmptyBorder(15, 0, 0, 0)
        );

        logoutPanel.add(logoutButton);

        footer.add(universityInfo, BorderLayout.CENTER);

        footer.add(logoutPanel, BorderLayout.SOUTH);

        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    // =========================================================
    // SIDEBAR NAVIGATION BUTTONS
    // =========================================================

    private JButton createNavigationButton(
            String icon,
            String title,
            boolean selected,
            Runnable action
    ) {

        JButton button = new JButton();

        button.setLayout(
                new BorderLayout(10, 0)
        );

        button.setPreferredSize(
                new Dimension(250, 43)
        );

        button.setMinimumSize(
                new Dimension(0, 43)
        );

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 43)
        );

        button.setBorder(
                new EmptyBorder(0, 12, 0, 8)
        );

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setContentAreaFilled(true);

        button.setOpaque(true);

        button.putClientProperty("selected", selected);

        button.setBackground(
                selected ? NAVY_ACTIVE : NAVY
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        JLabel iconLabel = new JLabel(icon);

        iconLabel.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 20)
        );

        iconLabel.setForeground(WHITE);

        iconLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        iconLabel.setPreferredSize(
                new Dimension(25, 32)
        );

        JLabel textLabel = new JLabel(title);

        textLabel.setFont(FONT_BOLD);

        textLabel.setForeground(WHITE);

        button.add(iconLabel, BorderLayout.WEST);

        button.add(textLabel, BorderLayout.CENTER);

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent event) {

                if (!Boolean.TRUE.equals(
                        button.getClientProperty("selected"))) {

                    button.setBackground(NAVY_LIGHT);
                    button.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {

                if (!Boolean.TRUE.equals(
                        button.getClientProperty("selected"))) {

                    button.setBackground(NAVY);
                    button.repaint();
                }
            }
        });

        button.addActionListener(event -> {

            selectNavigationButton(button);

            if (action != null) {
                action.run();
            }
        });

        return button;
    }

    // =========================================================
    // SELECT SIDEBAR BUTTON
    // =========================================================

    private void selectNavigationButton(JButton selectedButton) {

        JButton[] buttons = {
                homeButton,
                dashboardButton,
                assignedExamsButton,
                attendanceButton,
                uploadMarksButton,
                profileButton
        };

        for (JButton button : buttons) {

            if (button == null) {
                continue;
            }

            boolean selected = button == selectedButton;

            button.putClientProperty("selected", selected);

            button.setBackground(
                    selected ? NAVY_ACTIVE : NAVY
            );
            button.repaint();
        }
    }

    // =========================================================
    // TOP BAR
    // =========================================================

    private JPanel createTopBar() {

        JPanel container = new JPanel(new BorderLayout());

        container.setBackground(WHITE);

        JPanel topBar = new JPanel(new BorderLayout());

        topBar.setBackground(WHITE);

        topBar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, BORDER
                        ),
                        new EmptyBorder(9, 18, 9, 20)
                )
        );

        // -----------------------------------------------------
        // LEFT SIDE
        // -----------------------------------------------------

        JPanel leftPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );

        leftPanel.setOpaque(false);

        JButton menuButton = new JButton("☰");

        menuButton.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 22)
        );

        menuButton.setForeground(TEXT);

        menuButton.setBackground(WHITE);

        menuButton.setBorder(
                new EmptyBorder(3, 5, 3, 5)
        );

        menuButton.setFocusPainted(false);

        menuButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        menuButton.setToolTipText(
                "Show or hide navigation"
        );

        menuButton.addActionListener(
                event -> toggleSidebar()
        );

        JLabel title = new JLabel("UPLOAD MARKS");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        title.setForeground(TEXT);

        leftPanel.add(menuButton);

        leftPanel.add(title);

        // -----------------------------------------------------
        // RIGHT SIDE - FACULTY INFORMATION
        // -----------------------------------------------------

        JPanel userPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        userPanel.setOpaque(false);

        JPanel userDetails = new JPanel();

        userDetails.setLayout(
                new BoxLayout(userDetails, BoxLayout.Y_AXIS)
        );

        userDetails.setOpaque(false);

        JLabel name = new JLabel(username);

        name.setFont(FONT_BOLD);

        name.setForeground(TEXT);

        name.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel role = new JLabel("Faculty Account");

        role.setFont(
                new Font("Segoe UI", Font.PLAIN, 10)
        );

        role.setForeground(MUTED);

        role.setAlignmentX(Component.RIGHT_ALIGNMENT);

        userDetails.add(name);

        userDetails.add(Box.createVerticalStrut(3));

        userDetails.add(role);

        userPanel.add(userDetails);

        userPanel.add(createAvatar(username, 36));

        topBar.add(leftPanel, BorderLayout.WEST);

        topBar.add(userPanel, BorderLayout.EAST);

        container.add(topBar, BorderLayout.CENTER);

        return container;
    }

    // =========================================================
    // SIDEBAR TOGGLE
    // =========================================================

    private void toggleSidebar() {

        sidebarVisible = !sidebarVisible;

        sidebarPanel.setVisible(sidebarVisible);

        revalidate();

        repaint();
    }

    // =========================================================
    // FACULTY AVATAR
    // =========================================================

    private JLabel createAvatar(String name, int size) {

        String initial = (name == null || name.isBlank())
                ? "F"
                : name.substring(0, 1).toUpperCase();

        JLabel avatar = new JLabel(
                initial,
                SwingConstants.CENTER
        );

        avatar.setFont(
                new Font("Segoe UI", Font.BOLD, size / 2)
        );

        avatar.setForeground(WHITE);

        avatar.setBackground(PURPLE);

        avatar.setOpaque(true);

        avatar.setPreferredSize(
                new Dimension(size, size)
        );

        avatar.setMinimumSize(
                new Dimension(size, size)
        );

        avatar.setMaximumSize(
                new Dimension(size, size)
        );

        return avatar;
    }

    // =========================================================
    // MAIN CONTENT
    // =========================================================

    private JPanel createMainContent() {

        JPanel page = new JPanel();

        page.setLayout(
                new BoxLayout(page, BoxLayout.Y_AXIS)
        );

        page.setBackground(BACKGROUND);

        page.setBorder(
                new EmptyBorder(13, 13, 25, 13)
        );

        // -----------------------------------------------------
        // UNIVERSITY BANNER
        // -----------------------------------------------------

        JPanel banner = createUniversityBanner();

        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(banner);

        page.add(Box.createVerticalStrut(35));

        // -----------------------------------------------------
        // HEADING
        // -----------------------------------------------------

        JLabel heading =
                new JLabel(
                        "Faculty Marks Upload"
                );

        heading.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        28
                )
        );

        heading.setForeground(
                PAGE_DARK_TEXT
        );

        heading.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        JLabel subtitle =
                new JLabel(
                        "Enter marks only after attendance has been recorded for every registered student."
                );

        subtitle.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                )
        );

        subtitle.setForeground(
                PAGE_LIGHT_TEXT
        );

        subtitle.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        page.add(
                heading
        );

        page.add(
                Box.createVerticalStrut(
                        6
                )
        );

        page.add(
                subtitle
        );

        page.add(
                Box.createVerticalStrut(
                        22
                )
        );


        // =================================================
        // EXAM SELECTION
        // =================================================

        JPanel examPanel =
                new JPanel(
                        new BorderLayout(
                                12,
                                0
                        )
                );

        examPanel.setBackground(
                Color.WHITE
        );

        examPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                PAGE_BORDER
                        ),
                        new EmptyBorder(
                                16,
                                18,
                                16,
                                18
                        )
                )
        );

        examPanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        examPanel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        95
                )
                );


        JLabel examLabel =
                new JLabel(
                        "Select Exam:"
                );

        examLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        14
                )
        );

        examLabel.setForeground(
                PAGE_DARK_TEXT
                );


        examCombo =
                new JComboBox<>();

        examCombo.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        examCombo.addActionListener(
                e ->
                        loadStudentsForSelectedExam()
                );


        examPanel.add(
                examLabel,
                BorderLayout.WEST
        );

        examPanel.add(
                examCombo,
                BorderLayout.CENTER
        );


        page.add(
                examPanel
        );

        page.add(
                Box.createVerticalStrut(
                        12
                )
        );


        // =================================================
        // EXAM INFORMATION
        // =================================================

        examInfoLabel =
                new JLabel(
                        " "
                );

        examInfoLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        examInfoLabel.setForeground(
                PAGE_DARK_TEXT
        );

        examInfoLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
                );


        attendanceInfoLabel =
                new JLabel(
                        " "
                );

        attendanceInfoLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        attendanceInfoLabel.setForeground(
                PAGE_PURPLE
        );

        attendanceInfoLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        page.add(
                examInfoLabel
        );

        page.add(
                Box.createVerticalStrut(
                        5
                )
        );

        page.add(
                attendanceInfoLabel
        );

        page.add(
                Box.createVerticalStrut(
                        15
                )
        );


        // =================================================
        // TABLE MODEL
        // =================================================

        tableModel =
                new DefaultTableModel(
                        new Object[]{
                                "Student ID",
                                "Student Name",
                                "Attendance",
                                "Marks",
                                "Maximum Marks",
                                "Result Status"
                        },
                        0
                ) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {

                        /*
                         * The table itself is not directly editable.
                         *
                         * Faculty selects a student and uses
                         * the Edit Selected Marks button.
                         */

                        return false;
                    }

                    @Override
                    public Class<?> getColumnClass(
                            int column
                    ) {

                        /*
                         * Student ID is now student_code,
                         * therefore it is a String.
                         */

                        if (
                                column == 3
                                        || column == 4
                        ) {

                            return Integer.class;
                        }

                        return String.class;
                    }
                };


        studentTable =
                new JTable(
                        tableModel
                );

        studentTable.setRowHeight(
                34
        );

        studentTable.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        studentTable.getTableHeader()
                .setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                12
                        )
                );

        studentTable.getTableHeader()
                .setReorderingAllowed(
                        false
                );

        studentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        studentTable.setRowSelectionAllowed(
                true
        );

        studentTable.setColumnSelectionAllowed(
                false
                );


        // =================================================
        // TABLE SELECTION LISTENER
        // =================================================

        studentTable.getSelectionModel()
                .addListSelectionListener(
                        e -> {

                            if (
                                    !e.getValueIsAdjusting()
                            ) {

                                updateEditButtonState();
                            }
                        }
                );


        // =================================================
        // COLUMN WIDTHS
        // =================================================

        studentTable
                .getColumnModel()
                .getColumn(0)
                .setPreferredWidth(
                        100
                );

        studentTable
                .getColumnModel()
                .getColumn(1)
                .setPreferredWidth(
                        190
                );

        studentTable
                .getColumnModel()
                .getColumn(2)
                .setPreferredWidth(
                        110
                );

        studentTable
                .getColumnModel()
                .getColumn(3)
                .setPreferredWidth(
                        80
                );

        studentTable
                .getColumnModel()
                .getColumn(4)
                .setPreferredWidth(
                        110
                );

        studentTable
                .getColumnModel()
                .getColumn(5)
                .setPreferredWidth(
                        120
                );


        // =================================================
        // TABLE RENDERERS
        // =================================================

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
                );


        for (
                int column :
                new int[]{
                        0,
                        2,
                        3,
                        4,
                        5
                }
        ) {

            studentTable
                    .getColumnModel()
                    .getColumn(column)
                    .setCellRenderer(
                            centerRenderer
                    );
        }


        DefaultTableCellRenderer nameRenderer =
                new DefaultTableCellRenderer();

        nameRenderer.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        studentTable
                .getColumnModel()
                .getColumn(1)
                .setCellRenderer(
                        nameRenderer
                );


        // =================================================
        // TABLE SCROLL
        // =================================================

        JScrollPane tableScroll =
                new JScrollPane(
                        studentTable
                );

        tableScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(
                                230,
                                230,
                                238
                        )
                )
                );


        JPanel tablePanel =
                new JPanel(
                        new BorderLayout()
                );

        tablePanel.setBackground(
                Color.WHITE
        );

        tablePanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        tablePanel.add(
                tableScroll,
                BorderLayout.CENTER
        );


        page.add(
                tablePanel
        );

        page.add(
                Box.createVerticalStrut(
                        15
                )
        );


        // =================================================
        // BOTTOM PANEL
        // =================================================

        JPanel bottomPanel =
                new JPanel(
                        new BorderLayout(
                                15,
                                0
                        )
                );

        bottomPanel.setOpaque(
                false
        );

        bottomPanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        // =================================================
        // NOTE
        // =================================================

        JLabel note =
                new JLabel(
                        "<html>"
                                + "ABSENT students cannot receive marks. "
                                + "Select a student and click <b>Edit Selected Marks</b> "
                                + "to enter or update marks."
                                + "</html>"
                );

        note.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        note.setForeground(
                PAGE_LIGHT_TEXT
        );


        // =================================================
        // EDIT SELECTED MARKS BUTTON
        // =================================================

        editSelectedMarksButton =
                new JButton(
                        "Edit Selected Marks"
                );

        editSelectedMarksButton.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        editSelectedMarksButton.setForeground(
                Color.WHITE
        );

        editSelectedMarksButton.setBackground(
                new Color(
                        90,
                        90,
                        100
                )
        );

        editSelectedMarksButton.setFocusPainted(
                false
        );

        editSelectedMarksButton.setBorderPainted(
                false
        );

        editSelectedMarksButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        editSelectedMarksButton.setEnabled(
                false
        );

        editSelectedMarksButton.addActionListener(
                e ->
                        editSelectedMarks()
                );


        // =================================================
        // SAVE BUTTON
        // =================================================

        saveButton =
                new JButton(
                        "Save Marks"
                );

        saveButton.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        saveButton.setForeground(
                Color.WHITE
        );

        saveButton.setBackground(
                PAGE_PURPLE
        );

        saveButton.setFocusPainted(
                false
        );

        saveButton.setBorderPainted(
                false
        );

        saveButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        saveButton.setEnabled(
                false
        );

        saveButton.addActionListener(
                e ->
                        saveMarks()
                );


        // =================================================
        // BUTTON PANEL
        // =================================================

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                8,
                                0
                        )
                );

        buttonPanel.setOpaque(
                false
        );

        buttonPanel.add(
                editSelectedMarksButton
        );

        buttonPanel.add(
                saveButton
        );


        bottomPanel.add(
                note,
                BorderLayout.CENTER
        );

        bottomPanel.add(
                buttonPanel,
                BorderLayout.EAST
        );


        page.add(
                bottomPanel
        );


        return page;
    }

    // =========================================================
    // UNIVERSITY BANNER
    // =========================================================

    private JPanel createUniversityBanner() {

        JPanel bannerWrapper = new JPanel(new BorderLayout());

        bannerWrapper.setOpaque(false);

        bannerWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        bannerWrapper.setBorder(
                new EmptyBorder(0, 20, 0, 20)
        );

        JPanel bannerPanel = new JPanel(new BorderLayout());

        bannerPanel.setBackground(NAVY);

        bannerPanel.setBorder(
                new LineBorder(BORDER, 1, true)
        );

        BufferedImage bannerImage =
                getResourceImage("Dsbanner.png");

        if (bannerImage != null) {

            ImagePanel imagePanel = new ImagePanel(
                    bannerImage,
                    ImagePanel.CONTAIN
            );

            imagePanel.setBackground(NAVY);

            imagePanel.setOpaque(true);

            bannerPanel.add(
                    imagePanel,
                    BorderLayout.CENTER
            );

            // -------------------------------------------------
            // DYNAMIC BANNER HEIGHT
            // -------------------------------------------------

            Runnable updateBannerHeight = () -> {

                int width = bannerPanel.getWidth();

                if (width <= 0) {
                    return;
                }

                Insets insets = bannerPanel.getInsets();

                int imageWidth = Math.max(
                        1,
                        width - insets.left - insets.right
                );

                double ratio = bannerImage.getHeight()
                        / (double) bannerImage.getWidth();

                int imageHeight = (int) Math.ceil(
                        imageWidth * ratio
                );

                int requiredHeight = imageHeight
                        + insets.top
                        + insets.bottom;

                Dimension preferred = new Dimension(
                        width,
                        requiredHeight
                );

                if (!preferred.equals(
                        bannerPanel.getPreferredSize())) {

                    bannerPanel.setPreferredSize(preferred);

                    bannerPanel.setMinimumSize(
                            new Dimension(1, requiredHeight)
                    );

                    bannerPanel.revalidate();
                }
            };

            bannerPanel.addComponentListener(
                    new ComponentAdapter() {

                        @Override
                        public void componentResized(
                                ComponentEvent event) {

                            updateBannerHeight.run();
                        }
                    }
            );

            int initialWidth = 1060;

            double ratio = bannerImage.getHeight()
                    / (double) bannerImage.getWidth();

            int initialHeight = (int) Math.ceil(
                    initialWidth * ratio
            );

            bannerPanel.setPreferredSize(
                    new Dimension(initialWidth, initialHeight)
            );

            bannerPanel.setMinimumSize(
                    new Dimension(1, initialHeight)
            );

        } else {

            // -------------------------------------------------
            // FALLBACK BANNER
            // -------------------------------------------------

            JPanel fallback = new JPanel();

            fallback.setLayout(
                    new BoxLayout(fallback, BoxLayout.Y_AXIS)
            );

            fallback.setOpaque(false);

            fallback.setBorder(
                    new EmptyBorder(20, 25, 20, 20)
            );

            JLabel universityName = new JLabel(
                    "KRISTU JAYANTI UNIVERSITY"
            );

            universityName.setFont(
                    new Font("Segoe UI", Font.BOLD, 12)
            );

            universityName.setForeground(GOLD);

            JLabel deemed = new JLabel(
                    "DEEMED TO BE UNIVERSITY"
            );

            deemed.setFont(
                    new Font("Segoe UI", Font.PLAIN, 11)
            );

            deemed.setForeground(WHITE);

            JLabel motto = new JLabel(
                    "Light and Prosperity"
            );

            motto.setFont(
                    new Font("Georgia", Font.BOLD, 29)
            );

            motto.setForeground(WHITE);

            JLabel slogan = new JLabel(
                    "Learn. Grow. Make an impact."
            );

            slogan.setFont(
                    new Font("Segoe UI", Font.PLAIN, 15)
            );

            slogan.setForeground(WHITE);

            fallback.add(universityName);

            fallback.add(Box.createVerticalStrut(4));

            fallback.add(deemed);

            fallback.add(Box.createVerticalStrut(8));

            fallback.add(motto);

            fallback.add(Box.createVerticalStrut(5));

            fallback.add(slogan);

            bannerPanel.add(
                    fallback,
                    BorderLayout.CENTER
            );

            bannerPanel.setPreferredSize(
                    new Dimension(1060, 170)
            );

            bannerPanel.setMinimumSize(
                    new Dimension(1, 150)
            );
        }

        bannerPanel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        Integer.MAX_VALUE
                )
        );

        bannerWrapper.add(
                bannerPanel,
                BorderLayout.CENTER
        );

        return bannerWrapper;
    }

    // =====================================================
    // LOAD ASSIGNED EXAMS
    // =====================================================

    private void loadAssignedExams() {

        FacultyDAO facultyDAO =
                new FacultyDAO();

        int facultyId =
                facultyDAO.getFacultyIdByUsername(
                        username
                );


        if (facultyId == -1) {

            showError(
                    "Faculty account could not be found."
            );

            setControlsEnabled(
                    false
            );

            return;
        }


        ExamDAO examDAO =
                new ExamDAO();

        List<Exam> exams =
                examDAO.getAssignedExamsByFacultyId(
                        facultyId
                );


        examCombo.removeAllItems();


        for (Exam exam : exams) {

            /*
             * Faculty marks are only for physical
             * Semester Examinations.
             */

            if (
                    !"Semester Examination"
                            .equalsIgnoreCase(
                                    exam.getExamType()
                            )
            ) {

                continue;
            }


            examCombo.addItem(
                    new ExamItem(
                            exam
                    )
            );


            if (
                    examCombo.getItemCount()
                            == 0
            ) {

                examInfoLabel.setText(
                        "No assigned Semester Examinations are available."
                );

                attendanceInfoLabel.setText(
                        ""
                );

                setControlsEnabled(
                        false
                );

            } else {

                setControlsEnabled(
                        true
                );

                loadStudentsForSelectedExam();
            }
        }
    }


    // =====================================================
    // LOAD STUDENTS
    // =====================================================

    private void loadStudentsForSelectedExam() {

        tableModel.setRowCount(
                0
        );

        studentIds.clear();

        attendanceStatuses.clear();

        attendanceComplete = false;


        /*
         * Clear any previous selection.
         */

        studentTable.clearSelection();


        ExamItem exam =
                (ExamItem)
                        examCombo.getSelectedItem();


        if (exam == null) {

            updateEditButtonState();

            return;
        }


        examInfoLabel.setText(
                "Course: "
                        + exam.getCourseCode()
                        + " - "
                        + exam.getCourseName()
                        + "    |    Exam Date: "
                        + exam.getExamDate()
                        + "    |    Total Marks: "
                        + SEMESTER_EXAM_TOTAL_MARKS
        );


        /*
         * IMPORTANT:
         *
         * s.student_id is still fetched internally
         * because ResultDAO needs it.
         *
         * s.student_code is fetched for display.
         */

        String sql = """
                SELECT
                    s.student_id,
                    s.student_code,
                    s.name,
                    ea.status,
                    r.score,
                    r.verification_status
                FROM exam_registrations er
                JOIN students s
                    ON er.student_id = s.student_id
                LEFT JOIN exam_attendance ea
                    ON ea.exam_id = er.exam_id
                    AND ea.student_id = er.student_id
                LEFT JOIN results r
                    ON r.exam_id = er.exam_id
                    AND r.student_id = er.student_id
                WHERE er.exam_id = ?
                ORDER BY s.name
                """;


        int present = 0;

        int absent = 0;

        int notRecorded = 0;


        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setInt(
                    1,
                    exam.getExamId()
            );


            try (
                    ResultSet rs =
                            statement.executeQuery()
            ) {

                while (rs.next()) {

                    int studentId =
                            rs.getInt(
                                    "student_id"
                            );


                    String studentCode =
                            rs.getString(
                                    "student_code"
                            );


                    String name =
                            rs.getString(
                                    "name"
                            );


                    String attendance =
                            rs.getString(
                                    "status"
                            );


                    if (
                            attendance == null
                    ) {

                        attendance =
                                "NOT RECORDED";

                        notRecorded++;

                    } else if (
                            "PRESENT"
                                    .equalsIgnoreCase(
                                            attendance
                                    )
                    ) {

                        present++;

                    } else if (
                            "ABSENT"
                                    .equalsIgnoreCase(
                                            attendance
                                    )
                    ) {

                        absent++;
                    }


                    Integer score =
                            null;

                    String resultStatus =
                            null;


                    /*
                     * Marks are relevant only for
                     * PRESENT students.
                     */

                    if (
                            "PRESENT"
                                    .equalsIgnoreCase(
                                            attendance
                                    )
                    ) {

                        score =
                                (Integer)
                                        rs.getObject(
                                                "score"
                                        );

                        resultStatus =
                                rs.getString(
                                        "verification_status"
                                );
                    }


                    studentIds.add(
                            studentId
                    );

                    attendanceStatuses.add(
                            attendance
                    );


                    String displayResultStatus;


                    if (
                            "ABSENT"
                                    .equalsIgnoreCase(
                                            attendance
                                    )
                    ) {

                        displayResultStatus =
                                "—";

                    } else if (
                            resultStatus == null
                    ) {

                        displayResultStatus =
                                "NO MARKS";

                    } else {

                        displayResultStatus =
                                resultStatus;
                    }


                    tableModel.addRow(
                            new Object[]{
                                    studentCode,
                                    name,
                                    attendance,
                                    score,
                                    SEMESTER_EXAM_TOTAL_MARKS,
                                    displayResultStatus
                            }
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showError(
                    "Unable to load registered students.\n\n"
                            + e.getMessage()
            );

            return;
        }


        attendanceInfoLabel.setText(
                "Attendance: Present "
                        + present
                        + " | Absent "
                        + absent
                        + " | Not Recorded "
                        + notRecorded
        );


        /*
         * Attendance is complete when every registered
         * student has either PRESENT or ABSENT.
         *
         * An empty registration list is not complete.
         */

        attendanceComplete =
                notRecorded == 0
                        && !studentIds.isEmpty();


        saveButton.setEnabled(
                attendanceComplete
        );


        if (!attendanceComplete) {

            saveButton.setToolTipText(
                    "Attendance must be recorded for every registered student before marks can be uploaded."
            );

        } else {

            saveButton.setToolTipText(
                    null
            );
        }


        updateEditButtonState();

        studentTable.repaint();
    }


    // =====================================================
    // UPDATE EDIT BUTTON STATE
    // =====================================================

    private void updateEditButtonState() {

        if (
                editSelectedMarksButton == null
        ) {

            return;
        }


        int selectedRow =
                studentTable == null
                        ? -1
                        : studentTable.getSelectedRow();


        /*
         * No selected student.
         */

        if (
                selectedRow == -1
                        || !attendanceComplete
        ) {

            editSelectedMarksButton.setEnabled(
                    false
            );

            editSelectedMarksButton.setBackground(
                    new Color(
                            90,
                            90,
                            100
                    )
            );

            return;
        }


        int modelRow =
                studentTable
                        .convertRowIndexToModel(
                                selectedRow
                        );


        /*
         * Only PRESENT students can be edited.
         */

        boolean present =
                modelRow
                        < attendanceStatuses.size()
                        &&
                        "PRESENT"
                                .equalsIgnoreCase(
                                        attendanceStatuses.get(
                                                modelRow
                                        )
                                );


        editSelectedMarksButton.setEnabled(
                present
        );


        if (present) {

            editSelectedMarksButton.setBackground(
                    PAGE_PURPLE
            );

        } else {

            editSelectedMarksButton.setBackground(
                    new Color(
                            90,
                            90,
                            100
                    )
            );
        }
    }


    // =====================================================
    // EDIT SELECTED MARKS
    // =====================================================

    private void editSelectedMarks() {

        /*
         * Make sure attendance is complete.
         */

        if (!attendanceComplete) {

            showError(
                    "Attendance must be recorded for every registered student before marks can be uploaded."
            );

            return;
        }


        int selectedRow =
                studentTable.getSelectedRow();


        /*
         * No student selected.
         */

        if (
                selectedRow == -1
        ) {

            showError(
                    "Please select a student first."
            );

            return;
        }


        int modelRow =
                studentTable
                        .convertRowIndexToModel(
                                selectedRow
                        );


        /*
         * Make sure row index is valid.
         */

        if (
                modelRow < 0
                        || modelRow >= tableModel.getRowCount()
        ) {

            return;
        }


        String attendance =
                attendanceStatuses.get(
                        modelRow
                );


        /*
         * ABSENT students cannot receive marks.
         */

        if (
                !"PRESENT"
                        .equalsIgnoreCase(
                                attendance
                        )
        ) {

            showError(
                    "Absent students cannot receive marks."
            );

            return;
        }


        String studentCode =
                String.valueOf(
                        tableModel.getValueAt(
                                modelRow,
                                0
                        )
                );


        String studentName =
                String.valueOf(
                        tableModel.getValueAt(
                                modelRow,
                                1
                        )
                );


        Object existingValue =
                tableModel.getValueAt(
                        modelRow,
                        3
                );


        String currentMarks =
                existingValue == null
                        ? ""
                        : existingValue.toString();


        // =================================================
        // EDIT DIALOG
        // =================================================

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        panel.setBorder(
                new EmptyBorder(
                        10,
                        10,
                        5,
                        10
                )
                );


        JLabel label =
                new JLabel(
                        "<html>"
                                + "<b>Student:</b> "
                                + studentCode
                                + " - "
                                + studentName
                                + "<br>"
                                + "<br>"
                                + "Enter marks out of "
                                + SEMESTER_EXAM_TOTAL_MARKS
                                + ":"
                                + "</html>"
                );


        JTextField marksField =
                new JTextField(
                        currentMarks,
                        12
                );


        marksField.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                )
                );


        panel.add(
                label,
                BorderLayout.NORTH
        );

        panel.add(
                marksField,
                BorderLayout.CENTER
        );


        int result =
                JOptionPane.showConfirmDialog(
                        this,
                        panel,
                        "Edit Marks",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );


        if (
                result
                        != JOptionPane.OK_OPTION
        ) {

            return;
        }


        String entered =
                marksField.getText()
                        .trim();


        if (entered.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter marks.",
                    "Edit Marks",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        int score;


        try {

            score =
                    Integer.parseInt(
                            entered
                    );

        } catch (
                NumberFormatException e
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Marks must be a whole number.",
                    "Edit Marks",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        /*
         * Semester examination is fixed at 80 marks.
         */

        if (
                score < 0
                        || score
                        > SEMESTER_EXAM_TOTAL_MARKS
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Marks must be between 0 and "
                            + SEMESTER_EXAM_TOTAL_MARKS
                            + ".",
                    "Edit Marks",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        /*
         * Update only the table.
         *
         * Database is updated only when the faculty
         * clicks Save Marks.
         */

        tableModel.setValueAt(
                score,
                modelRow,
                3
        );


        /*
         * Any newly entered/changed mark is considered
         * pending until Admin verifies it.
         */

        tableModel.setValueAt(
                "PENDING",
                modelRow,
                5
        );


        studentTable.repaint();
    }


    // =====================================================
    // SAVE MARKS
    // =====================================================

    private void saveMarks() {

        ExamItem exam =
                (ExamItem)
                        examCombo.getSelectedItem();


        if (
                exam == null
                        || studentIds.isEmpty()
        ) {

            showError(
                    "No exam or registered students are available."
            );

            return;
        }


        /*
         * Second validation:
         * never rely only on the disabled button.
         */

        for (
                String attendance :
                attendanceStatuses
        ) {

            if (
                    !"PRESENT"
                            .equalsIgnoreCase(
                                    attendance
                            )
                            && !"ABSENT"
                            .equalsIgnoreCase(
                                    attendance
                            )
            ) {

                showError(
                        "Attendance must be recorded for every registered student before marks can be uploaded."
                );

                return;
            }
        }


        List<MarkEntry> entries =
                new ArrayList<>();


        for (
                int row = 0;
                row < tableModel.getRowCount();
                row++
        ) {

            String attendance =
                    attendanceStatuses.get(
                            row
                    );


            /*
             * ABSENT students receive no marks.
             */

            if (
                    "ABSENT"
                            .equalsIgnoreCase(
                                    attendance
                            )
            ) {

                continue;
            }


            Object value =
                    tableModel.getValueAt(
                            row,
                            3
                    );


            /*
             * Every PRESENT student must have marks.
             */

            if (
                    value == null
                            || value.toString()
                            .trim()
                            .isEmpty()
            ) {

                showError(
                        "Please enter marks for every PRESENT student."
                );

                return;
            }


            int score;


            try {

                score =
                        Integer.parseInt(
                                value.toString()
                                        .trim()
                        );

            } catch (
                    NumberFormatException e
            ) {

                showError(
                        "Marks must be whole numbers."
                );

                return;
            }


            /*
             * Validate marks.
             */

            if (
                    score < 0
                            || score
                            > SEMESTER_EXAM_TOTAL_MARKS
            ) {

                showError(
                        "Invalid marks for "
                                + tableModel.getValueAt(
                                row,
                                1
                        )
                                + ".\nMarks must be between 0 and "
                                + SEMESTER_EXAM_TOTAL_MARKS
                                + "."
                );

                return;
            }


            entries.add(
                    new MarkEntry(
                            studentIds.get(row),
                            score
                    )
            );
        }


        if (
                entries.isEmpty()
        ) {

            showError(
                    "There are no PRESENT students to receive marks."
            );

            return;
        }


        // =================================================
        // SAVE TO DATABASE
        // =================================================

        ResultDAO resultDAO =
                new ResultDAO();


        for (
                MarkEntry entry :
                entries
        ) {

            boolean saved =
                    resultDAO.saveResult(
                            entry.studentId,
                            exam.getExamId(),
                            entry.score,
                            SEMESTER_EXAM_TOTAL_MARKS
                    );


            if (!saved) {

                showError(
                        "Marks could not be saved for student ID "
                                + entry.studentId
                                + ".\n"
                                + "The result was not accepted."
                );

                loadStudentsForSelectedExam();

                return;
            }
        }


        JOptionPane.showMessageDialog(
                this,
                "Marks saved successfully.\n\n"
                        + "All submitted marks are now PENDING "
                        + "and require Admin verification.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
        );


        loadStudentsForSelectedExam();
    }


    // =====================================================
    // ENABLE / DISABLE CONTROLS
    // =====================================================

    private void setControlsEnabled(
            boolean enabled
    ) {

        examCombo.setEnabled(
                enabled
        );

        studentTable.setEnabled(
                enabled
        );

        saveButton.setEnabled(
                enabled
                        && attendanceComplete
        );

        editSelectedMarksButton.setEnabled(
                false
        );
    }


    // =====================================================
    // ERROR MESSAGE
    // =====================================================

    private void showError(
            String message
    ) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Upload Marks",
                JOptionPane.ERROR_MESSAGE
        );
    }


    // =====================================================
    // NAVIGATION
    // =====================================================

    private void openFacultyHome() {

        new FacultyHomePage(username).setVisible(true);

        dispose();
    }

    private void openDashboard() {

        new FacultyDashboard(username).setVisible(true);

        dispose();
    }

    private void openAssignedExams() {

        new FacultyAssignedExamsFrame(username).setVisible(true);

        dispose();
    }

    private void openAttendance() {

        new FacultyAttendanceFrame(username).setVisible(true);

        dispose();
    }

    private void openUploadMarks() {

        // Already on the Upload Marks page.
        selectNavigationButton(uploadMarksButton);
    }

    private void openProfile() {

        new AccountDetailsFrame(
                username,
                "FACULTY",
                this
        ).setVisible(true);

        setVisible(false);
    }

    // =====================================================
    // LOGOUT
    // =====================================================

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {

            new LoginFrame().setVisible(true);

            dispose();
        }
    }

    // =========================================================
    // IMAGE LOADING
    // =========================================================

    private BufferedImage getResourceImage(String filename) {

        URL resource = getClass().getResource(
                "/images/" + filename
        );

        if (resource != null) {

            try {

                return ImageIO.read(resource);

            } catch (IOException exception) {

                System.err.println(
                        "Unable to read resource image: " + filename
                );
            }
        }

        File file = Path.of(
                IMAGE_DIRECTORY,
                filename
        ).toFile();

        if (!file.isFile()) {
            return null;
        }

        try {

            return ImageIO.read(file);

        } catch (IOException exception) {

            System.err.println(
                    "Unable to read image: " + filename
            );

            return null;
        }
    }

    // =========================================================
    // IMAGE PANEL
    // =========================================================

    private static class ImagePanel extends JPanel {

        private static final int COVER = 1;
        private static final int CONTAIN = 2;

        private final BufferedImage image;

        private final int mode;

        private ImagePanel(
                BufferedImage image,
                int mode
        ) {

            this.image = image;

            this.mode = mode;

            setBackground(NAVY);

            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            if (image == null) {
                return;
            }

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            int width = getWidth();

            int height = getHeight();

            if (width <= 0 || height <= 0) {

                g2.dispose();

                return;
            }

            double scaleX = width / (double) image.getWidth();

            double scaleY = height / (double) image.getHeight();

            double scale = mode == CONTAIN
                    ? Math.min(scaleX, scaleY)
                    : Math.max(scaleX, scaleY);

            int scaledWidth = (int) Math.round(
                    image.getWidth() * scale
            );

            int scaledHeight = (int) Math.round(
                    image.getHeight() * scale
            );

            int x = (width - scaledWidth) / 2;

            int y = (height - scaledHeight) / 2;

            g2.drawImage(
                    image,
                    x,
                    y,
                    scaledWidth,
                    scaledHeight,
                    this
            );

            g2.dispose();
        }
    }


    // =====================================================
    // EXAM ITEM
    // =====================================================

    private static class ExamItem {

        private final Exam exam;

        private final String courseCode;

        private final String courseName;


        ExamItem(
                Exam exam
        ) {

            this.exam =
                    exam;


            this.courseCode =
                    getCourseCode(
                            exam.getCourseId()
                    );


            this.courseName =
                    getCourseName(
                            exam.getCourseId()
                    );
        }


        private static String getCourseCode(
                int courseId
        ) {

            String sql = """
                    SELECT course_code
                    FROM courses
                    WHERE course_id = ?
                    """;


            try (
                    Connection connection =
                            DBConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(
                                    sql
                            )
            ) {

                statement.setInt(
                        1,
                        courseId
                );


                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    if (rs.next()) {

                        return rs.getString(
                                "course_code"
                        );
                    }
                }

            } catch (SQLException e) {

                e.printStackTrace();
            }


            return "N/A";
        }


        private static String getCourseName(
                int courseId
        ) {

            String sql = """
                    SELECT course_name
                    FROM courses
                    WHERE course_id = ?
                    """;


            try (
                    Connection connection =
                            DBConnection.getConnection();

                    PreparedStatement statement =
                            connection.prepareStatement(
                                    sql
                            )
            ) {

                statement.setInt(
                        1,
                        courseId
                );


                try (
                        ResultSet rs =
                                statement.executeQuery()
                ) {

                    if (rs.next()) {

                        return rs.getString(
                                "course_name"
                        );
                    }
                }

            } catch (SQLException e) {

                e.printStackTrace();
            }


            return "Unknown Course";
        }


        int getExamId() {

            return exam.getExamId();
        }


        String getCourseCode() {

            return courseCode;
        }


        String getCourseName() {

            return courseName;
        }


        LocalDate getExamDate() {

            return exam.getExamDate();
        }


        int getTotalMarks() {

            return SEMESTER_EXAM_TOTAL_MARKS;
        }


        Exam getExam() {

            return exam;
        }


        @Override
        public String toString() {

            return exam.getExamName()
                    + "  |  "
                    + courseCode
                    + "  |  "
                    + exam.getExamDate()
                    + "  |  "
                    + SEMESTER_EXAM_TOTAL_MARKS
                    + " marks";
        }
    }


    // =====================================================
    // MARK ENTRY
    // =====================================================

    private static class MarkEntry {

        private final int studentId;

        private final int score;


        MarkEntry(
                int studentId,
                int score
        ) {

            this.studentId =
                    studentId;

            this.score =
                    score;
        }
    }


    // =====================================================
    // MAIN
    // =====================================================

    public static void main(
            String[] args
    ) {

        FlatLightLaf.setup();


        SwingUtilities.invokeLater(
                () ->
                        new FacultyUploadMarksFrame(
                                "faculty1"
                        ).setVisible(true)
        );
    }
}