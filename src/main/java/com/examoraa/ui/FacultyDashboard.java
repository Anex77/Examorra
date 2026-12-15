package com.examoraa.ui;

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

public class FacultyDashboard extends JFrame {

    // =========================================================
    // THEME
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

    private static final Color BLUE_LIGHT = new Color(235, 240, 255);
    private static final Color PURPLE_LIGHT = new Color(240, 237, 255);
    private static final Color GREEN_LIGHT = new Color(226, 250, 239);

    private static final String IMAGE_DIRECTORY =
            "src/main/resources/images";

    private static final Font FONT =
            new Font("Segoe UI", Font.PLAIN, 13);

    private static final Font FONT_BOLD =
            new Font("Segoe UI", Font.BOLD, 13);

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

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public FacultyDashboard(String username) {

        this.username = (username == null || username.isBlank())
                ? "Faculty"
                : username.trim();

        setTitle("Examorra - Faculty Dashboard");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setMinimumSize(new Dimension(1050, 700));
        setSize(1400, 900);

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        buildInterface();

        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLocationRelativeTo(null);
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
                true,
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

        JLabel title = new JLabel("FACULTY DASHBOARD");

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
        // WELCOME TITLE
        // -----------------------------------------------------

        JLabel welcomeLabel = new JLabel(
                "Welcome back, " + username + "!"
        );

        welcomeLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 30)
        );

        welcomeLabel.setForeground(TEXT);

        welcomeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
                "Manage your assigned exams, attendance, and student marks."
        );

        subtitleLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 15)
        );

        subtitleLabel.setForeground(MUTED);

        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(welcomeLabel);

        page.add(Box.createVerticalStrut(7));

        page.add(subtitleLabel);

        page.add(Box.createVerticalStrut(32));

        // -----------------------------------------------------
        // DASHBOARD CARDS
        // -----------------------------------------------------

        JPanel cardsPanel = new JPanel(
                new GridLayout(1, 3, 18, 0)
        );

        cardsPanel.setOpaque(false);

        cardsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardsPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 250)
        );

        // Assigned Exams
        JPanel assignedExamsCard = createCard(
                "▤",
                "Assigned Exams",
                "View exams assigned to you, registered students, and seating arrangements.",
                "VIEW EXAMS",
                BLUE_LIGHT,
                PURPLE,
                this::openAssignedExams
        );

        // Manage Attendance
        JPanel attendanceCard = createCard(
                "▦",
                "Manage Attendance",
                "View your assigned courses and manage student attendance.",
                "MANAGE ATTENDANCE",
                PURPLE_LIGHT,
                PURPLE,
                this::openAttendance
        );

        // Upload Marks
        JPanel uploadMarksCard = createCard(
                "▥",
                "Upload Marks",
                "Enter student marks and submit them for admin verification.",
                "UPLOAD MARKS",
                GREEN_LIGHT,
                new Color(12, 120, 88),
                this::openUploadMarks
        );

        cardsPanel.add(assignedExamsCard);

        cardsPanel.add(attendanceCard);

        cardsPanel.add(uploadMarksCard);

        page.add(cardsPanel);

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

    // =========================================================
    // DASHBOARD CARD
    // =========================================================

    private JPanel createCard(
            String icon,
            String title,
            String description,
            String buttonText,
            Color iconBackground,
            Color accent,
            Runnable action
    ) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(22, 22, 22, 22)
                )
        );

        // -----------------------------------------------------
        // ICON
        // -----------------------------------------------------

        JPanel iconPanel = new JPanel(new GridBagLayout());

        iconPanel.setBackground(iconBackground);

        iconPanel.setPreferredSize(
                new Dimension(62, 62)
        );

        iconPanel.setMinimumSize(
                new Dimension(62, 62)
        );

        iconPanel.setMaximumSize(
                new Dimension(62, 62)
        );

        JLabel iconLabel = new JLabel(icon);

        iconLabel.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 29)
        );

        iconLabel.setForeground(accent);

        iconPanel.add(iconLabel);

        iconPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(iconPanel);

        card.add(Box.createVerticalStrut(14));

        // -----------------------------------------------------
        // TITLE
        // -----------------------------------------------------

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 18)
        );

        titleLabel.setForeground(TEXT);

        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);

        card.add(Box.createVerticalStrut(9));

        // -----------------------------------------------------
        // DESCRIPTION
        // -----------------------------------------------------

        JTextArea descriptionArea = new JTextArea(description);

        descriptionArea.setFont(FONT);

        descriptionArea.setForeground(MUTED);

        descriptionArea.setBackground(WHITE);

        descriptionArea.setLineWrap(true);

        descriptionArea.setWrapStyleWord(true);

        descriptionArea.setEditable(false);

        descriptionArea.setFocusable(false);

        descriptionArea.setOpaque(false);

        descriptionArea.setBorder(null);

        descriptionArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        descriptionArea.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 65)
        );

        card.add(descriptionArea);

        card.add(Box.createVerticalGlue());

        // -----------------------------------------------------
        // BUTTON
        // -----------------------------------------------------

        JButton button = new JButton(buttonText + "   →");

        button.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        button.setForeground(accent);

        button.setBackground(
                iconBackground
        );

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setOpaque(true);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
                new EmptyBorder(11, 15, 11, 15)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addActionListener(event -> {

            if (action != null) {
                action.run();
            }
        });

        card.add(button);

        return card;
    }

    // =========================================================
    // NAVIGATION
    // =========================================================

    private void openFacultyHome() {

        new FacultyHomePage(username).setVisible(true);

        dispose();
    }

    private void openDashboard() {

        // Already on the dashboard.
        selectNavigationButton(dashboardButton);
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

    // =========================================================
    // MAIN
    // =========================================================

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            FacultyDashboard frame =
                    new FacultyDashboard("faculty1");

            frame.setVisible(true);
        });
    }
}