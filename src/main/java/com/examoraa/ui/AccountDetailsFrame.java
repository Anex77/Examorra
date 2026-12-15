package com.examoraa.ui;

import com.examoraa.dao.StudentDAO;
import com.examoraa.model.Student;
import com.examoraa.util.DBConnection;
import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AccountDetailsFrame extends JFrame {

    // =========================================================
    // EXAMORRA THEME - MATCHES EXAM LIST
    // =========================================================

    private static final Color NAVY = new Color(7, 29, 70);
    private static final Color NAVY_LIGHT = new Color(20, 49, 101);
    private static final Color NAVY_ACTIVE = new Color(37, 74, 173);

    private static final Color BLUE = new Color(49, 72, 211);
    private static final Color GOLD = new Color(245, 184, 45);

    private static final Color PURPLE = new Color(82, 67, 170);
    private static final Color DARK_PURPLE = new Color(55, 45, 120);

    private static final Color BACKGROUND = new Color(245, 248, 255);
    private static final Color WHITE = Color.WHITE;

    private static final Color DARK_TEXT = new Color(15, 39, 84);
    private static final Color LIGHT_TEXT = new Color(101, 123, 171);

    private static final Color BORDER = new Color(222, 231, 248);

    private static final String IMAGE_DIRECTORY =
            "src/main/resources/images";

    // =========================================================
    // FIELDS
    // =========================================================

    private final String username;
    private final String role;
    private final JFrame parentFrame;

    private BufferedImage universityBanner;

    private JPanel sidebarPanel;

    private JButton homeButton;
    private JButton availableExamsButton;
    private JButton registeredExamsButton;
    private JButton resultsButton;
    private JButton profileButton;

    // Faculty module sidebar buttons
    private JButton dashboardButton;
    private JButton assignedExamsButton;
    private JButton attendanceButton;
    private JButton uploadMarksButton;

    private boolean sidebarVisible = true;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public AccountDetailsFrame(
            String username,
            String role,
            JFrame parentFrame) {

        this.username = (username == null || username.isBlank())
                ? "Student"
                : username.trim();

        this.role = role == null
                ? "STUDENT"
                : role.trim();

        this.parentFrame = parentFrame;

        setTitle("Examorra - Account Details");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setMinimumSize(new Dimension(1050, 720));
        setSize(1400, 850);

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        loadUniversityBanner();

        buildInterface();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    // =========================================================
    // LOAD UNIVERSITY BANNER
    // =========================================================

    private void loadUniversityBanner() {

        universityBanner = getResourceImage("Dsbanner.png");
    }

    // =========================================================
    // MAIN INTERFACE
    // =========================================================

    private void buildInterface() {

        sidebarPanel = createSidebar();

        add(sidebarPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());

        rightPanel.setBackground(BACKGROUND);

        rightPanel.add(
                createTopBar(),
                BorderLayout.NORTH
        );

        JPanel contentPanel = createMainContent();

        JScrollPane mainScrollPane = new JScrollPane(contentPanel);

        mainScrollPane.setBorder(null);

        mainScrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        mainScrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        mainScrollPane.getVerticalScrollBar().setUnitIncrement(18);

        mainScrollPane.getViewport().setBackground(BACKGROUND);

        styleScrollBar(mainScrollPane);

        rightPanel.add(
                mainScrollPane,
                BorderLayout.CENTER
        );

        add(rightPanel, BorderLayout.CENTER);
    }

    // =========================================================
    // SIDEBAR - MATCHES EXAM LIST
    // =========================================================

    private JPanel createSidebar() {

        if ("FACULTY".equalsIgnoreCase(role)) {

            return createFacultySidebar();
        }

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setBackground(NAVY);

        sidebar.setPreferredSize(new Dimension(202, 0));

        // -----------------------------------------------------
        // BRAND
        // -----------------------------------------------------

        JPanel brandPanel = new JPanel(new BorderLayout(10, 0));

        brandPanel.setBackground(NAVY);

        brandPanel.setBorder(
                new EmptyBorder(24, 12, 25, 12)
        );

        JLabel logo = new JLabel("◆");

        logo.setFont(
                new Font("Segoe UI Symbol", Font.BOLD, 26)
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
                new Font("Segoe UI", Font.BOLD, 22)
        );

        brandName.setForeground(WHITE);

        brandName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandSubtitle = new JLabel("STUDENT PORTAL");

        brandSubtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 10)
        );

        brandSubtitle.setForeground(
                new Color(190, 204, 232)
        );

        brandSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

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
                new EmptyBorder(10, 7, 10, 7)
        );

        JLabel menuLabel = new JLabel("MAIN MENU");

        menuLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 10)
        );

        menuLabel.setForeground(
                new Color(160, 183, 222)
        );

        menuLabel.setBorder(
                new EmptyBorder(4, 15, 15, 0)
        );

        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigation.add(menuLabel);

        homeButton = createNavigationButton(
                "⌂",
                "Home",
                false,
                this::openDashboard
        );

        availableExamsButton = createNavigationButton(
                "▤",
                "Available Exams",
                false,
                this::openAvailableExams
        );

        registeredExamsButton = createNavigationButton(
                "☑",
                "Registered Exams",
                false,
                this::openRegisteredExams
        );

        resultsButton = createNavigationButton(
                "▥",
                "My Results",
                false,
                this::openResults
        );

        profileButton = createNavigationButton(
                "♙",
                "My Profile",
                true,
                this::openAccountDetails
        );

        navigation.add(homeButton);
        navigation.add(Box.createVerticalStrut(8));

        navigation.add(availableExamsButton);
        navigation.add(Box.createVerticalStrut(8));

        navigation.add(registeredExamsButton);
        navigation.add(Box.createVerticalStrut(8));

        navigation.add(resultsButton);
        navigation.add(Box.createVerticalStrut(8));

        navigation.add(profileButton);

        sidebar.add(navigation, BorderLayout.CENTER);

        // -----------------------------------------------------
        // UNIVERSITY FOOTER
        // -----------------------------------------------------

        JPanel footer = new JPanel(new BorderLayout());

        footer.setBackground(NAVY);

        footer.setBorder(
                new EmptyBorder(5, 14, 10, 14)
        );

        JPanel universityInfo = new JPanel();

        universityInfo.setLayout(
                new BoxLayout(universityInfo, BoxLayout.Y_AXIS)
        );

        universityInfo.setBackground(NAVY);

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

        JLabel motto = new JLabel("LEARN  ·  GROW  ·  EXCEL");

        motto.setFont(
                new Font("Segoe UI", Font.BOLD, 9)
        );

        motto.setForeground(GOLD);

        motto.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel university = new JLabel("Kristu Jayanti University");

        university.setFont(
                new Font("Georgia", Font.BOLD, 12)
        );

        university.setForeground(WHITE);

        university.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel location = new JLabel("Bengaluru, India");

        location.setFont(
                new Font("Segoe UI", Font.PLAIN, 10)
        );

        location.setForeground(
                new Color(190, 204, 232)
        );

        location.setAlignmentX(Component.CENTER_ALIGNMENT);

        universityInfo.add(separator);
        universityInfo.add(Box.createVerticalStrut(7));
        universityInfo.add(motto);
        universityInfo.add(Box.createVerticalStrut(5));
        universityInfo.add(university);
        universityInfo.add(Box.createVerticalStrut(3));
        universityInfo.add(location);

        JButton logoutButton = createNavigationButton(
                "⇥",
                "Logout",
                false,
                this::logout
        );

        logoutButton.setPreferredSize(
                new Dimension(174, 43)
        );

        logoutButton.setMinimumSize(
                new Dimension(174, 43)
        );

        logoutButton.setMaximumSize(
                new Dimension(174, 43)
        );

        JPanel logoutPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 0)
        );

        logoutPanel.setBackground(NAVY);

        logoutPanel.setBorder(
                new EmptyBorder(10, 0, 0, 0)
        );

        logoutPanel.add(logoutButton);

        footer.add(universityInfo, BorderLayout.CENTER);
        footer.add(logoutPanel, BorderLayout.SOUTH);

        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    // =========================================================
    // FACULTY SIDEBAR - MATCHES FACULTY DASHBOARD
    // =========================================================

    private JPanel createFacultySidebar() {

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

        dashboardButton = createFacultyNavigationButton(
                "⌂",
                "Dashboard",
                false,
                this::openDashboard
        );

        assignedExamsButton = createFacultyNavigationButton(
                "▤",
                "Assigned Exams",
                false,
                this::openAssignedExams
        );

        attendanceButton = createFacultyNavigationButton(
                "▦",
                "Manage Attendance",
                false,
                this::openAttendance
        );

        uploadMarksButton = createFacultyNavigationButton(
                "▥",
                "Upload Marks",
                false,
                this::openUploadMarks
        );

        profileButton = createFacultyNavigationButton(
                "♙",
                "My Profile",
                true,
                this::openAccountDetails
        );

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
        JButton logoutButton = createFacultyNavigationButton(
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
    // FACULTY SIDEBAR NAVIGATION BUTTONS
    // =========================================================

    private JButton createFacultyNavigationButton(
            String icon,
            String title,
            boolean selected,
            Runnable action) {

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

        button.setContentAreaFilled(false);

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

        textLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        textLabel.setForeground(WHITE);

        button.add(iconLabel, BorderLayout.WEST);

        button.add(textLabel, BorderLayout.CENTER);

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(
                    java.awt.event.MouseEvent event) {

                if (!Boolean.TRUE.equals(
                        button.getClientProperty("selected"))) {

                    button.setBackground(NAVY_LIGHT);
                }
            }

            @Override
            public void mouseExited(
                    java.awt.event.MouseEvent event) {

                if (!Boolean.TRUE.equals(
                        button.getClientProperty("selected"))) {

                    button.setBackground(NAVY);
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
    // SIDEBAR BUTTONS
    // =========================================================

    private JButton createNavigationButton(
            String icon,
            String title,
            boolean selected,
            Runnable action) {

        JButton button = new JButton();

        button.setLayout(
                new BorderLayout(10, 0)
        );

        button.setPreferredSize(
                new Dimension(188, 43)
        );

        button.setMinimumSize(
                new Dimension(0, 43)
        );

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 43)
        );

        button.setBorder(
                new EmptyBorder(0, 10, 0, 8)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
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
                new Font("Segoe UI Symbol", Font.PLAIN, 19)
        );

        iconLabel.setForeground(WHITE);

        iconLabel.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        iconLabel.setPreferredSize(
                new Dimension(24, 32)
        );

        JLabel textLabel = new JLabel(title);

        textLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        textLabel.setForeground(WHITE);

        button.add(iconLabel, BorderLayout.WEST);
        button.add(textLabel, BorderLayout.CENTER);

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(
                    java.awt.event.MouseEvent event) {

                if (!Boolean.TRUE.equals(
                        button.getClientProperty("selected"))) {

                    button.setBackground(NAVY_LIGHT);
                }
            }

            @Override
            public void mouseExited(
                    java.awt.event.MouseEvent event) {

                if (!Boolean.TRUE.equals(
                        button.getClientProperty("selected"))) {

                    button.setBackground(NAVY);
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

    private void selectNavigationButton(JButton selectedButton) {

        JButton[] buttons = {
                homeButton,
                availableExamsButton,
                registeredExamsButton,
                resultsButton,
                profileButton,
                dashboardButton,
                assignedExamsButton,
                attendanceButton,
                uploadMarksButton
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

        // LEFT SIDE

        JPanel leftPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );

        leftPanel.setOpaque(false);

        JButton menuButton = new JButton("☰");

        menuButton.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 22)
        );

        menuButton.setForeground(DARK_TEXT);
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

        JLabel title = new JLabel("MY ACCOUNT");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        title.setForeground(DARK_TEXT);

        leftPanel.add(menuButton);
        leftPanel.add(title);

        // RIGHT SIDE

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

        name.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        name.setForeground(DARK_TEXT);

        name.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel accountRole = new JLabel(
                "FACULTY".equalsIgnoreCase(role)
                        ? "Faculty Account"
                        : "Student Account"
        );

        accountRole.setFont(
                new Font("Segoe UI", Font.PLAIN, 10)
        );

        accountRole.setForeground(LIGHT_TEXT);

        accountRole.setAlignmentX(Component.RIGHT_ALIGNMENT);

        userDetails.add(name);
        userDetails.add(Box.createVerticalStrut(3));
        userDetails.add(accountRole);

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
    // USER AVATAR
    // =========================================================

    private JLabel createAvatar(String name, int size) {

        boolean faculty = "FACULTY".equalsIgnoreCase(role);

        String defaultInitial = faculty ? "F" : "S";

        String initial = (name == null || name.isBlank())
                ? defaultInitial
                : name.substring(0, 1).toUpperCase(Locale.ROOT);

        JLabel avatar = new JLabel(
                initial,
                SwingConstants.CENTER
        );

        avatar.setFont(
                new Font("Segoe UI", Font.BOLD, size / 2)
        );

        avatar.setForeground(WHITE);
        avatar.setBackground(faculty ? PURPLE : BLUE);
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
                new EmptyBorder(13, 13, 22, 13)
        );

        // UNIVERSITY BANNER

        JPanel banner = createUniversityBanner();

        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(banner);
        page.add(Box.createVerticalStrut(18));

        // PAGE TITLE

        JLabel pageTitle = new JLabel("My Account");

        pageTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 29)
        );

        pageTitle.setForeground(DARK_TEXT);

        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Your personal, academic and account information"
        );

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 15)
        );

        subtitle.setForeground(LIGHT_TEXT);

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(pageTitle);
        page.add(Box.createVerticalStrut(5));
        page.add(subtitle);
        page.add(Box.createVerticalStrut(22));

        // ACCOUNT DETAILS

        if ("STUDENT".equalsIgnoreCase(role)) {

            loadStudentDetails(page);

        } else if ("FACULTY".equalsIgnoreCase(role)) {

            loadFacultyDetails(page);

        } else {

            showError(
                    page,
                    "Unsupported account type."
            );
        }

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

        if (universityBanner != null) {

            ImagePanel imagePanel = new ImagePanel(
                    universityBanner,
                    ImagePanel.CONTAIN
            );

            imagePanel.setBackground(NAVY);
            imagePanel.setOpaque(true);

            bannerPanel.add(
                    imagePanel,
                    BorderLayout.CENTER
            );

            /*
             * Recalculate banner height whenever its actual width changes.
             * This follows the same resizing approach as ExamListFrame.
             */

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

                double ratio =
                        universityBanner.getHeight()
                                / (double) universityBanner.getWidth();

                int imageHeight = (int) Math.ceil(
                        imageWidth * ratio
                );

                int requiredHeight =
                        imageHeight + insets.top + insets.bottom;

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

                    bannerWrapper.revalidate();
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

            // Initial preferred dimensions

            int initialWidth = 1060;

            double ratio =
                    universityBanner.getHeight()
                            / (double) universityBanner.getWidth();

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

            // FALLBACK BANNER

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

    // =========================================================
    // STUDENT DETAILS
    // =========================================================

    private void loadStudentDetails(JPanel contentPanel) {

        StudentDAO studentDAO = new StudentDAO();

        Student student =
                studentDAO.getStudentByUsername(username);

        if (student == null) {

            showError(
                    contentPanel,
                    "Unable to load student account details."
            );

            return;
        }

        AcademicDetails academic =
                getStudentAcademicDetails(
                        student.getDepartmentId(),
                        student.getSemesterId()
                );

        // PERSONAL INFORMATION

        JPanel personalCard = createSectionCard(
                "●",
                "Personal Information",
                "Your basic details"
        );

        addInformationRow(
                personalCard,
                "Full Name",
                safeValue(student.getName())
        );

        addInformationRow(
                personalCard,
                "Email Address",
                safeValue(student.getEmail())
        );

        // ACADEMIC INFORMATION

        JPanel academicCard = createSectionCard(
                "◆",
                "Academic Information",
                "Your current academic details"
        );

        addAcademicTile(
                academicCard,
                "Student ID",
                safeValue(student.getStudentCode()),
                new Color(226, 248, 238),
                new Color(25, 135, 85)
        );

        addAcademicTile(
                academicCard,
                "Department",
                academic.departmentName,
                new Color(255, 237, 239),
                new Color(190, 70, 85)
        );

        addAcademicTile(
                academicCard,
                "Year",
                academic.yearName,
                new Color(255, 246, 224),
                new Color(180, 125, 25)
        );

        addAcademicTile(
                academicCard,
                "Semester",
                academic.semesterName,
                new Color(232, 239, 255),
                new Color(55, 100, 205)
        );

        // ENROLLED COURSES

        JPanel coursesCard = createSectionCard(
                "▤",
                "My Enrolled Courses",
                "Subjects you are currently enrolled in"
        );

        buildScrollableCourses(
                coursesCard,
                academic.courses
        );

        // ACCOUNT & SECURITY

        JPanel accountCard = createSectionCard(
                "⬟",
                "Account & Security",
                "Your login and security information"
        );

        addInformationRow(
                accountCard,
                "Login ID",
                safeValue(username)
        );

        addInformationRow(
                accountCard,
                "Role",
                "Student"
        );

        addChangePasswordButton(accountCard);

        // TWO COLUMN LAYOUT

        JPanel leftColumn = createColumn();

        leftColumn.add(personalCard);
        leftColumn.add(Box.createVerticalStrut(15));
        leftColumn.add(academicCard);

        JPanel rightColumn = createColumn();

        rightColumn.add(coursesCard);
        rightColumn.add(Box.createVerticalStrut(15));
        rightColumn.add(accountCard);

        contentPanel.add(
                createTwoColumnLayout(
                        leftColumn,
                        rightColumn
                )
        );
    }

    // =========================================================
    // FACULTY DETAILS
    // =========================================================

    private void loadFacultyDetails(JPanel contentPanel) {

        FacultyDetails faculty =
                getFacultyDetails(username);

        if (faculty == null) {

            showError(
                    contentPanel,
                    "Unable to load faculty account details."
            );

            return;
        }

        JPanel personalCard = createSectionCard(
                "●",
                "Personal Information",
                "Your basic details"
        );

        addInformationRow(
                personalCard,
                "Full Name",
                safeValue(faculty.name)
        );

        addInformationRow(
                personalCard,
                "Email Address",
                safeValue(faculty.email)
        );

        JPanel facultyCard = createSectionCard(
                "◆",
                "Faculty Information",
                "Your faculty details"
        );

        addInformationRow(
                facultyCard,
                "Faculty ID",
                safeValue(faculty.facultyCode)
        );

        JPanel accountCard = createSectionCard(
                "⬟",
                "Account & Security",
                "Your login and security information"
        );

        addInformationRow(
                accountCard,
                "Login ID",
                safeValue(faculty.username)
        );

        addInformationRow(
                accountCard,
                "Role",
                "Faculty"
        );

        addChangePasswordButton(accountCard);

        JPanel leftColumn = createColumn();

        leftColumn.add(personalCard);
        leftColumn.add(Box.createVerticalStrut(15));
        leftColumn.add(facultyCard);

        JPanel rightColumn = createColumn();

        rightColumn.add(accountCard);

        contentPanel.add(
                createTwoColumnLayout(
                        leftColumn,
                        rightColumn
                )
        );
    }

    // =========================================================
    // TWO COLUMN LAYOUT
    // =========================================================

    private JPanel createColumn() {

        JPanel column = new JPanel();

        column.setLayout(
                new BoxLayout(column, BoxLayout.Y_AXIS)
        );

        column.setOpaque(false);

        column.setAlignmentX(Component.LEFT_ALIGNMENT);

        return column;
    }

    private JPanel createTwoColumnLayout(
            JPanel leftColumn,
            JPanel rightColumn) {

        JPanel layout = new JPanel(new GridBagLayout());

        layout.setOpaque(false);

        layout.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridy = 0;
        gbc.weightx = 0.5;
        gbc.weighty = 1.0;

        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.anchor = GridBagConstraints.NORTH;

        gbc.gridx = 0;

        gbc.insets = new Insets(0, 0, 0, 9);

        layout.add(leftColumn, gbc);

        gbc.gridx = 1;

        gbc.insets = new Insets(0, 9, 0, 0);

        layout.add(rightColumn, gbc);

        return layout;
    }

    // =========================================================
    // SECTION CARD
    // =========================================================

    private JPanel createSectionCard(
            String iconText,
            String title,
            String description) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(17, 17, 17, 17)
                )
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heading = new JPanel(
                new java.awt.FlowLayout(
                        java.awt.FlowLayout.LEFT,
                        0,
                        0
                )
        );

        heading.setOpaque(false);

        JLabel icon = new JLabel(iconText);

        icon.setFont(
                new Font("Segoe UI", Font.BOLD, 19)
        );

        icon.setForeground(PURPLE);

        JLabel titleLabel = new JLabel("  " + title);

        titleLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 15)
        );

        titleLabel.setForeground(DARK_TEXT);

        heading.add(icon);
        heading.add(titleLabel);

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(heading);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        descriptionLabel.setForeground(LIGHT_TEXT);

        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(Box.createVerticalStrut(3));
        card.add(descriptionLabel);
        card.add(Box.createVerticalStrut(14));

        return card;
    }

    // =========================================================
    // INFORMATION ROW
    // =========================================================

    private void addInformationRow(
            JPanel panel,
            String label,
            String value) {

        JPanel row = new JPanel(
                new BorderLayout(15, 0)
        );

        row.setOpaque(false);

        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 34)
        );

        JLabel labelComponent = new JLabel(label);

        labelComponent.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        labelComponent.setForeground(LIGHT_TEXT);

        JLabel valueComponent = new JLabel(
                safeValue(value)
        );

        valueComponent.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        valueComponent.setForeground(DARK_TEXT);

        row.add(
                labelComponent,
                BorderLayout.WEST
        );

        row.add(
                valueComponent,
                BorderLayout.CENTER
        );

        panel.add(row);
        panel.add(Box.createVerticalStrut(5));
    }

    // =========================================================
    // ACADEMIC INFORMATION TILES
    // =========================================================

    private void addAcademicTile(
            JPanel parent,
            String title,
            String value,
            Color background,
            Color accent) {

        JPanel tile = new JPanel();

        tile.setLayout(
                new BoxLayout(tile, BoxLayout.Y_AXIS)
        );

        tile.setBackground(background);

        tile.setBorder(
                new EmptyBorder(13, 14, 13, 14)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        titleLabel.setForeground(LIGHT_TEXT);

        JLabel valueLabel = new JLabel(
                "<html><div style='width:170px;'>"
                        + escapeHtml(safeValue(value))
                        + "</div></html>"
        );

        valueLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        valueLabel.setForeground(DARK_TEXT);

        tile.add(titleLabel);
        tile.add(Box.createVerticalStrut(5));
        tile.add(valueLabel);

        tile.setPreferredSize(
                new Dimension(200, 82)
        );

        tile.setMinimumSize(
                new Dimension(120, 82)
        );

        parent.add(tile);
        parent.add(Box.createVerticalStrut(8));
    }

    // =========================================================
    // SCROLLABLE ENROLLED COURSES
    // =========================================================

    private void buildScrollableCourses(
            JPanel coursesCard,
            List<String> courses) {

        JPanel courseList = new JPanel();

        courseList.setLayout(
                new BoxLayout(courseList, BoxLayout.Y_AXIS)
        );

        courseList.setBackground(WHITE);

        courseList.setBorder(
                new EmptyBorder(2, 0, 2, 5)
        );

        if (courses == null || courses.isEmpty()) {

            JLabel emptyLabel = new JLabel(
                    "No courses assigned for this semester."
            );

            emptyLabel.setFont(
                    new Font("Segoe UI", Font.PLAIN, 13)
            );

            emptyLabel.setForeground(LIGHT_TEXT);

            emptyLabel.setBorder(
                    new EmptyBorder(12, 5, 12, 5)
            );

            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            courseList.add(emptyLabel);

        } else {

            for (int i = 0; i < courses.size(); i++) {

                courseList.add(
                        createCourseRow(courses.get(i), i)
                );

                if (i < courses.size() - 1) {

                    courseList.add(
                            Box.createVerticalStrut(9)
                    );
                }
            }
        }

        JScrollPane courseScroll = new JScrollPane(
                courseList,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        courseScroll.setBorder(null);

        courseScroll.setBackground(WHITE);

        courseScroll.getViewport().setBackground(WHITE);

        courseScroll.setPreferredSize(
                new Dimension(450, 205)
        );

        courseScroll.setMinimumSize(
                new Dimension(180, 205)
        );

        courseScroll.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 205)
        );

        courseScroll.getVerticalScrollBar().setUnitIncrement(15);

        styleScrollBar(courseScroll);

        courseScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        coursesCard.add(courseScroll);
    }

    // =========================================================
    // COURSE ROW
    // =========================================================

    private JPanel createCourseRow(
            String course,
            int index) {

        JPanel row = new JPanel(
                new BorderLayout(13, 0)
        );

        row.setBackground(
                index % 2 == 0
                        ? new Color(241, 246, 255)
                        : new Color(246, 241, 255)
        );

        row.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(229, 232, 245)
                        ),
                        new EmptyBorder(12, 12, 12, 12)
                )
        );

        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 70)
        );

        JLabel icon = new JLabel(
                "▤",
                SwingConstants.CENTER
        );

        icon.setOpaque(true);

        icon.setBackground(
                index % 2 == 0
                        ? new Color(220, 232, 255)
                        : new Color(235, 224, 255)
        );

        icon.setForeground(
                index % 2 == 0
                        ? new Color(45, 95, 205)
                        : PURPLE
        );

        icon.setFont(
                new Font("Segoe UI Symbol", Font.BOLD, 22)
        );

        icon.setPreferredSize(
                new Dimension(45, 45)
        );

        JLabel courseLabel = new JLabel(
                "<html><div style='width:280px;'>"
                        + escapeHtml(course)
                        + "</div></html>"
        );

        courseLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        courseLabel.setForeground(DARK_TEXT);

        row.add(icon, BorderLayout.WEST);
        row.add(courseLabel, BorderLayout.CENTER);

        return row;
    }

    // =========================================================
    // CHANGE PASSWORD
    // =========================================================

    private void addChangePasswordButton(
            JPanel accountCard) {

        JButton button = new JButton(
                "▣  Change Password"
        );

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        button.setForeground(WHITE);
        button.setBackground(PURPLE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                new EmptyBorder(11, 17, 11, 17)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addActionListener(
                event -> openChangePassword()
        );

        accountCard.add(Box.createVerticalStrut(10));
        accountCard.add(button);
    }

    private void openChangePassword() {

        ChangePasswordFrame dialog =
                new ChangePasswordFrame(username, this);

        dialog.setVisible(true);
    }

    // =========================================================
    // SCROLLBAR STYLING
    // =========================================================

    private void styleScrollBar(JScrollPane scrollPane) {

        JScrollBar scrollBar =
                scrollPane.getVerticalScrollBar();

        scrollBar.setPreferredSize(
                new Dimension(9, 0)
        );

        scrollBar.setBackground(BACKGROUND);

        scrollBar.setUI(new BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {

                thumbColor = new Color(153, 139, 215);

                trackColor = BACKGROUND;
            }

            @Override
            protected JButton createDecreaseButton(
                    int orientation) {

                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(
                    int orientation) {

                return createZeroButton();
            }

            private JButton createZeroButton() {

                JButton button = new JButton();

                button.setPreferredSize(
                        new Dimension(0, 0)
                );

                button.setMinimumSize(
                        new Dimension(0, 0)
                );

                button.setMaximumSize(
                        new Dimension(0, 0)
                );

                return button;
            }

            @Override
            protected void paintThumb(
                    Graphics graphics,
                    JComponent component,
                    Rectangle bounds) {

                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 =
                        (Graphics2D) graphics.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(thumbColor);

                g2.fillRoundRect(
                        bounds.x + 2,
                        bounds.y + 2,
                        bounds.width - 4,
                        bounds.height - 4,
                        8,
                        8
                );

                g2.dispose();
            }

            @Override
            protected void paintTrack(
                    Graphics graphics,
                    JComponent component,
                    Rectangle bounds) {

                Graphics2D g2 =
                        (Graphics2D) graphics.create();

                g2.setColor(BACKGROUND);

                g2.fillRect(
                        bounds.x,
                        bounds.y,
                        bounds.width,
                        bounds.height
                );

                g2.dispose();
            }
        });
    }

    // =========================================================
    // STUDENT ACADEMIC DETAILS DATABASE QUERY
    // =========================================================

    private AcademicDetails getStudentAcademicDetails(
            int departmentId,
            int semesterId) {

        String sql = """
                SELECT d.department_name, sem.semester_name, y.year_name,
                       c.course_code, c.course_name
                FROM departments d
                JOIN semesters sem ON sem.semester_id = ?
                JOIN years y ON sem.year_id = y.year_id
                LEFT JOIN courses c ON c.department_id = d.department_id
                    AND c.semester_id = sem.semester_id
                WHERE d.department_id = ?
                ORDER BY c.course_code
                """;

        String departmentName = "Not Available";
        String semesterName = "Not Available";
        String yearName = "Not Available";

        List<String> courses = new ArrayList<>();

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, semesterId);
            statement.setInt(2, departmentId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    departmentName =
                            rs.getString("department_name");

                    semesterName =
                            rs.getString("semester_name");

                    yearName =
                            rs.getString("year_name");

                    String code =
                            rs.getString("course_code");

                    String courseName =
                            rs.getString("course_name");

                    if (courseName != null
                            && !courseName.isBlank()) {

                        courses.add(
                                code != null && !code.isBlank()
                                        ? code + " - " + courseName
                                        : courseName
                        );
                    }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return new AcademicDetails(
                departmentName,
                yearName,
                semesterName,
                courses
        );
    }

    // =========================================================
    // FACULTY DETAILS DATABASE QUERY
    // =========================================================

    private FacultyDetails getFacultyDetails(
            String username) {

        String sql = """
                SELECT faculty_id, faculty_code, name, email, username
                FROM faculty
                WHERE username = ? OR faculty_code = ?
                LIMIT 1
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, username);
            statement.setString(2, username);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {

                    return new FacultyDetails(
                            rs.getInt("faculty_id"),
                            rs.getString("faculty_code"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("username")
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }

    // =========================================================
    // ERROR MESSAGE
    // =========================================================

    private void showError(
            JPanel contentPanel,
            String message) {

        JLabel error = new JLabel(message);

        error.setFont(
                new Font("Segoe UI", Font.BOLD, 14)
        );

        error.setForeground(
                new Color(190, 55, 55)
        );

        error.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(error);
    }

    // =========================================================
    // NAVIGATION
    // =========================================================

    private void openDashboard() {

        if ("FACULTY".equalsIgnoreCase(role)) {

            new FacultyDashboard(username).setVisible(true);

            dispose();

            return;
        }

        if ("STUDENT".equalsIgnoreCase(role)) {

            new StudentDashboard(username).setVisible(true);

        } else if (parentFrame != null) {

            parentFrame.setVisible(true);
        }

        dispose();
    }

    // =========================================================
    // FACULTY NAVIGATION
    // =========================================================

    private void openAssignedExams() {

        if ("FACULTY".equalsIgnoreCase(role)) {

            new FacultyAssignedExamsFrame(username).setVisible(true);

            dispose();
        }
    }

    private void openAttendance() {

        if ("FACULTY".equalsIgnoreCase(role)) {

            new FacultyAttendanceFrame(username).setVisible(true);

            dispose();
        }
    }

    private void openUploadMarks() {

        if ("FACULTY".equalsIgnoreCase(role)) {

            new FacultyUploadMarksFrame(username).setVisible(true);

            dispose();
        }
    }

    private void openAvailableExams() {

        if ("STUDENT".equalsIgnoreCase(role)) {

            new ExamListFrame(username).setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Available Exams is a student feature.",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void openRegisteredExams() {

        if ("STUDENT".equalsIgnoreCase(role)) {

            new RegisteredExamsFrame(username).setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Registered Exams is a student feature.",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void openResults() {

        if ("STUDENT".equalsIgnoreCase(role)) {

            new ResultsFrame(username).setVisible(true);

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "My Results is a student feature.",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void openAccountDetails() {

        selectNavigationButton(profileButton);
    }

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

        URL resource =
                getClass().getResource("/images/" + filename);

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
    // IMAGE PANEL - SAME AS EXAM LIST
    // =========================================================

    private static class ImagePanel extends JPanel {

        private static final int COVER = 1;
        private static final int CONTAIN = 2;

        private final BufferedImage image;
        private final int mode;

        private ImagePanel(
                BufferedImage image,
                int mode) {

            this.image = image;
            this.mode = mode;

            setBackground(BACKGROUND);

            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            if (image == null) {
                return;
            }

            Graphics2D g2 =
                    (Graphics2D) graphics.create();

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

            double scaleX =
                    width / (double) image.getWidth();

            double scaleY =
                    height / (double) image.getHeight();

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

    // =========================================================
    // HELPER METHODS
    // =========================================================

    private String safeValue(String value) {

        return value == null || value.isBlank()
                ? "Not Available"
                : value;
    }

    private String escapeHtml(String text) {

        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    // =========================================================
    // ACADEMIC DETAILS MODEL
    // =========================================================

    private static class AcademicDetails {

        private final String departmentName;
        private final String yearName;
        private final String semesterName;
        private final List<String> courses;

        AcademicDetails(
                String departmentName,
                String yearName,
                String semesterName,
                List<String> courses) {

            this.departmentName = departmentName;
            this.yearName = yearName;
            this.semesterName = semesterName;
            this.courses = courses;
        }
    }

    // =========================================================
    // FACULTY DETAILS MODEL
    // =========================================================

    private static class FacultyDetails {

        private final int facultyId;
        private final String facultyCode;
        private final String name;
        private final String email;
        private final String username;

        FacultyDetails(
                int facultyId,
                String facultyCode,
                String name,
                String email,
                String username) {

            this.facultyId = facultyId;
            this.facultyCode = facultyCode;
            this.name = name;
            this.email = email;
            this.username = username;
        }
    }

    // =========================================================
    // MAIN METHOD FOR TESTING
    // =========================================================

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            AccountDetailsFrame frame =
                    new AccountDetailsFrame(
                            "testuser",
                            "STUDENT",
                            null
                    );

            frame.setVisible(true);
        });
    }
}