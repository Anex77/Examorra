package com.examoraa.ui;

import com.examoraa.dao.ExamAttendanceDAO;
import com.examoraa.dao.ExamDAO;
import com.examoraa.dao.FacultyDAO;
import com.examoraa.model.Exam;
import com.examoraa.model.ExamAttendance;
import com.examoraa.model.Student;
import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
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
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FacultyAttendanceFrame extends JFrame {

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

    // ==================================================
    // EXISTING PAGE-SPECIFIC COLOURS AND DATA
    // ==================================================

    private final Color PAGE_PURPLE =
            new Color(108, 62, 210);

    private final Color DARK_TEXT =
            new Color(30, 35, 60);

    private final Color LIGHT_TEXT =
            new Color(100, 105, 130);

    private final Color PAGE_BACKGROUND =
            new Color(247, 247, 251);

    private final Color PAGE_BORDER =
            new Color(232, 232, 238);

    private final Color LIGHT_PURPLE =
            new Color(245, 241, 255);

    private final String username;

    private final FacultyDAO facultyDAO;
    private final ExamDAO examDAO;
    private final ExamAttendanceDAO attendanceDAO;

    private JComboBox<ExamItem> examComboBox;

    private JPanel studentsPanel;

    private JButton saveButton;

    private final Map<Integer, ButtonGroup> attendanceGroups =
            new HashMap<>();

    private final Map<Integer, JRadioButton> presentButtons =
            new HashMap<>();

    private final Map<Integer, JRadioButton> absentButtons =
            new HashMap<>();

    private List<Student> currentStudents;

    private Exam selectedExam;

    // =========================================================
    // SIDEBAR FIELDS
    // =========================================================

    private JPanel sidebarPanel;

    private JButton homeButton;
    private JButton dashboardButton;
    private JButton assignedExamsButton;
    private JButton attendanceButton;
    private JButton uploadMarksButton;
    private JButton profileButton;

    private boolean sidebarVisible = true;

    // ==================================================
    // CONSTRUCTOR
    // ==================================================

    public FacultyAttendanceFrame(String username) {

        this.username = username;

        facultyDAO = new FacultyDAO();
        examDAO = new ExamDAO();
        attendanceDAO = new ExamAttendanceDAO();

        setTitle("Examorra - Manage Attendance");

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setMinimumSize(new Dimension(1050, 700));
        setSize(1400, 900);

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        buildInterface();

        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLocationRelativeTo(null);


        // ==================================================
        // LOAD EXAMS
        // ==================================================

        loadAssignedExams();
    }


    // ==================================================
    // BUILD INTERFACE
    // ==================================================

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
                true,
                this::openAttendance
        );

        uploadMarksButton = createNavigationButton(
                "▥",
                "Upload Marks",
                false,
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

        JLabel title = new JLabel("MANAGE ATTENDANCE");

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

    // ==================================================
    // MAIN CONTENT
    // ==================================================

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

        // ==================================================
        // HEADING
        // ==================================================

        JLabel headingLabel =
                new JLabel("Exam Attendance");

        headingLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        28
                )
        );

        headingLabel.setForeground(DARK_TEXT);

        headingLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        JLabel subtitleLabel =
                new JLabel(
                        "Select an assigned exam and mark attendance for registered students."
                );

        subtitleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                )
        );

        subtitleLabel.setForeground(LIGHT_TEXT);

        subtitleLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        page.add(headingLabel);

        page.add(
                Box.createVerticalStrut(5)
        );

        page.add(subtitleLabel);

        page.add(
                Box.createVerticalStrut(18)
        );


        // ==================================================
        // EXAM SELECTION CARD
        // ==================================================

        JPanel selectionCard =
                new JPanel(new BorderLayout(20, 0));

        selectionCard.setBackground(Color.WHITE);

        selectionCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                PAGE_BORDER
                        ),
                        new EmptyBorder(
                                14,
                                18,
                                14,
                                18
                        )
                )
        );

        selectionCard.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        72
                )
        );

        selectionCard.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        // ==================================================
        // SELECTION INFO
        // ==================================================

        JPanel selectionInfo =
                new JPanel();

        selectionInfo.setLayout(
                new BoxLayout(
                        selectionInfo,
                        BoxLayout.Y_AXIS
                )
        );

        selectionInfo.setBackground(
                Color.WHITE
        );


        JLabel selectLabel =
                new JLabel("Select Exam");

        selectLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        14
                )
        );

        selectLabel.setForeground(
                DARK_TEXT
        );


        JLabel selectHint =
                new JLabel(
                        "Choose one of your assigned exams."
                );

        selectHint.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        selectHint.setForeground(
                LIGHT_TEXT
        );


        selectionInfo.add(selectLabel);

        selectionInfo.add(
                Box.createVerticalStrut(3)
        );

        selectionInfo.add(selectHint);


        // ==================================================
        // COMBO BOX
        // ==================================================

        examComboBox =
                new JComboBox<>();

        examComboBox.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        examComboBox.setPreferredSize(
                new Dimension(
                        430,
                        36
                )
        );

        examComboBox.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );


        selectionCard.add(
                selectionInfo,
                BorderLayout.WEST
        );

        selectionCard.add(
                examComboBox,
                BorderLayout.CENTER
        );


        page.add(selectionCard);

        page.add(
                Box.createVerticalStrut(15)
        );


        // ==================================================
        // STUDENTS SECTION
        // ==================================================

        JPanel studentsContainer =
                new JPanel(new BorderLayout());

        studentsContainer.setBackground(
                Color.WHITE
        );

        studentsContainer.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                PAGE_BORDER
                        ),
                        new EmptyBorder(
                                10,
                                12,
                                10,
                                12
                        )
                )
        );

        studentsContainer.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        // ==================================================
        // STUDENTS TITLE
        // ==================================================

        JLabel studentsTitle =
                new JLabel(
                        "Registered Students"
                );

        studentsTitle.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        15
                )
        );

        studentsTitle.setForeground(
                DARK_TEXT
        );

        studentsContainer.add(
                studentsTitle,
                BorderLayout.NORTH
        );


        // ==================================================
        // STUDENTS PANEL
        // ==================================================

        studentsPanel =
                new JPanel(new BorderLayout());

        studentsPanel.setBackground(
                Color.WHITE
        );


        JLabel initialMessage =
                new JLabel(
                        "Select an exam to load registered students."
                );

        initialMessage.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                )
        );

        initialMessage.setForeground(
                LIGHT_TEXT
        );

        initialMessage.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        studentsPanel.add(
                initialMessage,
                BorderLayout.CENTER
        );


        studentsContainer.add(
                studentsPanel,
                BorderLayout.CENTER
        );


        // ==================================================
        // FIXED HEIGHT STUDENT SECTION
        // ==================================================

        studentsContainer.setPreferredSize(
                new Dimension(
                        990,
                        315
                )
        );

        studentsContainer.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        315
                )
        );


        page.add(
                studentsContainer
        );


        // ==================================================
        // SAVE BUTTON
        // ==================================================

        JPanel savePanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                0,
                                0
                        )
                );

        savePanel.setBackground(
                BACKGROUND
        );

        savePanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        savePanel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        55
                )
        );


        saveButton =
                new JButton(
                        "SAVE ATTENDANCE"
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

        saveButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        saveButton.setPreferredSize(
                new Dimension(
                        190,
                        40
                )
        );

        saveButton.setEnabled(false);

        saveButton.addActionListener(
                e -> saveAttendance()
        );


        savePanel.add(saveButton);

        page.add(
                Box.createVerticalStrut(8)
        );

        page.add(savePanel);


        // ==================================================
        // EXAM COMBO ACTION
        // ==================================================

        examComboBox.addActionListener(
                e -> {

                    if (
                            examComboBox.getSelectedIndex()
                                    >= 0
                    ) {

                        ExamItem item =
                                (ExamItem)
                                        examComboBox
                                                .getSelectedItem();

                        if (item != null) {

                            loadStudents(
                                    item.getExam()
                            );
                        }
                    }
                }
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

    // ==================================================
    // LOAD ASSIGNED EXAMS
    // ==================================================

    private void loadAssignedExams() {

        int facultyId =
                facultyDAO
                        .getFacultyIdByUsername(
                                username
                        );

        if (facultyId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Faculty account could not be found.",
                    "Examorra",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }


        List<Exam> exams =
                examDAO
                        .getAssignedExamsByFacultyId(
                                facultyId
                        );


        examComboBox.removeAllItems();


        if (exams.isEmpty()) {

            examComboBox.addItem(
                    new ExamItem(
                            null,
                            "No assigned exams"
                    )
            );

            examComboBox.setEnabled(false);

            return;
        }


        examComboBox.setEnabled(true);


        for (Exam exam : exams) {

            examComboBox.addItem(
                    new ExamItem(
                            exam,
                            exam.getExamName()
                    )
            );
        }
    }


    // ==================================================
    // LOAD REGISTERED STUDENTS
    // ==================================================

    private void loadStudents(Exam exam) {

        selectedExam = exam;

        attendanceGroups.clear();

        presentButtons.clear();

        absentButtons.clear();


        studentsPanel.removeAll();


        if (exam == null) {

            studentsPanel.add(
                    new JLabel(
                            "No exam selected."
                    ),
                    BorderLayout.CENTER
            );

            saveButton.setEnabled(false);

            studentsPanel.revalidate();

            studentsPanel.repaint();

            return;
        }


        currentStudents =
                examDAO
                        .getRegisteredStudentsByExamId(
                                exam.getExamId()
                        );


        if (currentStudents.isEmpty()) {

            JLabel emptyLabel =
                    new JLabel(
                            "No students are registered for this exam."
                    );

            emptyLabel.setFont(
                    new Font(
                            "SansSerif",
                            Font.PLAIN,
                            14
                    )
            );

            emptyLabel.setForeground(
                    LIGHT_TEXT
            );

            emptyLabel.setHorizontalAlignment(
                    SwingConstants.CENTER
            );

            studentsPanel.add(
                    emptyLabel,
                    BorderLayout.CENTER
            );

            saveButton.setEnabled(false);

            studentsPanel.revalidate();

            studentsPanel.repaint();

            return;
        }


        JPanel tablePanel =
                new JPanel();

        tablePanel.setLayout(
                new BoxLayout(
                        tablePanel,
                        BoxLayout.Y_AXIS
                )
        );

        tablePanel.setBackground(
                Color.WHITE
        );


        // ==================================================
        // TABLE HEADER
        // ==================================================

        JPanel headerRow =
                createStudentRow(
                        "Student ID",
                        "Student Name",
                        "Attendance",
                        true
                );

        tablePanel.add(headerRow);


        // ==================================================
        // EXISTING ATTENDANCE
        // ==================================================

        List<ExamAttendance> existingAttendance =
                attendanceDAO
                        .getAttendanceByExamId(
                                exam.getExamId()
                        );


        Map<Integer, ExamAttendance>
                attendanceMap =
                new HashMap<>();


        for (
                ExamAttendance attendance
                : existingAttendance
        ) {

            attendanceMap.put(
                    attendance.getStudentId(),
                    attendance
            );
        }


        // ==================================================
        // STUDENT ROWS
        // ==================================================

        for (
                Student student
                : currentStudents
        ) {

            JPanel row =
                    createStudentAttendanceRow(
                            student
                    );

            ExamAttendance attendance =
                    attendanceMap.get(
                            student.getStudentId()
                    );


            // ==================================================
            // LOAD EXISTING STATUS
            // ==================================================

            if (attendance != null) {

                if (
                        "PRESENT".equalsIgnoreCase(
                                attendance.getStatus()
                        )
                ) {

                    presentButtons
                            .get(
                                    student.getStudentId()
                            )
                            .setSelected(true);

                } else if (
                        "ABSENT".equalsIgnoreCase(
                                attendance.getStatus()
                        )
                ) {

                    absentButtons
                            .get(
                                    student.getStudentId()
                            )
                            .setSelected(true);
                }
            }


            tablePanel.add(row);
        }


        JScrollPane tableScrollPane =
                new JScrollPane(
                        tablePanel
                );

        tableScrollPane.setBorder(null);

        tableScrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants
                        .HORIZONTAL_SCROLLBAR_NEVER
        );

        tableScrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants
                        .VERTICAL_SCROLLBAR_AS_NEEDED
        );

        tableScrollPane.getVerticalScrollBar()
                .setUnitIncrement(12);


        studentsPanel.add(
                tableScrollPane,
                BorderLayout.CENTER
        );


        saveButton.setEnabled(true);


        studentsPanel.revalidate();

        studentsPanel.repaint();
    }


    // ==================================================
    // CREATE HEADER / STUDENT ROW
    // ==================================================

    private JPanel createStudentRow(
            String firstColumn,
            String secondColumn,
            String thirdColumn,
            boolean header
    ) {

        JPanel row =
                new JPanel(
                        new GridBagLayout()
                );

        row.setBackground(
                header
                        ? LIGHT_PURPLE
                        : Color.WHITE
        );

        row.setBorder(
                BorderFactory.createMatteBorder(
                        0,
                        0,
                        1,
                        0,
                        PAGE_BORDER
                )
        );

        row.setPreferredSize(
                new Dimension(
                        900,
                        42
                )
        );

        row.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        42
                )
        );


        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.fill =
                GridBagConstraints.HORIZONTAL;

        gbc.insets =
                new Insets(
                        4,
                        10,
                        4,
                        10
                );


        // ==================================================
        // STUDENT ID
        // ==================================================

        gbc.gridx = 0;

        gbc.gridy = 0;

        gbc.weightx = 0.15;

        JLabel firstLabel =
                new JLabel(
                        firstColumn
                );

        firstLabel.setFont(
                new Font(
                        "SansSerif",
                        header
                                ? Font.BOLD
                                : Font.PLAIN,
                        13
                )
        );

        firstLabel.setForeground(
                DARK_TEXT
        );

        row.add(
                firstLabel,
                gbc
        );


        // ==================================================
        // STUDENT NAME
        // ==================================================

        gbc.gridx = 1;

        gbc.weightx = 0.45;

        JLabel secondLabel =
                new JLabel(
                        secondColumn
                );

        secondLabel.setFont(
                new Font(
                        "SansSerif",
                        header
                                ? Font.BOLD
                                : Font.PLAIN,
                        13
                )
        );

        secondLabel.setForeground(
                DARK_TEXT
        );

        row.add(
                secondLabel,
                gbc
        );


        // ==================================================
        // ATTENDANCE
        // ==================================================

        gbc.gridx = 2;

        gbc.weightx = 0.40;

        JLabel thirdLabel =
                new JLabel(
                        thirdColumn
                );

        thirdLabel.setFont(
                new Font(
                        "SansSerif",
                        header
                                ? Font.BOLD
                                : Font.PLAIN,
                        13
                )
        );

        thirdLabel.setForeground(
                DARK_TEXT
        );

        row.add(
                thirdLabel,
                gbc
        );


        return row;
    }


    // ==================================================
    // CREATE STUDENT ATTENDANCE ROW
    // ==================================================

    private JPanel createStudentAttendanceRow(
            Student student
    ) {

        JPanel row =
                createStudentRow(
                        String.valueOf(
                                student.getStudentId()
                        ),
                        student.getName(),
                        "",
                        false
                );


        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.fill =
                GridBagConstraints.HORIZONTAL;

        gbc.insets =
                new Insets(
                        4,
                        10,
                        4,
                        10
                );

        gbc.gridx = 2;

        gbc.gridy = 0;

        gbc.weightx = 0.40;


        JPanel attendancePanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                15,
                                0
                        )
                );

        attendancePanel.setBackground(
                Color.WHITE
        );


        // ==================================================
        // PRESENT
        // ==================================================

        JRadioButton presentButton =
                new JRadioButton(
                        "Present"
                );

        presentButton.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        presentButton.setBackground(
                Color.WHITE
        );

        presentButton.setForeground(
                DARK_TEXT
        );

        presentButton.setFocusPainted(
                false
        );


        // ==================================================
        // ABSENT
        // ==================================================

        JRadioButton absentButton =
                new JRadioButton(
                        "Absent"
                );

        absentButton.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        absentButton.setBackground(
                Color.WHITE
        );

        absentButton.setForeground(
                DARK_TEXT
        );

        absentButton.setFocusPainted(
                false
        );


        // ==================================================
        // RADIO BUTTON GROUP
        // ==================================================

        ButtonGroup group =
                new ButtonGroup();

        group.add(presentButton);

        group.add(absentButton);


        attendanceGroups.put(
                student.getStudentId(),
                group
        );

        presentButtons.put(
                student.getStudentId(),
                presentButton
        );

        absentButtons.put(
                student.getStudentId(),
                absentButton
        );


        attendancePanel.add(
                presentButton
        );

        attendancePanel.add(
                absentButton
        );


        row.add(
                attendancePanel,
                gbc
        );


        return row;
    }


    // ==================================================
    // SAVE ATTENDANCE
    // ==================================================

    private void saveAttendance() {

        if (selectedExam == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an exam first.",
                    "Examorra",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        if (
                currentStudents == null
                        || currentStudents.isEmpty()
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "There are no registered students for this exam.",
                    "Examorra",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }


        LocalDate attendanceDate =
                selectedExam.getExamDate();


        // ==================================================
        // VALIDATE FIRST
        // ==================================================

        for (
                Student student
                : currentStudents
        ) {

            int studentId =
                    student.getStudentId();


            JRadioButton presentButton =
                    presentButtons.get(
                            studentId
                    );

            JRadioButton absentButton =
                    absentButtons.get(
                            studentId
                    );


            if (
                    presentButton == null
                            || absentButton == null
                            || (
                            !presentButton.isSelected()
                                    && !absentButton.isSelected()
                    )
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select Present or Absent for every student.",
                        "Incomplete Attendance",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }
        }


        // ==================================================
        // SAVE ALL RECORDS
        // ==================================================

        boolean allSaved = true;


        for (
                Student student
                : currentStudents
        ) {

            int studentId =
                    student.getStudentId();


            JRadioButton presentButton =
                    presentButtons.get(
                            studentId
                    );


            String status =
                    presentButton.isSelected()
                            ? "PRESENT"
                            : "ABSENT";


            boolean saved =
                    attendanceDAO.saveAttendance(
                            selectedExam.getExamId(),
                            studentId,
                            status,
                            attendanceDate
                    );


            if (!saved) {

                allSaved = false;

                break;
            }
        }


        // ==================================================
        // RESULT
        // ==================================================

        if (allSaved) {

            JOptionPane.showMessageDialog(
                    this,
                    "Attendance saved successfully.",
                    "Examorra",
                    JOptionPane.INFORMATION_MESSAGE
            );


            loadStudents(
                    selectedExam
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Some attendance records could not be saved.",
                    "Examorra",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // ==================================================
    // EXAM COMBO BOX ITEM
    // ==================================================

    private static class ExamItem {

        private final Exam exam;

        private final String displayName;


        public ExamItem(
                Exam exam,
                String displayName
        ) {

            this.exam = exam;

            this.displayName =
                    displayName;
        }


        public Exam getExam() {

            return exam;
        }


        @Override
        public String toString() {

            return displayName;
        }
    }


    // =========================================================
    // NAVIGATION
    // =========================================================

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

        // Already on the Manage Attendance page.
        selectNavigationButton(attendanceButton);
    }

    private void openUploadMarks() {

        new FacultyUploadMarksFrame(username).setVisible(true);

        dispose();
    }

    private void openProfile() {

        new AccountDetailsFrame(
                username,
                "FACULTY",
                this
        ).setVisible(true);

        setVisible(false);
    }

    // =========================================================
    // LOGOUT
    // =========================================================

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


    // ==================================================
    // MAIN
    // ==================================================

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            new FacultyAttendanceFrame(
                    "faculty1"
            ).setVisible(true);

        });
    }
}