package com.examoraa.ui;

import com.examoraa.dao.ExamDAO;
import com.examoraa.model.Exam;
import com.examoraa.model.SeatingArrangement;
import com.examoraa.model.Student;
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
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FacultyExamDetailsFrame extends JFrame {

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
    // EXISTING PAGE-SPECIFIC COLOURS
    // ==================================================

    private final Color PAGE_PURPLE =
            new Color(
                    108,
                    62,
                    210
            );

    private final Color DARK_TEXT =
            new Color(
                    30,
                    35,
                    60
            );

    private final Color LIGHT_TEXT =
            new Color(
                    100,
                    105,
                    130
            );

    private final Color PAGE_BACKGROUND =
            new Color(
                    247,
                    247,
                    251
            );

    private final Color PAGE_BORDER =
            new Color(
                    232,
                    232,
                    238
            );

    private final Color TAB_BACKGROUND =
            new Color(
                    244,
                    244,
                    248
            );

    // ==================================================
    // DATA
    // ==================================================

    private final String username;
    private final Exam exam;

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

    public FacultyExamDetailsFrame(
            String username,
            Exam exam
    ) {

        this.username = username;
        this.exam = exam;


        setTitle(
                "Examorra - Exam Details"
        );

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
        // HEADER
        // ==================================================


        // ==================================================
        // CONTENT PANEL
        // ==================================================

        // Content is built inside buildInterface via createMainContent()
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

        JScrollPane scrollPane =
                new JScrollPane(
                        mainContent
                );

        scrollPane.setBorder(
                null
        );

        scrollPane.getViewport()
                .setBackground(
                        BACKGROUND
                );

        scrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(
                        16
                );

        rightPanel.add(
                scrollPane,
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
                true,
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

        JLabel title = new JLabel("EXAM DETAILS");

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

        JPanel contentPanel =
                new JPanel();

        contentPanel.setLayout(
                new BoxLayout(
                        contentPanel,
                        BoxLayout.Y_AXIS
                )
        );

        contentPanel.setBackground(
                BACKGROUND
        );

        contentPanel.setBorder(
                new EmptyBorder(
                        13,
                        13,
                        25,
                        13
                )
        );

        // -----------------------------------------------------
        // UNIVERSITY BANNER
        // -----------------------------------------------------

        JPanel banner = createUniversityBanner();

        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(banner);

        contentPanel.add(
                Box.createVerticalStrut(
                        35
                )
        );

        // ==================================================
        // EXAM TITLE
        // ==================================================

        JLabel examNameLabel =
                new JLabel(
                        exam.getExamName()
                );

        examNameLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        28
                )
        );

        examNameLabel.setForeground(
                DARK_TEXT
        );

        examNameLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        // ==================================================
        // SUBTITLE
        // ==================================================

        JLabel subtitleLabel =
                new JLabel(
                        "View registered students and seating arrangements."
                );

        subtitleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        14
                )
        );

        subtitleLabel.setForeground(
                LIGHT_TEXT
        );

        subtitleLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        contentPanel.add(
                examNameLabel
        );

        contentPanel.add(
                Box.createVerticalStrut(
                        5
                )
        );

        contentPanel.add(
                subtitleLabel
        );

        contentPanel.add(
                Box.createVerticalStrut(
                        22
                )
        );


        // ==================================================
        // EXAM INFORMATION CARD
        // ==================================================

        JPanel examInfoCard =
                createExamInfoCard();

        examInfoCard.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        contentPanel.add(
                examInfoCard
        );

        contentPanel.add(
                Box.createVerticalStrut(
                        22
                )
        );


        // ==================================================
        // TABS
        // ==================================================

        JTabbedPane tabbedPane =
                new JTabbedPane();

        tabbedPane.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        tabbedPane.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        tabbedPane.setBackground(
                Color.WHITE
        );

        tabbedPane.setForeground(
                DARK_TEXT
        );


        // ==================================================
        // REGISTERED STUDENTS TAB
        // ==================================================

        JPanel registeredStudentsPanel =
                createRegisteredStudentsPanel();

        tabbedPane.addTab(
                "Registered Students",
                registeredStudentsPanel
        );


        // ==================================================
        // SEATING TAB
        // ==================================================

        JPanel seatingPanel =
                createSeatingPanel();

        tabbedPane.addTab(
                "Seating Arrangements",
                seatingPanel
        );


        contentPanel.add(
                tabbedPane
        );


        return contentPanel;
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
    // EXAM INFORMATION CARD
    // ==================================================

    private JPanel createExamInfoCard() {

        JPanel card =
                new JPanel(
                        new GridLayout(
                                2,
                                2,
                                0,
                                18
                        )
                );

        card.setBackground(
                Color.WHITE
        );

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                PAGE_BORDER
                        ),
                        new EmptyBorder(
                                20,
                                24,
                                20,
                                24
                        )
                )
        );


        // ==================================================
        // EXAM TYPE
        // ==================================================

        JPanel typePanel =
                createInfoItem(
                        "Exam Type",
                        exam.getExamType()
                );


        // ==================================================
        // DURATION
        // ==================================================

        JPanel durationPanel =
                createInfoItem(
                        "Total Duration",
                        exam.getDuration()
                                + " minutes"
                );


        // ==================================================
        // DATE
        // ==================================================

        String formattedDate =
                "N/A";

        if (
                exam.getExamDate() != null
        ) {

            DateTimeFormatter dateFormatter =
                    DateTimeFormatter.ofPattern(
                            "dd MMMM yyyy"
                    );

            formattedDate =
                    exam.getExamDate()
                            .format(
                                    dateFormatter
                            );
        }


        JPanel datePanel =
                createInfoItem(
                        "Exam Date",
                        formattedDate
                );


        // ==================================================
        // TIME
        // ==================================================

        String formattedTime =
                "N/A";

        if (
                exam.getStartTime() != null
        ) {

            DateTimeFormatter timeFormatter =
                    DateTimeFormatter.ofPattern(
                            "hh:mm a"
                    );

            formattedTime =
                    exam.getStartTime()
                            .format(
                                    timeFormatter
                            );
        }


        JPanel timePanel =
                createInfoItem(
                        "Exam Time",
                        formattedTime
                );


        card.add(
                typePanel
        );

        card.add(
                durationPanel
        );

        card.add(
                datePanel
        );

        card.add(
                timePanel
        );


        return card;
    }


    // ==================================================
    // INFO ITEM
    // ==================================================

    private JPanel createInfoItem(
            String title,
            String value
    ) {

        JPanel panel =
                new JPanel();

        panel.setLayout(
                new BoxLayout(
                        panel,
                        BoxLayout.Y_AXIS
                )
        );

        panel.setBackground(
                Color.WHITE
        );


        JLabel titleLabel =
                new JLabel(
                        title
                );

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        titleLabel.setForeground(
                LIGHT_TEXT
        );

        titleLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        JLabel valueLabel =
                new JLabel(
                        value
                );

        valueLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        15
                )
        );

        valueLabel.setForeground(
                DARK_TEXT
        );

        valueLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );


        panel.add(
                titleLabel
        );

        panel.add(
                Box.createVerticalStrut(
                        5
                )
        );

        panel.add(
                valueLabel
        );


        return panel;
    }


    // ==================================================
    // REGISTERED STUDENTS PANEL
    // ==================================================

    private JPanel createRegisteredStudentsPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );

        panel.setBackground(
                Color.WHITE
        );

        panel.setBorder(
                new EmptyBorder(
                        14,
                        10,
                        10,
                        10
                )
        );


        // ==================================================
        // DATABASE
        // ==================================================

        ExamDAO examDAO =
                new ExamDAO();

        List<Student> students =
                examDAO.getRegisteredStudentsByExamId(
                        exam.getExamId()
                );


        // ==================================================
        // TABLE MODEL
        // ==================================================

        String[] columns = {

                "Student ID",
                "Name",
                "Email",
                "Department",
                "Semester"
        };


        DefaultTableModel model =
                new DefaultTableModel(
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


        // ==================================================
        // ADD STUDENTS
        // ==================================================

        for (
                Student student :
                students
        ) {

            model.addRow(
                    new Object[]{

                            // USER-FACING STUDENT ID
                            student.getStudentCode(),

                            student.getName(),

                            student.getEmail(),

                            // DEPARTMENT NAME
                            student.getDepartmentName(),

                            // SEMESTER NAME
                            student.getSemesterName()
                    }
            );
        }


        JTable table =
                new JTable(
                        model
                );

        styleTable(
                table
        );


        // ==================================================
        // EMPTY MESSAGE
        // ==================================================

        if (
                students.isEmpty()
        ) {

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

            panel.add(
                    emptyLabel,
                    BorderLayout.CENTER
            );

        } else {

            JScrollPane tableScrollPane =
                    new JScrollPane(
                            table
                    );

            tableScrollPane.setBorder(
                    BorderFactory.createLineBorder(
                            PAGE_BORDER
                    )
            );

            tableScrollPane.setHorizontalScrollBarPolicy(
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            panel.add(
                    tableScrollPane,
                    BorderLayout.CENTER
            );
        }


        return panel;
    }


    // ==================================================
    // SEATING PANEL
    // ==================================================

    private JPanel createSeatingPanel() {

        JPanel panel =
                new JPanel(
                        new BorderLayout()
                );

        panel.setBackground(
                Color.WHITE
        );

        panel.setBorder(
                new EmptyBorder(
                        14,
                        10,
                        10,
                        10
                )
        );


        // ==================================================
        // DATABASE
        // ==================================================

        ExamDAO examDAO =
                new ExamDAO();

        List<SeatingArrangement>
                seatingArrangements =
                examDAO.getSeatingArrangementsByExamId(
                        exam.getExamId()
                );


        // ==================================================
        // TABLE MODEL
        // ==================================================

        String[] columns = {

                "Student ID",
                "Student Name",
                "Room Number",
                "Floor",
                "Seat Number"
        };


        DefaultTableModel model =
                new DefaultTableModel(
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


        // ==================================================
        // ADD SEATING DATA
        // ==================================================

        for (
                SeatingArrangement seating
                : seatingArrangements
        ) {

            model.addRow(
                    new Object[]{

                            seating.getStudentId(),

                            seating.getStudentName(),

                            seating.getRoomNumber(),

                            seating.getFloorNumber(),

                            seating.getSeatNumber()
                    }
            );
        }


        JTable table =
                new JTable(
                        model
                );

        styleTable(
                table
        );


        // ==================================================
        // EMPTY MESSAGE
        // ==================================================

        if (
                seatingArrangements.isEmpty()
        ) {

            JLabel emptyLabel =
                    new JLabel(
                            "No seating arrangement has been assigned for this exam."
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

            panel.add(
                    emptyLabel,
                    BorderLayout.CENTER
            );

        } else {

            JScrollPane tableScrollPane =
                    new JScrollPane(
                            table
                    );

            tableScrollPane.setBorder(
                    BorderFactory.createLineBorder(
                            PAGE_BORDER
                    )
            );

            tableScrollPane.setHorizontalScrollBarPolicy(
                    ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
            );

            panel.add(
                    tableScrollPane,
                    BorderLayout.CENTER
            );
        }


        return panel;
    }


    // ==================================================
    // TABLE STYLING
    // ==================================================

    private void styleTable(
            JTable table
    ) {

        table.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        table.setForeground(
                DARK_TEXT
        );

        table.setBackground(
                Color.WHITE
        );

        table.setRowHeight(
                34
        );

        table.setShowGrid(
                true
        );

        table.setGridColor(
                PAGE_BORDER
        );

        table.setIntercellSpacing(
                new Dimension(
                        0,
                        1
                )
        );

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );


        // ==================================================
        // TABLE HEADER
        // ==================================================

        table.getTableHeader()
                .setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                13
                        )
                );

        table.getTableHeader()
                .setForeground(
                        DARK_TEXT
                );

        table.getTableHeader()
                .setBackground(
                        TAB_BACKGROUND
                );

        table.getTableHeader()
                .setPreferredSize(
                        new Dimension(
                                0,
                                38
                        )
                );

        table.getTableHeader()
                .setReorderingAllowed(
                        false
                );


        // ==================================================
        // CENTER CELL CONTENT
        // ==================================================

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(
                SwingConstants.CENTER
        );


        for (
                int column = 0;
                column < table.getColumnCount();
                column++
        ) {

            table.getColumnModel()
                    .getColumn(column)
                    .setCellRenderer(
                            centerRenderer
                    );
        }


        // ==================================================
        // NAME / EMAIL ALIGNMENT
        // ==================================================

        if (
                table.getColumnCount() > 1
        ) {

            DefaultTableCellRenderer leftRenderer =
                    new DefaultTableCellRenderer();

            leftRenderer.setHorizontalAlignment(
                    SwingConstants.LEFT
            );

            table.getColumnModel()
                    .getColumn(1)
                    .setCellRenderer(
                            leftRenderer
                    );
        }

        if (
                table.getColumnCount() > 2
        ) {

            DefaultTableCellRenderer leftRenderer =
                    new DefaultTableCellRenderer();

            leftRenderer.setHorizontalAlignment(
                    SwingConstants.LEFT
            );

            table.getColumnModel()
                    .getColumn(2)
                    .setCellRenderer(
                            leftRenderer
                    );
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

        // Already on the Assigned Exams section (exam details belong to it).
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


    // ==================================================
    // MAIN
    // ==================================================

    public static void main(
            String[] args
    ) {

        FlatLightLaf.setup();


        SwingUtilities.invokeLater(() -> {

            ExamDAO examDAO =
                    new ExamDAO();

            Exam exam =
                    examDAO.getExamById(
                            1
                    );


            if (
                    exam != null
            ) {

                new FacultyExamDetailsFrame(
                        "faculty1",
                        exam
                ).setVisible(
                        true
                );

            } else {

                JOptionPane.showMessageDialog(
                        null,
                        "Exam with ID 1 was not found.",
                        "Examorra",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}