package com.examoraa.ui;

import com.examoraa.dao.ExamDAO;
import com.examoraa.dao.ResultDAO;
import com.examoraa.dao.StudentDAO;
import com.examoraa.model.Exam;
import com.examoraa.model.Result;
import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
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
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExamListFrame extends JFrame {

    // =========================================================
    // THEME - MATCHES STUDENT DASHBOARD
    // =========================================================

    private static final Color NAVY = new Color(7, 29, 70);
    private static final Color NAVY_LIGHT = new Color(20, 49, 101);
    private static final Color NAVY_ACTIVE = new Color(37, 74, 173);

    private static final Color BLUE = new Color(49, 72, 211);
    private static final Color BLUE_LIGHT = new Color(235, 240, 255);
    private static final Color GOLD = new Color(245, 184, 45);

    private static final Color BACKGROUND = new Color(245, 248, 255);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT = new Color(15, 39, 84);
    private static final Color MUTED = new Color(101, 123, 171);
    private static final Color BORDER = new Color(222, 231, 248);

    private static final Color GREEN = new Color(12, 120, 88);
    private static final Color GREEN_LIGHT = new Color(226, 250, 239);

    private static final Color PURPLE = new Color(82, 67, 170);
    private static final Color PURPLE_LIGHT = new Color(240, 237, 255);

    private static final Font FONT =
            new Font("Segoe UI", Font.PLAIN, 13);

    private static final Font FONT_BOLD =
            new Font("Segoe UI", Font.BOLD, 13);

    private static final Font SECTION_FONT =
            new Font("Segoe UI", Font.BOLD, 21);

    private static final String IMAGE_DIRECTORY =
            "src/main/resources/images";

    // =========================================================
    // FIELDS
    // =========================================================

    private final String username;

    private final ExamDAO examDAO;
    private final StudentDAO studentDAO;
    private final ResultDAO resultDAO;

    private final List<Exam> allExams = new ArrayList<>();

    private int studentId = -1;

    private JPanel sidebarPanel;
    private JPanel mainContent;

    private JPanel examListPanel;
    private JPanel summaryPanel;

    private JTextField searchField;
    private JComboBox<String> examTypeFilter;

    private JLabel upcomingCountLabel;
    private JLabel registeredCountLabel;
    private JLabel completedCountLabel;
    private JLabel resultCountLabel;

    private JButton homeButton;
    private JButton availableExamsButton;
    private JButton registeredExamsButton;
    private JButton resultsButton;
    private JButton profileButton;

    private boolean sidebarVisible = true;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public ExamListFrame(String username) {

        this.username = (username == null || username.isBlank())
                ? "Student"
                : username.trim();

        this.examDAO = new ExamDAO();
        this.studentDAO = new StudentDAO();
        this.resultDAO = new ResultDAO();

        setTitle("Examorra - Available Exams");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setMinimumSize(new Dimension(1050, 700));
        setSize(1400, 900);

        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        loadExamData();

        buildInterface();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }

    // =========================================================
    // LOAD DATABASE DATA
    // =========================================================

    private void loadExamData() {

        try {

            // Get the logged-in student's ID.
            studentId = studentDAO.getStudentIdByUsername(username);

            // Clear previously loaded exams.
            allExams.clear();

            if (studentId == -1) {

                System.err.println(
                        "Student account not found: " + username
                );

                return;
            }

            // Retrieve course IDs matching the student's
            // department and semester.
            List<Integer> eligibleCourseIds =
                    studentDAO.getEligibleCourseIds(studentId);

            if (eligibleCourseIds == null || eligibleCourseIds.isEmpty()) {
                return;
            }

            // Retrieve all examinations from the database.
            List<Exam> exams = examDAO.getAllExams();

            if (exams == null || exams.isEmpty()) {
                return;
            }

            // Add only examinations belonging to eligible courses.
            for (Exam exam : exams) {

                if (eligibleCourseIds.contains(exam.getCourseId())) {

                    allExams.add(exam);
                }
            }

        } catch (Exception exception) {

            exception.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load examination information.\n"
                            + "Please check your database connection.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =========================================================
    // MAIN INTERFACE
    // =========================================================

    private void buildInterface() {

        sidebarPanel = createSidebar();

        add(sidebarPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(BACKGROUND);

        rightPanel.add(createTopBar(), BorderLayout.NORTH);

        mainContent = createMainContent();

        JScrollPane mainScrollPane = new JScrollPane(mainContent);

        mainScrollPane.setBorder(null);

        mainScrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        mainScrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        mainScrollPane.getVerticalScrollBar().setUnitIncrement(18);

        mainScrollPane.getViewport().setBackground(BACKGROUND);

        rightPanel.add(mainScrollPane, BorderLayout.CENTER);

        add(rightPanel, BorderLayout.CENTER);
    }

    // =========================================================
    // SIDEBAR - MATCHES STUDENT DASHBOARD
    // =========================================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(202, 0));

        // BRAND

        JPanel brandPanel = new JPanel(new BorderLayout(10, 0));

        brandPanel.setBackground(NAVY);
        brandPanel.setBorder(new EmptyBorder(24, 12, 25, 12));

        JLabel logo = new JLabel("◆");

        logo.setFont(new Font("Segoe UI Symbol", Font.BOLD, 26));
        logo.setForeground(GOLD);
        logo.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel brandText = new JPanel();

        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel brandName = new JLabel("EXAMORRA");

        brandName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandName.setForeground(WHITE);
        brandName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel brandSubtitle = new JLabel("STUDENT PORTAL");

        brandSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        brandSubtitle.setForeground(new Color(190, 204, 232));
        brandSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandText.add(brandName);
        brandText.add(Box.createVerticalStrut(5));
        brandText.add(brandSubtitle);

        brandPanel.add(logo, BorderLayout.WEST);
        brandPanel.add(brandText, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);

        // NAVIGATION

        JPanel navigation = new JPanel();

        navigation.setLayout(new BoxLayout(navigation, BoxLayout.Y_AXIS));
        navigation.setBackground(NAVY);
        navigation.setBorder(new EmptyBorder(10, 7, 10, 7));

        JLabel menuLabel = new JLabel("MAIN MENU");

        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuLabel.setForeground(new Color(160, 183, 222));
        menuLabel.setBorder(new EmptyBorder(4, 15, 15, 0));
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
                true,
                this::refreshExamList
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
                false,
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

        // UNIVERSITY FOOTER

        JPanel footer = new JPanel(new BorderLayout());

        footer.setBackground(NAVY);
        footer.setBorder(new EmptyBorder(5, 14, 10, 14));

        JPanel universityInfo = new JPanel();

        universityInfo.setLayout(
                new BoxLayout(universityInfo, BoxLayout.Y_AXIS)
        );

        universityInfo.setBackground(NAVY);

        JSeparator separator = new JSeparator();

        separator.setForeground(new Color(49, 72, 119));
        separator.setBackground(new Color(49, 72, 119));
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel motto = new JLabel("LEARN  ·  GROW  ·  EXCEL");

        motto.setFont(new Font("Segoe UI", Font.BOLD, 9));
        motto.setForeground(GOLD);
        motto.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel university = new JLabel("Kristu Jayanti University");

        university.setFont(new Font("Georgia", Font.BOLD, 12));
        university.setForeground(WHITE);
        university.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel location = new JLabel("Bengaluru, India");

        location.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        location.setForeground(new Color(190, 204, 232));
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

        logoutButton.setPreferredSize(new Dimension(174, 43));
        logoutButton.setMinimumSize(new Dimension(174, 43));
        logoutButton.setMaximumSize(new Dimension(174, 43));

        JPanel logoutPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 0)
        );

        logoutPanel.setBackground(NAVY);
        logoutPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        logoutPanel.add(logoutButton);

        footer.add(universityInfo, BorderLayout.CENTER);
        footer.add(logoutPanel, BorderLayout.SOUTH);

        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    // =========================================================
    // SIDEBAR BUTTONS
    // =========================================================

    private JButton createNavigationButton(
            String icon,
            String title,
            boolean selected,
            Runnable action
    ) {

        JButton button = new JButton();

        button.setLayout(new BorderLayout(10, 0));

        button.setPreferredSize(new Dimension(188, 43));
        button.setMinimumSize(new Dimension(0, 43));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));

        button.setBorder(new EmptyBorder(0, 10, 0, 8));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        button.putClientProperty("selected", selected);

        button.setBackground(selected ? NAVY_ACTIVE : NAVY);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        JLabel iconLabel = new JLabel(icon);

        iconLabel.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 19));
        iconLabel.setForeground(WHITE);
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconLabel.setPreferredSize(new Dimension(24, 32));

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
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {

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
                profileButton
        };

        for (JButton button : buttons) {

            if (button == null) {
                continue;
            }

            boolean selected = button == selectedButton;

            button.putClientProperty("selected", selected);

            button.setBackground(selected ? NAVY_ACTIVE : NAVY);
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

        menuButton.setForeground(TEXT);
        menuButton.setBackground(WHITE);
        menuButton.setBorder(new EmptyBorder(3, 5, 3, 5));
        menuButton.setFocusPainted(false);

        menuButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        menuButton.setToolTipText("Show or hide navigation");

        menuButton.addActionListener(event -> toggleSidebar());

        JLabel title = new JLabel("AVAILABLE EXAMS");

        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(TEXT);

        leftPanel.add(menuButton);
        leftPanel.add(title);

        // RIGHT SIDE - STUDENT INFORMATION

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

        JLabel role = new JLabel("Student Account");

        role.setFont(new Font("Segoe UI", Font.PLAIN, 10));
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

    private void toggleSidebar() {

        sidebarVisible = !sidebarVisible;

        sidebarPanel.setVisible(sidebarVisible);

        revalidate();
        repaint();
    }

    private JLabel createAvatar(String name, int size) {

        String initial = (name == null || name.isBlank())
                ? "S"
                : name.substring(0, 1).toUpperCase(Locale.ROOT);

        JLabel avatar = new JLabel(initial, SwingConstants.CENTER);

        avatar.setFont(new Font("Segoe UI", Font.BOLD, size / 2));
        avatar.setForeground(WHITE);
        avatar.setBackground(BLUE);
        avatar.setOpaque(true);

        avatar.setPreferredSize(new Dimension(size, size));
        avatar.setMinimumSize(new Dimension(size, size));
        avatar.setMaximumSize(new Dimension(size, size));

        return avatar;
    }

    // =========================================================
    // MAIN CONTENT
    // =========================================================

    private JPanel createMainContent() {

        JPanel page = new JPanel();

        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(13, 13, 22, 13));

        // UNIVERSITY BANNER

        JPanel banner = createUniversityBanner();

        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(banner);
        page.add(Box.createVerticalStrut(18));

        // PAGE TITLE

        JLabel heading = new JLabel("Available Exams");

        heading.setFont(new Font("Segoe UI", Font.BOLD, 29));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Browse upcoming examinations and register for the ones you are eligible for."
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(heading);
        page.add(Box.createVerticalStrut(5));
        page.add(subtitle);
        page.add(Box.createVerticalStrut(22));

        // SUMMARY CARDS

        summaryPanel = createSummaryCards();

        summaryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(summaryPanel);
        page.add(Box.createVerticalStrut(25));

        // SEARCH AND FILTER

        JPanel searchHeader = createSearchHeader();

        searchHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(searchHeader);
        page.add(Box.createVerticalStrut(17));

        // EXAM LIST

        examListPanel = new JPanel();

        examListPanel.setLayout(
                new BoxLayout(examListPanel, BoxLayout.Y_AXIS)
        );

        examListPanel.setBackground(BACKGROUND);
        examListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(examListPanel);

        refreshExamCards();

        return page;
    }

    // =========================================================
    // UNIVERSITY BANNER
    // =========================================================

    private JPanel createUniversityBanner() {

        JPanel bannerWrapper = new JPanel(new BorderLayout());

        bannerWrapper.setOpaque(false);
        bannerWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        bannerWrapper.setBorder(new EmptyBorder(0, 20, 0, 20));

        JPanel bannerPanel = new JPanel(new BorderLayout());

        bannerPanel.setBackground(NAVY);
        bannerPanel.setBorder(new LineBorder(BORDER, 1, true));

        BufferedImage bannerImage = getResourceImage("Dsbanner.png");

        if (bannerImage != null) {

            ImagePanel imagePanel = new ImagePanel(
                    bannerImage,
                    ImagePanel.CONTAIN
            );

            imagePanel.setBackground(NAVY);
            imagePanel.setOpaque(true);

            bannerPanel.add(imagePanel, BorderLayout.CENTER);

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
                        bannerImage.getHeight()
                                / (double) bannerImage.getWidth();

                int imageHeight = (int) Math.ceil(
                        imageWidth * ratio
                );

                int requiredHeight =
                        imageHeight + insets.top + insets.bottom;

                Dimension preferred = new Dimension(
                        width,
                        requiredHeight
                );

                if (!preferred.equals(bannerPanel.getPreferredSize())) {

                    bannerPanel.setPreferredSize(preferred);

                    bannerPanel.setMinimumSize(
                            new Dimension(1, requiredHeight)
                    );

                    bannerPanel.revalidate();
                }
            };

            bannerPanel.addComponentListener(new ComponentAdapter() {

                @Override
                public void componentResized(ComponentEvent event) {
                    updateBannerHeight.run();
                }
            });

            int initialWidth = 1060;

            double ratio =
                    bannerImage.getHeight()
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

            JPanel fallback = new JPanel();

            fallback.setLayout(
                    new BoxLayout(fallback, BoxLayout.Y_AXIS)
            );

            fallback.setOpaque(false);
            fallback.setBorder(new EmptyBorder(20, 25, 20, 20));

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

            bannerPanel.add(fallback, BorderLayout.CENTER);

            bannerPanel.setPreferredSize(
                    new Dimension(1060, 170)
            );

            bannerPanel.setMinimumSize(
                    new Dimension(1, 150)
            );
        }

        bannerPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        bannerWrapper.add(
                bannerPanel,
                BorderLayout.CENTER
        );

        return bannerWrapper;
    }

    // =========================================================
    // SUMMARY CARDS
    // =========================================================

    private JPanel createSummaryCards() {

        JPanel cards = new JPanel(
                new GridLayout(1, 3, 14, 0)
        );

        cards.setOpaque(false);

        int upcoming = 0;
        int registered = 0;
        int completed = 0;

        for (Exam exam : allExams) {

            boolean isRegistered = isStudentRegistered(exam);

            boolean isCompleted = isExamCompleted(exam);

            if (!isExamInPast(exam) && !isCompleted) {
                upcoming++;
            }

            if (isRegistered) {
                registered++;
            }

            if (isCompleted) {
                completed++;
            }
        }

        upcomingCountLabel = new JLabel(
                String.format("%02d", upcoming)
        );

        registeredCountLabel = new JLabel(
                String.format("%02d", registered)
        );

        completedCountLabel = new JLabel(
                String.format("%02d", completed)
        );

        cards.add(createSummaryCard(
                "▤",
                "Upcoming Exams",
                upcomingCountLabel,
                BLUE,
                BLUE_LIGHT
        ));

        cards.add(createSummaryCard(
                "♙",
                "Registered",
                registeredCountLabel,
                PURPLE,
                PURPLE_LIGHT
        ));

        cards.add(createSummaryCard(
                "✓",
                "Completed",
                completedCountLabel,
                GREEN,
                GREEN_LIGHT
        ));

        cards.setPreferredSize(new Dimension(900, 105));
        cards.setMinimumSize(new Dimension(500, 100));
        cards.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 110)
        );

        return cards;
    }

    private JPanel createSummaryCard(
            String icon,
            String title,
            JLabel count,
            Color accent,
            Color iconBackground
    ) {

        JPanel card = new JPanel(new BorderLayout(15, 0));

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(14, 15, 14, 15)
                )
        );

        JPanel iconPanel = new JPanel(new GridBagLayout());

        iconPanel.setBackground(iconBackground);
        iconPanel.setPreferredSize(new Dimension(65, 65));
        iconPanel.setMinimumSize(new Dimension(65, 65));

        JLabel iconLabel = new JLabel(icon);

        iconLabel.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 30)
        );

        iconLabel.setForeground(accent);

        iconPanel.add(iconLabel);

        JPanel details = new JPanel();

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        details.setOpaque(false);

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(FONT_BOLD);
        titleLabel.setForeground(TEXT);

        count.setFont(new Font("Segoe UI", Font.BOLD, 29));
        count.setForeground(accent);

        details.add(titleLabel);
        details.add(Box.createVerticalStrut(3));
        details.add(count);

        card.add(iconPanel, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);

        return card;
    }

    // =========================================================
    // SEARCH AND FILTER
    // =========================================================

    private JPanel createSearchHeader() {

        JPanel header = new JPanel(new BorderLayout(15, 0));

        header.setOpaque(false);

        JLabel sectionTitle = new JLabel("Upcoming Examinations");

        sectionTitle.setFont(SECTION_FONT);
        sectionTitle.setForeground(TEXT);

        header.add(sectionTitle, BorderLayout.WEST);

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        controls.setOpaque(false);

        // Search field

        JPanel searchContainer = new JPanel(new BorderLayout(8, 0));

        searchContainer.setBackground(WHITE);

        searchContainer.setBorder(
                new LineBorder(new Color(205, 216, 240), 1, true)
        );

        searchContainer.setPreferredSize(new Dimension(320, 42));

        JLabel searchIcon = new JLabel("⌕");

        searchIcon.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 26)
        );

        searchIcon.setForeground(TEXT);

        searchIcon.setBorder(new EmptyBorder(0, 10, 0, 0));

        searchField = new JTextField();

        searchField.setFont(FONT);
        searchField.setForeground(TEXT);
        searchField.setBackground(WHITE);
        searchField.setBorder(new EmptyBorder(5, 2, 5, 8));

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search exams..."
        );

        searchContainer.add(searchIcon, BorderLayout.WEST);
        searchContainer.add(searchField, BorderLayout.CENTER);

        // Exam type filter

        examTypeFilter = new JComboBox<>();

        examTypeFilter.addItem("All exam types");

        for (Exam exam : allExams) {

            String type = getExamType(exam);

            if (!containsComboItem(examTypeFilter, type)) {
                examTypeFilter.addItem(type);
            }
        }

        examTypeFilter.setFont(FONT);
        examTypeFilter.setForeground(TEXT);
        examTypeFilter.setBackground(WHITE);
        examTypeFilter.setPreferredSize(new Dimension(180, 42));

        controls.add(searchContainer);
        controls.add(examTypeFilter);

        header.add(controls, BorderLayout.EAST);

        // Search listener

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent event) {
                        refreshExamCards();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent event) {
                        refreshExamCards();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent event) {
                        refreshExamCards();
                    }
                }
        );

        examTypeFilter.addActionListener(event -> refreshExamCards());

        return header;
    }

    private boolean containsComboItem(
            JComboBox<String> comboBox,
            String value
    ) {

        for (int i = 0; i < comboBox.getItemCount(); i++) {

            if (comboBox.getItemAt(i).equalsIgnoreCase(value)) {
                return true;
            }
        }

        return false;
    }

    // =========================================================
    // REFRESH EXAM CARDS
    // =========================================================

    private void refreshExamCards() {

        if (examListPanel == null) {
            return;
        }

        examListPanel.removeAll();

        String query = searchField == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);

        String selectedType = examTypeFilter == null
                ? "All exam types"
                : (String) examTypeFilter.getSelectedItem();

        int visibleCount = 0;

        for (Exam exam : allExams) {

            String examName = exam.getExamName() == null
                    ? ""
                    : exam.getExamName();

            String examType = getExamType(exam);

            boolean matchesSearch =
                    query.isEmpty()
                            || examName.toLowerCase(Locale.ROOT).contains(query)
                            || examType.toLowerCase(Locale.ROOT).contains(query);

            boolean matchesType =
                    selectedType == null
                            || selectedType.equals("All exam types")
                            || examType.equalsIgnoreCase(selectedType);

            if (!matchesSearch || !matchesType) {
                continue;
            }

            examListPanel.add(createExamCard(exam));

            examListPanel.add(Box.createVerticalStrut(12));

            visibleCount++;
        }

        if (visibleCount == 0) {

            JPanel emptyPanel = createEmptyPanel(
                    allExams.isEmpty()
                            ? "No examinations are currently available."
                            : "No examinations match your search."
            );

            examListPanel.add(emptyPanel);
        }

        if (resultCountLabel != null) {

            resultCountLabel.setText(
                    visibleCount + (
                            visibleCount == 1
                                    ? " examination"
                                    : " examinations"
                    )
            );
        }

        examListPanel.revalidate();
        examListPanel.repaint();
    }

    // =========================================================
    // EXAM CARD
    // =========================================================

    private JPanel createExamCard(Exam exam) {

        JPanel card = new JPanel(new BorderLayout(16, 0));

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(16, 17, 16, 17)
                )
        );

        card.setMinimumSize(new Dimension(400, 118));

        card.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 135)
        );

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // EXAM ICON

        Color iconColor = getExamAccentColor(exam);
        Color iconBackground = getExamIconBackground(exam);

        JPanel iconPanel = new JPanel(new GridBagLayout());

        iconPanel.setBackground(iconBackground);
        iconPanel.setPreferredSize(new Dimension(78, 78));
        iconPanel.setMinimumSize(new Dimension(78, 78));

        JLabel icon = new JLabel("▤");

        icon.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 38)
        );

        icon.setForeground(iconColor);

        iconPanel.add(icon);

        card.add(iconPanel, BorderLayout.WEST);

        // EXAM INFORMATION

        JPanel information = new JPanel();

        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS)
        );

        information.setOpaque(false);

        JLabel name = new JLabel(
                exam.getExamName() == null
                        ? "Examination"
                        : exam.getExamName()
        );

        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        name.setForeground(TEXT);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);

        String type = getExamType(exam);

        JLabel typeDetails = new JLabel(
                type
                        + "   •   "
                        + exam.getTotalMarks()
                        + " Marks   •   "
                        + exam.getDuration()
                        + " minutes"
        );

        typeDetails.setFont(FONT);
        typeDetails.setForeground(MUTED);
        typeDetails.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel dateTime = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 0)
        );

        dateTime.setOpaque(false);
        dateTime.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel calendarIcon = new JLabel("▦");

        calendarIcon.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 17)
        );

        calendarIcon.setForeground(BLUE);

        JLabel date = new JLabel(
                "Date: " + formatExamDate(exam)
        );

        date.setFont(FONT);
        date.setForeground(MUTED);

        JLabel clockIcon = new JLabel("◷");

        clockIcon.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 18)
        );

        clockIcon.setForeground(BLUE);

        JLabel time = new JLabel(
                "Time: " + formatExamTime(exam)
        );

        time.setFont(FONT);
        time.setForeground(MUTED);

        dateTime.add(calendarIcon);
        dateTime.add(date);
        dateTime.add(Box.createHorizontalStrut(12));
        dateTime.add(clockIcon);
        dateTime.add(time);

        information.add(name);
        information.add(Box.createVerticalStrut(5));
        information.add(typeDetails);
        information.add(Box.createVerticalStrut(7));
        information.add(dateTime);

        card.add(information, BorderLayout.CENTER);

        // ACTION BUTTON

        JPanel actionPanel = new JPanel(
                new GridBagLayout()
        );

        actionPanel.setOpaque(false);

        JButton actionButton = createExamActionButton(exam);

        actionPanel.add(actionButton);

        card.add(actionPanel, BorderLayout.EAST);

        return card;
    }

    // =========================================================
    // EXAM ACTION BUTTON
    // =========================================================

    private JButton createExamActionButton(Exam exam) {

        boolean registered = isStudentRegistered(exam);
        boolean completed = isExamCompleted(exam);

        JButton button;

        // COMPLETED

        if (completed) {

            button = new JButton("COMPLETED ✓");

            styleStatusButton(
                    button,
                    new Color(239, 241, 245),
                    new Color(112, 123, 143)
            );

            button.setEnabled(false);

            return button;
        }

        // MID-TERM EXAMINATION

        if (isMidTermExam(exam)) {

            if (registered) {

                button = new JButton("START EXAM");

                stylePrimaryButton(button);

                button.addActionListener(event ->
                        startMidTermExam(exam)
                );

            } else {

                button = new JButton("REGISTER");

                stylePrimaryButton(button);

                button.addActionListener(event ->
                        registerForMidTerm(exam)
                );
            }

            return button;
        }

        // OTHER EXAMINATIONS

        if (registered) {

            button = new JButton("REGISTERED ✓");

            styleStatusButton(
                    button,
                    new Color(226, 237, 255),
                    BLUE
            );

            button.setEnabled(false);

        } else {

            button = new JButton("REGISTER");

            stylePrimaryButton(button);

            button.addActionListener(event ->
                    registerForOtherExam(exam, button)
            );
        }

        return button;
    }

    private void stylePrimaryButton(JButton button) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));

        button.setForeground(WHITE);
        button.setBackground(BLUE);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(new Dimension(145, 43));
        button.setMinimumSize(new Dimension(145, 43));
        button.setMaximumSize(new Dimension(145, 43));
    }

    private void styleStatusButton(
            JButton button,
            Color background,
            Color foreground
    ) {

        button.setFont(new Font("Segoe UI", Font.BOLD, 12));

        button.setForeground(foreground);
        button.setBackground(background);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(Cursor.getDefaultCursor());

        button.setPreferredSize(new Dimension(145, 43));
        button.setMinimumSize(new Dimension(145, 43));
        button.setMaximumSize(new Dimension(145, 43));
    }

    // =========================================================
    // REGISTRATION
    // =========================================================

    private void registerForMidTerm(Exam exam) {

        if (studentId == -1) {

            showRegistrationError("Student account not found.");

            return;
        }

        boolean registered = examDAO.registerStudentForExam(
                studentId,
                exam.getExamId()
        );

        if (registered) {

            JOptionPane.showMessageDialog(
                    this,
                    "Successfully registered for "
                            + exam.getExamName()
                            + ".\n\n"
                            + "You can now start the Mid-Term Examination.",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            refreshExamList();

        } else {

            showRegistrationError(
                    "Unable to register for this examination."
            );
        }
    }

    private void registerForOtherExam(
            Exam exam,
            JButton button
    ) {

        if (studentId == -1) {

            showRegistrationError("Student account not found.");

            return;
        }

        button.setEnabled(false);

        boolean registered;

        try {

            registered = examDAO.registerStudentForExam(
                    studentId,
                    exam.getExamId()
            );

        } catch (Exception exception) {

            exception.printStackTrace();

            button.setEnabled(true);

            showRegistrationError(
                    "An error occurred while registering."
            );

            return;
        }

        if (registered) {

            JOptionPane.showMessageDialog(
                    this,
                    "Successfully registered for "
                            + exam.getExamName()
                            + ".",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

            refreshExamList();

        } else {

            button.setEnabled(true);

            showRegistrationError(
                    "Unable to register for this examination."
            );
        }
    }

    private void startMidTermExam(Exam exam) {

        if (studentId == -1) {

            showRegistrationError("Student account not found.");

            return;
        }

        /*
         * Recheck the database immediately before starting
         * to prevent a completed exam from being reopened.
         */

        Result existingResult = resultDAO.getResult(
                studentId,
                exam.getExamId()
        );

        if (existingResult != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "You have already completed this Mid-Term Examination.",
                    "Exam Already Completed",
                    JOptionPane.INFORMATION_MESSAGE
            );

            refreshExamList();

            return;
        }

        /*
         * Preserve the existing mid-term examination flow.
         */

        StudentMidTermExamFrame examFrame =
                new StudentMidTermExamFrame(
                        username,
                        exam
                );

        examFrame.setVisible(true);

        dispose();
    }

    private void showRegistrationError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Registration Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================================================
    // EMPTY STATE
    // =========================================================

    private JPanel createEmptyPanel(String message) {

        JPanel panel = new JPanel(
                new GridBagLayout()
        );

        panel.setBackground(WHITE);

        panel.setBorder(
                new LineBorder(BORDER, 1, true)
        );

        panel.setPreferredSize(new Dimension(700, 150));
        panel.setMinimumSize(new Dimension(350, 130));
        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 160)
        );

        JPanel content = new JPanel();

        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setOpaque(false);

        JLabel icon = new JLabel("▤");

        icon.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 32)
        );

        icon.setForeground(MUTED);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(message);

        label.setFont(FONT);
        label.setForeground(MUTED);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(icon);
        content.add(Box.createVerticalStrut(8));
        content.add(label);

        panel.add(content);

        return panel;
    }

    // =========================================================
    // EXAM STATUS
    // =========================================================

    private boolean isStudentRegistered(Exam exam) {

        if (studentId == -1) {
            return false;
        }

        try {

            return examDAO.isStudentRegistered(
                    studentId,
                    exam.getExamId()
            );

        } catch (Exception exception) {

            exception.printStackTrace();

            return false;
        }
    }

    private boolean isExamCompleted(Exam exam) {

        if (studentId == -1 || !isStudentRegistered(exam)) {
            return false;
        }

        try {

            Result result = resultDAO.getResult(
                    studentId,
                    exam.getExamId()
            );

            return result != null;

        } catch (Exception exception) {

            exception.printStackTrace();

            return false;
        }
    }

    private boolean isMidTermExam(Exam exam) {

        return exam.getExamType() != null
                && exam.getExamType().equalsIgnoreCase(
                "Mid-Term Examination"
        );
    }

    private boolean isExamInPast(Exam exam) {

        LocalDate examDate = parseExamDate(exam);

        if (examDate == null) {
            return false;
        }

        return examDate.isBefore(LocalDate.now());
    }

    // =========================================================
    // EXAM DATE AND TIME
    // =========================================================

    private String formatExamDate(Exam exam) {

        Object date = exam.getExamDate();

        if (date == null) {
            return "Not scheduled";
        }

        LocalDate parsed = parseExamDate(exam);

        if (parsed != null) {

            return parsed.format(
                    DateTimeFormatter.ofPattern("dd MMM yyyy")
            );
        }

        return date.toString();
    }

    private LocalDate parseExamDate(Exam exam) {

        Object date = exam.getExamDate();

        if (date == null) {
            return null;
        }

        if (date instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }

        if (date instanceof java.util.Date utilDate) {

            return utilDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
        }

        String value = date.toString().trim();

        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ignored) {
            // Try other common date formats below.
        }

        DateTimeFormatter[] formats = {
                DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH),
                DateTimeFormatter.ofPattern("dd-MM-yyyy"),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd")
        };

        for (DateTimeFormatter formatter : formats) {

            try {

                return LocalDate.parse(value, formatter);

            } catch (DateTimeParseException ignored) {
                // Try the next format.
            }
        }

        return null;
    }

    private String formatExamTime(Exam exam) {

        Object startTime = exam.getStartTime();

        if (startTime == null) {
            return "Not scheduled";
        }

        if (startTime instanceof java.sql.Time sqlTime) {

            return sqlTime.toLocalTime().format(
                    DateTimeFormatter.ofPattern("hh:mm a")
            );
        }

        if (startTime instanceof LocalTime localTime) {

            return localTime.format(
                    DateTimeFormatter.ofPattern("hh:mm a")
            );
        }

        if (startTime instanceof LocalDateTime dateTime) {

            return dateTime.toLocalTime().format(
                    DateTimeFormatter.ofPattern("hh:mm a")
            );
        }

        if (startTime instanceof java.util.Date utilDate) {

            return utilDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalTime()
                    .format(DateTimeFormatter.ofPattern("hh:mm a"));
        }

        String value = startTime.toString().trim();

        try {

            return LocalTime.parse(value).format(
                    DateTimeFormatter.ofPattern("hh:mm a")
            );

        } catch (DateTimeParseException ignored) {
            // Preserve the original value if it has another format.
        }

        return value;
    }

    private String getExamType(Exam exam) {

        return exam.getExamType() == null
                || exam.getExamType().isBlank()
                ? "Examination"
                : exam.getExamType();
    }

    // =========================================================
    // EXAM CARD COLOURS
    // =========================================================

    private Color getExamAccentColor(Exam exam) {

        if (isExamCompleted(exam)) {
            return GREEN;
        }

        if (isStudentRegistered(exam)) {
            return PURPLE;
        }

        String type = getExamType(exam).toLowerCase(Locale.ROOT);

        if (type.contains("internal")) {
            return new Color(220, 145, 0);
        }

        if (type.contains("semester")) {
            return PURPLE;
        }

        return BLUE;
    }

    private Color getExamIconBackground(Exam exam) {

        if (isExamCompleted(exam)) {
            return GREEN_LIGHT;
        }

        if (isStudentRegistered(exam)) {
            return PURPLE_LIGHT;
        }

        String type = getExamType(exam).toLowerCase(Locale.ROOT);

        if (type.contains("internal")) {
            return new Color(255, 247, 226);
        }

        if (type.contains("semester")) {
            return PURPLE_LIGHT;
        }

        return BLUE_LIGHT;
    }

    // =========================================================
    // REFRESH EXAM LIST
    // =========================================================

    private void refreshExamList() {

        loadExamData();

        refreshSummaryCounts();
        refreshExamCards();
    }

    private void refreshSummaryCounts() {

        if (upcomingCountLabel == null) {
            return;
        }

        int upcoming = 0;
        int registered = 0;
        int completed = 0;

        for (Exam exam : allExams) {

            boolean isRegistered = isStudentRegistered(exam);
            boolean isCompleted = isExamCompleted(exam);

            if (!isExamInPast(exam) && !isCompleted) {
                upcoming++;
            }

            if (isRegistered) {
                registered++;
            }

            if (isCompleted) {
                completed++;
            }
        }

        upcomingCountLabel.setText(
                String.format("%02d", upcoming)
        );

        registeredCountLabel.setText(
                String.format("%02d", registered)
        );

        completedCountLabel.setText(
                String.format("%02d", completed)
        );
    }

    // =========================================================
    // NAVIGATION
    // =========================================================

    private void openDashboard() {

        new StudentDashboard(username).setVisible(true);

        dispose();
    }

    private void openRegisteredExams() {

        new RegisteredExamsFrame(username).setVisible(true);

        dispose();
    }

    private void openResults() {

        new ResultsFrame(username).setVisible(true);

        dispose();
    }

    private void openAccountDetails() {

        new AccountDetailsFrame(
                username,
                "STUDENT",
                this
        ).setVisible(true);

        setVisible(false);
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

        URL resource = getClass().getResource("/images/" + filename);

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

            setBackground(BACKGROUND);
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

            ExamListFrame frame = new ExamListFrame("testuser");

            frame.setVisible(true);
        });
    }
}