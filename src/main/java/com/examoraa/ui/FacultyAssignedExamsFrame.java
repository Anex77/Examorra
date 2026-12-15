package com.examoraa.ui;

import com.examoraa.dao.ExamDAO;
import com.examoraa.dao.FacultyDAO;
import com.examoraa.model.Exam;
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
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class FacultyAssignedExamsFrame extends JFrame {

    // =========================================================
    // THEME (FacultyDashboard reference)
    // =========================================================

    private static final Color NAVY = new Color(7, 29, 70);
    private static final Color NAVY_LIGHT = new Color(20, 49, 101);
    private static final Color NAVY_ACTIVE = new Color(37, 74, 173);

    private static final Color PURPLE = new Color(82, 67, 170);
    private static final Color BLUE = new Color(49, 72, 211);
    private static final Color GOLD = new Color(245, 184, 45);

    private static final Color BACKGROUND = new Color(245, 248, 255);
    private static final Color WHITE = Color.WHITE;

    private static final Color TEXT = new Color(15, 39, 84);
    private static final Color MUTED = new Color(101, 123, 171);
    private static final Color BORDER = new Color(222, 231, 248);

    private static final String IMAGE_DIRECTORY =
            "src/main/resources/images";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");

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

    public FacultyAssignedExamsFrame(String username) {

        this.username = (username == null || username.isBlank())
                ? "Faculty"
                : username.trim();

        setTitle("Examorra - Assigned Exams");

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
        mainScrollPane.setViewportBorder(null);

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

        // Dashboard

        dashboardButton = createNavigationButton(
                "⌂",
                "Dashboard",
                false,
                this::openDashboard
        );

        // Assigned Exams - ACTIVE PAGE

        assignedExamsButton = createNavigationButton(
                "▤",
                "Assigned Exams",
                true,
                this::openAssignedExams
        );

        // Attendance

        attendanceButton = createNavigationButton(
                "▦",
                "Manage Attendance",
                false,
                this::openAttendance
        );

        // Upload Marks

        uploadMarksButton = createNavigationButton(
                "▥",
                "Upload Marks",
                false,
                this::openUploadMarks
        );

        // Profile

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

        // -----------------------------------------------------
        // SEPARATOR
        // -----------------------------------------------------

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

        // LOGOUT BUTTON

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

        JLabel title = new JLabel("ASSIGNED EXAMS");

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
                : name.substring(0, 1).toUpperCase(Locale.ROOT);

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

        page.add(Box.createVerticalStrut(20));

        // -----------------------------------------------------
        // PAGE HEADING
        // -----------------------------------------------------

        JLabel heading = new JLabel("My Assigned Exams");

        heading.setFont(
                new Font("Segoe UI", Font.BOLD, 29)
        );

        heading.setForeground(TEXT);

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "View exams assigned to you and access their details."
        );

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 15)
        );

        subtitle.setForeground(MUTED);

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(heading);

        page.add(Box.createVerticalStrut(5));

        page.add(subtitle);

        page.add(Box.createVerticalStrut(22));

        // -----------------------------------------------------
        // DATABASE
        // -----------------------------------------------------

        FacultyDAO facultyDAO = new FacultyDAO();

        ExamDAO examDAO = new ExamDAO();

        int facultyId =
                facultyDAO.getFacultyIdByUsername(username);

        List<Exam> exams;

        if (facultyId != -1) {

            exams = examDAO.getAssignedExamsByFacultyId(
                    facultyId
            );

        } else {

            exams = List.of();
        }

        // -----------------------------------------------------
        // EXAM LIST
        // -----------------------------------------------------

        if (exams == null || exams.isEmpty()) {

            page.add(createEmptyPanel());

        } else {

            for (Exam exam : exams) {

                if (exam == null) {
                    continue;
                }

                JPanel card = createExamCard(exam);

                card.setAlignmentX(Component.LEFT_ALIGNMENT);

                page.add(card);

                page.add(Box.createVerticalStrut(12));
            }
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
    // EMPTY STATE
    // =========================================================

    private JPanel createEmptyPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(30, 30, 30, 30)
                )
        );

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 150)
        );

        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("No Assigned Exams");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 19)
        );

        title.setForeground(TEXT);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel message = new JLabel(
                "You currently have no exams assigned to you."
        );

        message.setFont(FONT);

        message.setForeground(MUTED);

        message.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(title);

        panel.add(Box.createVerticalStrut(8));

        panel.add(message);

        return panel;
    }

    // =========================================================
    // EXAM CARD
    // =========================================================

    private JPanel createExamCard(Exam exam) {

        JPanel examPanel = new JPanel(
                new BorderLayout(15, 0)
        );

        examPanel.setBackground(WHITE);

        examPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(22, 25, 22, 25)
                )
        );

        examPanel.setMinimumSize(
                new Dimension(400, 150)
        );

        examPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 180)
        );

        examPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // -----------------------------------------------------
        // LEFT INFORMATION
        // -----------------------------------------------------

        JPanel infoPanel = new JPanel();

        infoPanel.setLayout(
                new BoxLayout(infoPanel, BoxLayout.Y_AXIS)
        );

        infoPanel.setOpaque(false);

        // EXAM NAME

        JLabel examName = new JLabel(
                exam.getExamName() == null
                        ? "Examination"
                        : exam.getExamName()
        );

        examName.setFont(
                new Font("Segoe UI", Font.BOLD, 19)
        );

        examName.setForeground(TEXT);

        examName.setAlignmentX(Component.LEFT_ALIGNMENT);

        // EXAM TYPE

        JLabel examType = new JLabel(
                exam.getExamType() == null
                        ? "Examination"
                        : exam.getExamType()
        );

        examType.setFont(
                new Font("Segoe UI", Font.PLAIN, 14)
        );

        examType.setForeground(BLUE);

        examType.setAlignmentX(Component.LEFT_ALIGNMENT);

        // DATE

        String formattedDate = exam.getExamDate() == null
                ? "Not scheduled"
                : exam.getExamDate().format(DATE_FORMAT);

        JLabel dateLabel = new JLabel(
                "▦  " + formattedDate
        );

        dateLabel.setFont(FONT);

        dateLabel.setForeground(MUTED);

        // TIME

        String formattedTime = exam.getStartTime() == null
                ? "Not scheduled"
                : exam.getStartTime().format(TIME_FORMAT);

        JLabel timeLabel = new JLabel(
                "◷  Exam Time: " + formattedTime
        );

        timeLabel.setFont(FONT);

        timeLabel.setForeground(MUTED);

        // DURATION

        JLabel durationLabel = new JLabel(
                "◴  Total Time: "
                        + exam.getDuration()
                        + " minutes"
        );

        durationLabel.setFont(FONT);

        durationLabel.setForeground(MUTED);

        // DETAILS ROW

        JPanel detailsPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );

        detailsPanel.setOpaque(false);

        detailsPanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        detailsPanel.add(dateLabel);

        detailsPanel.add(timeLabel);

        detailsPanel.add(durationLabel);

        // ADD INFORMATION

        infoPanel.add(examName);

        infoPanel.add(Box.createVerticalStrut(6));

        infoPanel.add(examType);

        infoPanel.add(Box.createVerticalStrut(12));

        infoPanel.add(detailsPanel);

        // -----------------------------------------------------
        // RIGHT ACTION PANEL
        // -----------------------------------------------------

        JPanel actionPanel = new JPanel();

        actionPanel.setLayout(
                new BoxLayout(actionPanel, BoxLayout.Y_AXIS)
        );

        actionPanel.setOpaque(false);

        actionPanel.setPreferredSize(
                new Dimension(155, 100)
        );

        // STATUS

        String statusText = exam.getStatus() == null
                ? "UNKNOWN"
                : exam.getStatus().toUpperCase(Locale.ROOT);

        JLabel statusLabel = new JLabel(statusText);

        statusLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 11)
        );

        statusLabel.setForeground(BLUE);

        statusLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        // VIEW DETAILS BUTTON

        JButton detailsButton = new JButton("VIEW DETAILS");

        detailsButton.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        detailsButton.setForeground(BLUE);

        detailsButton.setBackground(WHITE);

        detailsButton.setFocusPainted(false);

        detailsButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        detailsButton.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        detailsButton.setPreferredSize(
                new Dimension(130, 35)
        );

        detailsButton.setMaximumSize(
                new Dimension(145, 38)
        );

        // EXISTING VIEW DETAILS FUNCTIONALITY

        detailsButton.addActionListener(event -> {

            new FacultyExamDetailsFrame(
                    username,
                    exam
            ).setVisible(true);

            dispose();
        });

        actionPanel.add(Box.createVerticalGlue());

        actionPanel.add(statusLabel);

        actionPanel.add(Box.createVerticalStrut(18));

        actionPanel.add(detailsButton);

        actionPanel.add(Box.createVerticalGlue());

        // -----------------------------------------------------
        // COMBINE CARD
        // -----------------------------------------------------

        examPanel.add(
                infoPanel,
                BorderLayout.CENTER
        );

        examPanel.add(
                actionPanel,
                BorderLayout.EAST
        );

        return examPanel;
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

        // Already on the Assigned Exams page.
        selectNavigationButton(assignedExamsButton);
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
    // MAIN - TESTING
    // =========================================================

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            FacultyAssignedExamsFrame frame =
                    new FacultyAssignedExamsFrame("faculty1");

            frame.setVisible(true);
        });
    }
}