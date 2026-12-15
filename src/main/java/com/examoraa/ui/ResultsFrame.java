package com.examoraa.ui;

import com.examoraa.dao.StudentDAO;
import com.examoraa.util.DBConnection;
import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ResultsFrame extends JFrame {

    // =========================================================
    // THEME - MATCHES EXAM LIST
    // =========================================================

    private static final Color NAVY = new Color(7, 29, 70);
    private static final Color NAVY_LIGHT = new Color(20, 49, 101);
    private static final Color NAVY_ACTIVE = new Color(82, 67, 170);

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

    private static final Color RED = new Color(190, 65, 65);
    private static final Color RED_LIGHT = new Color(255, 235, 235);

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

    private JPanel sidebarPanel;

    private JButton homeButton;
    private JButton availableExamsButton;
    private JButton registeredExamsButton;
    private JButton resultsButton;
    private JButton profileButton;

    private boolean sidebarVisible = true;

    private JTextField searchField;
    private JComboBox<String> examTypeFilter;

    private JTable resultsTable;
    private DefaultTableModel tableModel;

    private JLabel totalCountLabel;
    private JLabel completedCountLabel;
    private JLabel pendingCountLabel;
    private JLabel percentageLabel;
    private JLabel resultCountLabel;

    private final List<CourseResultRow> allCourseResults =
            new ArrayList<>();

    private int studentId = -1;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public ResultsFrame(String username) {

        this.username = (username == null || username.isBlank())
                ? "Student"
                : username.trim();

        setTitle("Examorra - My Results");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setMinimumSize(new Dimension(1050, 700));
        setSize(1400, 900);

        setLayout(new BorderLayout());

        getContentPane().setBackground(BACKGROUND);

        loadResultData();

        buildInterface();

        setExtendedState(JFrame.MAXIMIZED_BOTH);

        setLocationRelativeTo(null);
    }

    // =========================================================
    // LOAD RESULT DATA
    // =========================================================

    private void loadResultData() {

        StudentDAO studentDAO = new StudentDAO();

        studentId = studentDAO.getStudentIdByUsername(username);

        allCourseResults.clear();

        if (studentId == -1) {
            return;
        }

        String sql = """
                SELECT
                    c.course_id,
                    c.course_name,
                    e.exam_type,
                    r.score,
                    r.verification_status
                FROM results r
                JOIN exams e
                    ON r.exam_id = e.exam_id
                JOIN courses c
                    ON e.course_id = c.course_id
                WHERE r.student_id = ?
                ORDER BY c.course_name, e.exam_type
                """;

        try (
                Connection connection = DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                Map<Integer, CourseResultRow> courseRows =
                        new LinkedHashMap<>();

                while (resultSet.next()) {

                    int courseId = resultSet.getInt("course_id");

                    String courseName =
                            resultSet.getString("course_name");

                    String examType =
                            resultSet.getString("exam_type");

                    int score =
                            resultSet.getInt("score");

                    String verificationStatus =
                            resultSet.getString("verification_status");

                    CourseResultRow row = courseRows.get(courseId);

                    if (row == null) {

                        row = new CourseResultRow(courseName);

                        courseRows.put(courseId, row);
                    }

                    // -----------------------------------------
                    // SEMESTER EXAMINATION
                    // -----------------------------------------

                    if ("Semester Examination".equalsIgnoreCase(examType)) {

                        if ("VERIFIED".equalsIgnoreCase(verificationStatus)) {

                            row.semesterScore = score;

                            row.semesterResult = score + " / 80";

                        } else {

                            row.semesterScore = null;

                            row.semesterResult = "Pending";
                        }
                    }

                    // -----------------------------------------
                    // MID-TERM EXAMINATION
                    // -----------------------------------------

                    else if ("Mid-Term Examination".equalsIgnoreCase(examType)) {

                        if ("VERIFIED".equalsIgnoreCase(verificationStatus)) {

                            row.midTermScore = score;

                            row.midTermResult = score + " / 20";

                        } else {

                            row.midTermScore = null;

                            row.midTermResult = "Pending";
                        }
                    }
                }

                allCourseResults.addAll(courseRows.values());
            }

        } catch (Exception exception) {

            exception.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load examination results.\n\n"
                            + exception.getMessage(),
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

        JPanel mainContent = createMainContent();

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
    // SIDEBAR
    // =========================================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setBackground(NAVY);

        sidebar.setPreferredSize(new Dimension(202, 0));

        // -----------------------------------------------------
        // BRAND
        // -----------------------------------------------------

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

        // -----------------------------------------------------
        // NAVIGATION
        // -----------------------------------------------------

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
                false,
                this::openExamList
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
                true,
                this::refreshResults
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

        // -----------------------------------------------------
        // UNIVERSITY FOOTER
        // -----------------------------------------------------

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

        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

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

        iconLabel.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 19)
        );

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

        JLabel title = new JLabel("MY RESULTS");

        title.setFont(new Font("Segoe UI", Font.BOLD, 12));

        title.setForeground(TEXT);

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

        // PAGE HEADING

        JLabel heading = new JLabel("My Results");

        heading.setFont(new Font("Segoe UI", Font.BOLD, 29));

        heading.setForeground(TEXT);

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "View your examination scores and performance."
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        subtitle.setForeground(MUTED);

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(heading);

        page.add(Box.createVerticalStrut(5));

        page.add(subtitle);

        page.add(Box.createVerticalStrut(22));

        // SUMMARY CARDS

        JPanel summaryCards = createSummaryCards();

        summaryCards.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(summaryCards);

        page.add(Box.createVerticalStrut(27));

        // SEARCH AND FILTER

        JPanel searchHeader = createSearchHeader();

        searchHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(searchHeader);

        page.add(Box.createVerticalStrut(15));

        // TABLE CARD

        JPanel tableCard = createResultsTableCard();

        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(tableCard);

        page.add(Box.createVerticalStrut(10));

        resultCountLabel = new JLabel();

        resultCountLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        resultCountLabel.setForeground(MUTED);

        resultCountLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(resultCountLabel);

        refreshResultsTable();

        return page;
    }

    // =========================================================
    // UNIVERSITY BANNER
    // =========================================================

    private JPanel createUniversityBanner() {

        JPanel bannerWrapper = new JPanel(new BorderLayout());

        bannerWrapper.setOpaque(false);

        bannerWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Same spacing as ExamListFrame

        bannerWrapper.setBorder(
                new EmptyBorder(0, 20, 0, 20)
        );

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

            bannerPanel.addComponentListener(
                    new java.awt.event.ComponentAdapter() {

                        @Override
                        public void componentResized(
                                java.awt.event.ComponentEvent event
                        ) {

                            int width = bannerPanel.getWidth();

                            if (width <= 0) {
                                return;
                            }

                            Insets insets = bannerPanel.getInsets();

                            int imageWidth = Math.max(
                                    1,
                                    width - insets.left - insets.right
                            );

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
                            }
                        }
                    }
            );

        } else {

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

            JLabel motto = new JLabel("Light and Prosperity");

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

        bannerWrapper.add(bannerPanel, BorderLayout.CENTER);

        return bannerWrapper;
    }

    // =========================================================
    // SUMMARY CARDS
    // =========================================================

    private JPanel createSummaryCards() {

        JPanel cards = new JPanel(
                new GridLayout(1, 4, 14, 0)
        );

        cards.setOpaque(false);

        int total = allCourseResults.size();

        int completed = 0;

        int pending = 0;

        double totalPercentage = 0;

        int percentageCount = 0;

        for (CourseResultRow row : allCourseResults) {

            if (row.semesterScore != null
                    && row.midTermScore != null) {

                completed++;

                totalPercentage += row.getFinalScore();

                percentageCount++;

            } else {

                pending++;
            }
        }

        double average = percentageCount == 0
                ? 0
                : totalPercentage / percentageCount;

        totalCountLabel = new JLabel(
                String.format("%02d", total)
        );

        completedCountLabel = new JLabel(
                String.format("%02d", completed)
        );

        pendingCountLabel = new JLabel(
                String.format("%02d", pending)
        );

        percentageLabel = new JLabel(
                percentageCount == 0
                        ? "—"
                        : String.format("%.1f%%", average)
        );

        cards.add(createSummaryCard(
                "▤",
                "Total Courses",
                totalCountLabel,
                BLUE,
                BLUE_LIGHT
        ));

        cards.add(createSummaryCard(
                "✓",
                "Completed Results",
                completedCountLabel,
                GREEN,
                GREEN_LIGHT
        ));

        cards.add(createSummaryCard(
                "◷",
                "Pending Results",
                pendingCountLabel,
                new Color(210, 145, 30),
                new Color(255, 247, 226)
        ));

        cards.add(createSummaryCard(
                "%",
                "Overall Percentage",
                percentageLabel,
                PURPLE,
                PURPLE_LIGHT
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

        JPanel card = new JPanel(new BorderLayout(12, 0));

        card.setBackground(WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(13, 13, 13, 13)
                )
        );

        JPanel iconPanel = new JPanel(new GridBagLayout());

        iconPanel.setBackground(iconBackground);

        iconPanel.setPreferredSize(new Dimension(58, 58));

        iconPanel.setMinimumSize(new Dimension(58, 58));

        JLabel iconLabel = new JLabel(icon);

        iconLabel.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 27)
        );

        iconLabel.setForeground(accent);

        iconPanel.add(iconLabel);

        JPanel details = new JPanel();

        details.setLayout(
                new BoxLayout(details, BoxLayout.Y_AXIS)
        );

        details.setOpaque(false);

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        titleLabel.setForeground(MUTED);

        count.setFont(
                new Font("Segoe UI", Font.BOLD, 26)
        );

        count.setForeground(accent);

        details.add(titleLabel);

        details.add(Box.createVerticalStrut(5));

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

        JLabel sectionTitle = new JLabel("Examination Results");

        sectionTitle.setFont(SECTION_FONT);

        sectionTitle.setForeground(TEXT);

        header.add(sectionTitle, BorderLayout.WEST);

        JPanel controls = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        controls.setOpaque(false);

        // SEARCH FIELD

        JPanel searchContainer = new JPanel(new BorderLayout(8, 0));

        searchContainer.setBackground(WHITE);

        searchContainer.setBorder(
                new LineBorder(new Color(205, 216, 240), 1, true)
        );

        searchContainer.setPreferredSize(new Dimension(300, 42));

        JLabel searchIcon = new JLabel("⌕");

        searchIcon.setFont(
                new Font("Segoe UI Symbol", Font.PLAIN, 26)
        );

        searchIcon.setForeground(TEXT);

        searchIcon.setBorder(
                new EmptyBorder(0, 10, 0, 0)
        );

        searchField = new JTextField();

        searchField.setFont(FONT);

        searchField.setForeground(TEXT);

        searchField.setBackground(WHITE);

        searchField.setBorder(
                new EmptyBorder(5, 2, 5, 8)
        );

        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search courses..."
        );

        searchContainer.add(searchIcon, BorderLayout.WEST);

        searchContainer.add(searchField, BorderLayout.CENTER);

        // EXAM TYPE FILTER

        examTypeFilter = new JComboBox<>();

        examTypeFilter.addItem("All exam types");

        examTypeFilter.addItem("Semester Examination");

        examTypeFilter.addItem("Mid-Term Examination");

        examTypeFilter.setFont(FONT);

        examTypeFilter.setForeground(TEXT);

        examTypeFilter.setBackground(WHITE);

        examTypeFilter.setPreferredSize(
                new Dimension(190, 42)
        );

        controls.add(searchContainer);

        controls.add(examTypeFilter);

        header.add(controls, BorderLayout.EAST);

        // SEARCH LISTENER

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent event
                    ) {
                        refreshResultsTable();
                    }

                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent event
                    ) {
                        refreshResultsTable();
                    }

                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent event
                    ) {
                        refreshResultsTable();
                    }
                }
        );

        examTypeFilter.addActionListener(
                event -> refreshResultsTable()
        );

        return header;
    }

    // =========================================================
    // RESULTS TABLE CARD
    // =========================================================

    private JPanel createResultsTableCard() {

        JPanel tableCard = new JPanel(new BorderLayout());

        tableCard.setBackground(WHITE);

        tableCard.setBorder(
                new LineBorder(BORDER, 1, true)
        );

        String[] columns = {
                "Course",
                "Semester Exam",
                "Mid-Term",
                "Final Result",
                "Percentage"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);

        resultsTable.setRowHeight(58);

        resultsTable.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        resultsTable.setForeground(TEXT);

        resultsTable.setBackground(WHITE);

        resultsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        resultsTable.setShowGrid(true);

        resultsTable.setGridColor(BORDER);

        resultsTable.setIntercellSpacing(
                new Dimension(1, 1)
        );

        resultsTable.setFillsViewportHeight(true);

        resultsTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        resultsTable.getTableHeader().setBackground(
                new Color(247, 249, 255)
        );

        resultsTable.getTableHeader().setForeground(TEXT);

        resultsTable.getTableHeader().setPreferredSize(
                new Dimension(0, 46)
        );

        resultsTable.getTableHeader().setReorderingAllowed(false);

        // COLUMN WIDTHS

        resultsTable.getColumnModel()
                .getColumn(0).setPreferredWidth(280);

        resultsTable.getColumnModel()
                .getColumn(1).setPreferredWidth(180);

        resultsTable.getColumnModel()
                .getColumn(2).setPreferredWidth(180);

        resultsTable.getColumnModel()
                .getColumn(3).setPreferredWidth(180);

        resultsTable.getColumnModel()
                .getColumn(4).setPreferredWidth(140);

        // COURSE RENDERER

        DefaultTableCellRenderer courseRenderer =
                new DefaultTableCellRenderer();

        courseRenderer.setHorizontalAlignment(SwingConstants.LEFT);

        courseRenderer.setVerticalAlignment(SwingConstants.CENTER);

        courseRenderer.setBorder(
                new EmptyBorder(0, 18, 0, 10)
        );

        courseRenderer.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        courseRenderer.setForeground(TEXT);

        resultsTable.getColumnModel()
                .getColumn(0)
                .setCellRenderer(courseRenderer);

        // SCORE RENDERER

        DefaultTableCellRenderer scoreRenderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {

                        JLabel label = (JLabel)
                                super.getTableCellRendererComponent(
                                        table,
                                        value,
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column
                                );

                        label.setHorizontalAlignment(
                                SwingConstants.CENTER
                        );

                        label.setVerticalAlignment(
                                SwingConstants.CENTER
                        );

                        label.setFont(
                                new Font("Segoe UI", Font.BOLD, 13)
                        );

                        label.setForeground(TEXT);

                        if (value != null) {

                            String text = value.toString();

                            if ("Pending".equalsIgnoreCase(text)) {

                                label.setForeground(
                                        new Color(190, 130, 40)
                                );

                            } else if ("—".equals(text)) {

                                label.setForeground(MUTED);
                            }
                        }

                        return label;
                    }
                };

        resultsTable.getColumnModel()
                .getColumn(1)
                .setCellRenderer(scoreRenderer);

        resultsTable.getColumnModel()
                .getColumn(2)
                .setCellRenderer(scoreRenderer);

        resultsTable.getColumnModel()
                .getColumn(3)
                .setCellRenderer(scoreRenderer);

        // PERCENTAGE RENDERER

        DefaultTableCellRenderer percentageRenderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {

                        JLabel label = (JLabel)
                                super.getTableCellRendererComponent(
                                        table,
                                        value,
                                        isSelected,
                                        hasFocus,
                                        row,
                                        column
                                );

                        label.setHorizontalAlignment(
                                SwingConstants.CENTER
                        );

                        label.setFont(
                                new Font("Segoe UI", Font.BOLD, 14)
                        );

                        label.setForeground(PURPLE);

                        if (value != null
                                && "Pending".equalsIgnoreCase(
                                value.toString())) {

                            label.setForeground(
                                    new Color(190, 130, 40)
                            );
                        }

                        if (value != null
                                && "—".equals(value.toString())) {

                            label.setForeground(MUTED);
                        }

                        return label;
                    }
                };

        resultsTable.getColumnModel()
                .getColumn(4)
                .setCellRenderer(percentageRenderer);

        JScrollPane scrollPane = new JScrollPane(resultsTable);

        scrollPane.setBorder(null);

        scrollPane.getViewport().setBackground(WHITE);

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        tableCard.add(scrollPane, BorderLayout.CENTER);

        tableCard.setPreferredSize(
                new Dimension(900, 320)
        );

        tableCard.setMinimumSize(
                new Dimension(500, 200)
        );

        tableCard.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        return tableCard;
    }

    // =========================================================
    // REFRESH RESULTS TABLE
    // =========================================================

    private void refreshResultsTable() {

        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        String query = searchField == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);

        String selectedType = examTypeFilter == null
                ? "All exam types"
                : (String) examTypeFilter.getSelectedItem();

        int visibleCount = 0;

        for (CourseResultRow row : allCourseResults) {

            boolean matchesSearch =
                    query.isEmpty()
                            || row.courseName.toLowerCase(Locale.ROOT)
                            .contains(query);

            boolean matchesType = true;

            if ("Semester Examination".equals(selectedType)) {

                matchesType = row.semesterScore != null
                        || "Pending".equals(row.semesterResult);

            } else if ("Mid-Term Examination".equals(selectedType)) {

                matchesType = row.midTermScore != null
                        || "Pending".equals(row.midTermResult);
            }

            if (!matchesSearch || !matchesType) {
                continue;
            }

            String percentage = row.getPercentage();

            tableModel.addRow(
                    new Object[]{
                            row.courseName,
                            row.semesterResult,
                            row.midTermResult,
                            row.getFinalResult(),
                            percentage
                    }
            );

            visibleCount++;
        }

        if (visibleCount == 0) {

            tableModel.addRow(
                    new Object[]{
                            allCourseResults.isEmpty()
                                    ? "No examination results available."
                                    : "No matching results found.",
                            "—",
                            "—",
                            "—",
                            "—"
                    }
            );
        }

        if (resultCountLabel != null) {

            resultCountLabel.setText(
                    "Showing "
                            + visibleCount
                            + (
                            visibleCount == 1
                                    ? " result"
                                    : " results"
                    )
            );
        }

        tableModel.fireTableDataChanged();
    }

    // =========================================================
    // REFRESH RESULTS
    // =========================================================

    private void refreshResults() {

        loadResultData();

        updateSummaryCards();

        refreshResultsTable();
    }

    private void updateSummaryCards() {

        int total = allCourseResults.size();

        int completed = 0;

        int pending = 0;

        double totalPercentage = 0;

        int percentageCount = 0;

        for (CourseResultRow row : allCourseResults) {

            if (row.semesterScore != null
                    && row.midTermScore != null) {

                completed++;

                totalPercentage += row.getFinalScore();

                percentageCount++;

            } else {

                pending++;
            }
        }

        double average = percentageCount == 0
                ? 0
                : totalPercentage / percentageCount;

        totalCountLabel.setText(
                String.format("%02d", total)
        );

        completedCountLabel.setText(
                String.format("%02d", completed)
        );

        pendingCountLabel.setText(
                String.format("%02d", pending)
        );

        percentageLabel.setText(
                percentageCount == 0
                        ? "—"
                        : String.format("%.1f%%", average)
        );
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
    // COURSE RESULT ROW
    // =========================================================

    private static class CourseResultRow {

        private final String courseName;

        private String semesterResult = "—";

        private String midTermResult = "—";

        private Integer semesterScore = null;

        private Integer midTermScore = null;

        private CourseResultRow(String courseName) {

            this.courseName = courseName == null
                    ? "Unknown Course"
                    : courseName;
        }

        // -----------------------------------------------------
        // FINAL RESULT
        // -----------------------------------------------------

        private String getFinalResult() {

            if (semesterScore != null
                    && midTermScore != null) {

                return getFinalScore() + " / 100";
            }

            if ("Pending".equals(semesterResult)
                    || "Pending".equals(midTermResult)) {

                return "Pending";
            }

            return "—";
        }

        // -----------------------------------------------------
        // FINAL SCORE
        // -----------------------------------------------------

        private int getFinalScore() {

            if (semesterScore == null || midTermScore == null) {
                return 0;
            }

            return semesterScore + midTermScore;
        }

        // -----------------------------------------------------
        // PERCENTAGE
        // -----------------------------------------------------

        private String getPercentage() {

            if (semesterScore != null
                    && midTermScore != null) {

                return getFinalScore() + "%";
            }

            if ("Pending".equals(semesterResult)
                    || "Pending".equals(midTermResult)) {

                return "Pending";
            }

            return "—";
        }
    }

    // =========================================================
    // NAVIGATION
    // =========================================================

    private void openDashboard() {

        new StudentDashboard(username).setVisible(true);

        dispose();
    }

    private void openExamList() {

        new ExamListFrame(username).setVisible(true);

        dispose();
    }

    private void openRegisteredExams() {

        new RegisteredExamsFrame(username).setVisible(true);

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
    // MAIN
    // =========================================================

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            ResultsFrame frame = new ResultsFrame("testuser");

            frame.setVisible(true);
        });
    }
}