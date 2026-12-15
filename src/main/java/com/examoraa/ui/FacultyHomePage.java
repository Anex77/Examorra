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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

public class FacultyHomePage extends JFrame {

    // =========================================================
    // THEME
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
    private JPanel mainContent;

    private JPanel galleryPanel;
    private JPanel bannerPanel;

    private JScrollPane pageScrollPane;

    private JButton homeButton;
    private JButton dashboardButton;
    private JButton assignedExamsButton;
    private JButton attendanceButton;
    private JButton uploadMarksButton;
    private JButton profileButton;

    private JButton pageHomeButton;
    private JButton pageGalleryButton;
    private JButton pageEventsButton;

    private boolean sidebarVisible = true;

    private final List<File> galleryImages = new ArrayList<>();

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public FacultyHomePage(String username) {

        this.username = (username == null || username.isBlank())
                ? "Faculty"
                : username.trim();

        setTitle("Examorra - Faculty Home");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 700));
        setSize(1400, 900);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        loadGalleryImages();
        buildDashboard();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // =========================================================
    // DASHBOARD LAYOUT
    // =========================================================

    private void buildDashboard() {

        sidebarPanel = createSidebar();
        add(sidebarPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(BACKGROUND);

        rightPanel.add(createTopBar(), BorderLayout.NORTH);

        mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(BACKGROUND);

        mainContent.add(createHomePage(), BorderLayout.CENTER);

        pageScrollPane = new JScrollPane(mainContent);
        pageScrollPane.setBorder(null);

        pageScrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        pageScrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        pageScrollPane.getVerticalScrollBar().setUnitIncrement(18);

        rightPanel.add(pageScrollPane, BorderLayout.CENTER);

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

        JLabel brandSubtitle = new JLabel("FACULTY PORTAL");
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
        navigation.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel menuLabel = new JLabel("MAIN MENU");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuLabel.setForeground(new Color(160, 183, 222));
        menuLabel.setBorder(new EmptyBorder(4, 8, 15, 0));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        navigation.add(menuLabel);

        homeButton = createNavigationButton(
                "⌂", "Home", true, this::showHomePage
        );

        dashboardButton = createNavigationButton(
                "⌂", "Dashboard", false, this::openDashboard
        );

        assignedExamsButton = createNavigationButton(
                "▤", "Assigned Exams", false, this::openAssignedExams
        );

        attendanceButton = createNavigationButton(
                "▦", "Manage Attendance", false, this::openAttendance
        );

        uploadMarksButton = createNavigationButton(
                "▥", "Upload Marks", false, this::openUploadMarks
        );

        profileButton = createNavigationButton(
                "♙", "My Profile", false, this::openProfile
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

        JSeparator profileSeparator = createSidebarSeparator();
        profileSeparator.setAlignmentX(Component.CENTER_ALIGNMENT);

        navigation.add(profileSeparator);
        navigation.add(Box.createVerticalStrut(8));

        navigation.add(profileButton);

        sidebar.add(navigation, BorderLayout.CENTER);

        // -----------------------------------------------------
        // FOOTER
        // -----------------------------------------------------

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(NAVY);

        // Reduced bottom padding and top spacing to position
        // the university information slightly higher.
        footer.setBorder(new EmptyBorder(5, 14, 10, 14));

        JPanel universityInfo = new JPanel();
        universityInfo.setLayout(
                new BoxLayout(universityInfo, BoxLayout.Y_AXIS)
        );
        universityInfo.setBackground(NAVY);

        JSeparator separator = createSidebarSeparator();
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

        // Logout button
        JButton logoutButton = createNavigationButton(
                "⇥", "Logout", false, this::logout
        );

        // Keep the button's width consistent with the navigation buttons.
        logoutButton.setPreferredSize(new Dimension(250, 43));
        logoutButton.setMaximumSize(new Dimension(250, 43));
        logoutButton.setMinimumSize(new Dimension(250, 43));

        JPanel logoutPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 0, 0)
        );

        logoutPanel.setBackground(NAVY);

        // The wrapper centers Logout horizontally.
        logoutPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        logoutPanel.add(logoutButton);

        footer.add(universityInfo, BorderLayout.CENTER);
        footer.add(logoutPanel, BorderLayout.SOUTH);

        sidebar.add(footer, BorderLayout.SOUTH);

        return sidebar;
    }

    private JSeparator createSidebarSeparator() {

        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(49, 72, 119));
        separator.setBackground(new Color(49, 72, 119));
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        return separator;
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

        button.setPreferredSize(new Dimension(250, 43));
        button.setMinimumSize(new Dimension(0, 43));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));

        button.setBorder(new EmptyBorder(0, 10, 0, 8));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);

        button.putClientProperty("selected", selected);
        button.setBackground(selected ? NAVY_ACTIVE : NAVY);

        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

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
            button.setBackground(selected ? NAVY_ACTIVE : NAVY);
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

        JPanel leftPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 0)
        );
        leftPanel.setOpaque(false);

        JButton menuButton = new JButton("☰");
        menuButton.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 22));
        menuButton.setForeground(TEXT);
        menuButton.setBackground(WHITE);
        menuButton.setBorder(new EmptyBorder(3, 5, 3, 5));
        menuButton.setFocusPainted(false);
        menuButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        menuButton.setToolTipText("Show or hide navigation");
        menuButton.addActionListener(event -> toggleSidebar());

        JLabel dashboardTitle = new JLabel("FACULTY DASHBOARD");
        dashboardTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        dashboardTitle.setForeground(TEXT);

        leftPanel.add(menuButton);
        leftPanel.add(dashboardTitle);

        JPanel userPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        userPanel.setOpaque(false);

        JPanel userDetails = new JPanel();
        userDetails.setLayout(new BoxLayout(userDetails, BoxLayout.Y_AXIS));
        userDetails.setOpaque(false);

        JLabel name = new JLabel(username);
        name.setFont(FONT_BOLD);
        name.setForeground(TEXT);
        name.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel role = new JLabel("Faculty Account");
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

        container.add(topBar, BorderLayout.NORTH);
        container.add(createPageNavigation(), BorderLayout.CENTER);

        return container;
    }

    // =========================================================
    // IN-PAGE NAVIGATION
    // =========================================================

    private JPanel createPageNavigation() {

        JPanel navigation = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 5)
        );

        navigation.setBackground(WHITE);
        navigation.setBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER)
        );

        pageHomeButton = createPageNavButton(
                "Home", this::scrollToTop
        );

        pageGalleryButton = createPageNavButton(
                "Campus Gallery", this::scrollToGallery
        );

        pageEventsButton = createPageNavButton(
                "University Events", this::scrollToEvents
        );

        navigation.add(pageHomeButton);
        navigation.add(pageGalleryButton);
        navigation.add(pageEventsButton);

        return navigation;
    }

    private JButton createPageNavButton(String title, Runnable action) {

        JButton button = new JButton(title);

        button.setFont(FONT_BOLD);
        button.setForeground(NAVY_ACTIVE);
        button.setBackground(WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 12, 8, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent event) {
                button.setBackground(BLUE_LIGHT);
            }

            @Override
            public void mouseExited(MouseEvent event) {
                button.setBackground(WHITE);
            }
        });

        button.addActionListener(event -> action.run());

        return button;
    }

    private void toggleSidebar() {

        sidebarVisible = !sidebarVisible;

        sidebarPanel.setVisible(sidebarVisible);

        revalidate();
        repaint();
    }

    private JLabel createAvatar(String name, int size) {

        String initial = (name == null || name.isBlank())
                ? "F"
                : name.substring(0, 1).toUpperCase(Locale.ROOT);

        JLabel avatar = new JLabel(initial, SwingConstants.CENTER);

        avatar.setFont(new Font("Segoe UI", Font.BOLD, size / 2));
        avatar.setForeground(WHITE);
        avatar.setBackground(BLUE);
        avatar.setOpaque(true);
        avatar.setPreferredSize(new Dimension(size, size));

        return avatar;
    }

    // =========================================================
    // HOME PAGE
    // =========================================================

    private JPanel createHomePage() {

        JPanel page = new JPanel();
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBackground(BACKGROUND);
        page.setBorder(new EmptyBorder(13, 13, 20, 13));

        JPanel welcome = createWelcomePanel();
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel banner = createUniversityBanner();
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel gallery = createGallerySection();
        gallery.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel events = createEventsSection();
        events.setAlignmentX(Component.LEFT_ALIGNMENT);

        page.add(welcome);
        page.add(Box.createVerticalStrut(12));

        page.add(banner);
        page.add(Box.createVerticalStrut(12));

        page.add(gallery);
        page.add(Box.createVerticalStrut(14));

        page.add(events);

        return page;
    }

    // =========================================================
    // WELCOME PANEL
    // =========================================================

    private JPanel createWelcomePanel() {

        JPanel panel = new JPanel(new BorderLayout(18, 0));

        panel.setBackground(new Color(237, 243, 255));

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(225, 234, 251), 1, true
                        ),
                        new EmptyBorder(13, 18, 13, 18)
                )
        );

        JPanel identity = new JPanel(new BorderLayout(14, 0));
        identity.setOpaque(false);

        identity.add(createAvatar(username, 54), BorderLayout.WEST);

        JPanel greeting = new JPanel();
        greeting.setLayout(new BoxLayout(greeting, BoxLayout.Y_AXIS));
        greeting.setOpaque(false);

        JLabel name = new JLabel(username);
        name.setFont(new Font("Segoe UI", Font.BOLD, 22));
        name.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Welcome to your faculty dashboard at Kristu Jayanti University."
        );
        subtitle.setFont(FONT);
        subtitle.setForeground(TEXT);

        greeting.add(name);
        greeting.add(Box.createVerticalStrut(5));
        greeting.add(subtitle);

        identity.add(greeting, BorderLayout.CENTER);

        JPanel quotePanel = new JPanel(new BorderLayout());
        quotePanel.setOpaque(false);

        quotePanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 4, 0, 0, GOLD
                        ),
                        new EmptyBorder(5, 13, 5, 0)
                )
        );

        JLabel quote = new JLabel(
                "<html><div style='width:260px;'>"
                        + "<i>“Education is the most powerful weapon "
                        + "you can use to change the world.”</i>"
                        + "<br><b>— Nelson Mandela</b>"
                        + "</div></html>"
        );

        quote.setFont(new Font("Georgia", Font.PLAIN, 14));
        quote.setForeground(NAVY);

        quotePanel.add(quote, BorderLayout.CENTER);

        panel.add(identity, BorderLayout.CENTER);
        panel.add(quotePanel, BorderLayout.EAST);

        panel.setPreferredSize(new Dimension(900, 86));
        panel.setMinimumSize(new Dimension(500, 82));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        return panel;
    }

    // =========================================================
    // UNIVERSITY BANNER
    // =========================================================

    private JPanel createUniversityBanner() {

        bannerPanel = new JPanel(new BorderLayout());

        bannerPanel.setBackground(NAVY);
        bannerPanel.setBorder(new LineBorder(BORDER, 1, true));

        BufferedImage bannerImage = getResourceImage("Dsbanner.png");

        if (bannerImage != null) {

            /*
             * CONTAIN preserves the entire image.
             * The banner's preferred height is updated based on its
             * available width and the image's original aspect ratio.
             */

            ImagePanel imagePanel = new ImagePanel(
                    bannerImage,
                    ImagePanel.CONTAIN
            );

            imagePanel.setBackground(NAVY);
            imagePanel.setOpaque(true);

            bannerPanel.add(imagePanel, BorderLayout.CENTER);

            Runnable updateBannerHeight = () -> {

                int availableWidth = bannerPanel.getWidth();

                if (availableWidth <= 0) {
                    return;
                }

                Insets insets = bannerPanel.getInsets();

                int imageAreaWidth = Math.max(
                        1,
                        availableWidth - insets.left - insets.right
                );

                double imageRatio =
                        bannerImage.getHeight()
                                / (double) bannerImage.getWidth();

                int requiredImageHeight = (int) Math.ceil(
                        imageAreaWidth * imageRatio
                );

                int requiredHeight =
                        requiredImageHeight + insets.top + insets.bottom;

                Dimension preferred = new Dimension(
                        availableWidth,
                        requiredHeight
                );

                if (!preferred.equals(bannerPanel.getPreferredSize())) {
                    bannerPanel.setPreferredSize(preferred);

                    /*
                     * Do not set a large minimum height here.
                     * The main scroll pane can then adapt the page
                     * to different window sizes.
                     */

                    bannerPanel.setMinimumSize(
                            new Dimension(1, requiredHeight)
                    );

                    bannerPanel.revalidate();

                    if (mainContent != null) {
                        mainContent.revalidate();
                    }
                }
            };

            bannerPanel.addComponentListener(new ComponentAdapter() {

                @Override
                public void componentResized(ComponentEvent event) {
                    updateBannerHeight.run();
                }
            });

            // Establish an initial size before the first resize.
            int initialWidth = 1100;

            double imageRatio =
                    bannerImage.getHeight()
                            / (double) bannerImage.getWidth();

            int initialHeight = (int) Math.ceil(
                    initialWidth * imageRatio
            );

            bannerPanel.setPreferredSize(
                    new Dimension(initialWidth, initialHeight)
            );

            bannerPanel.setMinimumSize(
                    new Dimension(1, initialHeight)
            );

        } else {

            JPanel text = new JPanel();
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            text.setOpaque(false);
            text.setBorder(new EmptyBorder(25, 35, 25, 20));

            JLabel universityName = new JLabel(
                    "KRISTU JAYANTI UNIVERSITY"
            );
            universityName.setFont(
                    new Font("Segoe UI", Font.BOLD, 13)
            );
            universityName.setForeground(GOLD);

            JLabel deemed = new JLabel("DEEMED TO BE UNIVERSITY");
            deemed.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            deemed.setForeground(WHITE);

            JLabel motto = new JLabel("Light and Prosperity");
            motto.setFont(new Font("Georgia", Font.BOLD, 35));
            motto.setForeground(WHITE);

            JLabel slogan = new JLabel("Learn. Grow. Make an impact.");
            slogan.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            slogan.setForeground(WHITE);

            text.add(universityName);
            text.add(Box.createVerticalStrut(5));
            text.add(deemed);
            text.add(Box.createVerticalStrut(12));
            text.add(motto);
            text.add(Box.createVerticalStrut(8));
            text.add(slogan);

            bannerPanel.add(text, BorderLayout.CENTER);

            bannerPanel.setPreferredSize(new Dimension(1100, 190));
            bannerPanel.setMinimumSize(new Dimension(1, 160));
        }

        bannerPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        bannerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return bannerPanel;
    }

    // =========================================================
    // CAMPUS GALLERY SECTION
    // =========================================================

    private JPanel createGallerySection() {

        JPanel section = new JPanel(new BorderLayout(0, 12));

        section.setBackground(WHITE);

        section.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(15, 17, 15, 17)
                )
        );

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JPanel headingText = new JPanel();
        headingText.setLayout(new BoxLayout(headingText, BoxLayout.Y_AXIS));
        headingText.setOpaque(false);

        JLabel title = new JLabel("University Campus Gallery");
        title.setFont(SECTION_FONT);
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Explore campus facilities, academics, and student life."
        );
        subtitle.setFont(FONT);
        subtitle.setForeground(MUTED);

        headingText.add(title);
        headingText.add(Box.createVerticalStrut(4));
        headingText.add(subtitle);

        JLabel count = new JLabel(galleryImages.size() + " photos");
        count.setFont(FONT_BOLD);
        count.setForeground(MUTED);

        heading.add(headingText, BorderLayout.WEST);
        heading.add(count, BorderLayout.EAST);

        // No inner JScrollPane: the main dashboard handles scrolling.
        galleryPanel = createCollagePanel();

        section.add(heading, BorderLayout.NORTH);
        section.add(galleryPanel, BorderLayout.CENTER);

        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setMinimumSize(new Dimension(400, 360));
        section.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE)
        );

        return section;
    }

    // =========================================================
    // MASONRY-STYLE COLLAGE
    // =========================================================

    private JPanel createCollagePanel() {

        JPanel collage = new JPanel(new GridBagLayout());
        collage.setBackground(WHITE);
        collage.setBorder(new EmptyBorder(2, 2, 2, 2));

        int columns = 5;
        int rows = 5;

        double[] columnWeights = new double[columns];
        double[] rowWeights = new double[rows];

        for (int i = 0; i < columns; i++) {
            columnWeights[i] = 1.0;
        }

        for (int i = 0; i < rows; i++) {
            rowWeights[i] = 1.0;
        }

        GridBagLayout layout = new GridBagLayout();
        layout.columnWeights = columnWeights;
        layout.rowWeights = rowWeights;

        collage.setLayout(layout);

        int[][] positions = {
                {0, 0, 1, 1},
                {1, 0, 1, 1},
                {2, 0, 1, 1},
                {3, 0, 1, 1},
                {4, 0, 1, 1},

                {0, 1, 1, 1},
                {1, 1, 1, 1},
                {2, 1, 1, 1},
                {3, 1, 1, 1},
                {4, 1, 1, 1},

                {0, 2, 1, 1},
                {1, 2, 1, 1},
                {2, 2, 1, 1},
                {3, 2, 1, 1},
                {4, 2, 1, 1},

                {0, 3, 2, 1},
                {2, 3, 2, 1},
                {4, 3, 1, 1},

                {0, 4, 2, 1},
                {2, 4, 3, 1}
        };

        int count = Math.min(galleryImages.size(), positions.length);

        int requiredRows = 0;

        for (int i = 0; i < count; i++) {

            File imageFile = galleryImages.get(i);
            int[] position = positions[i];

            JPanel tile = createGalleryTile(imageFile);

            GridBagConstraints constraints = new GridBagConstraints();

            constraints.gridx = position[0];
            constraints.gridy = position[1];
            constraints.gridwidth = position[2];
            constraints.gridheight = position[3];

            constraints.weightx = position[2];
            constraints.weighty = position[3];

            constraints.fill = GridBagConstraints.BOTH;
            constraints.insets = new Insets(4, 4, 4, 4);

            tile.setMinimumSize(new Dimension(100, 115));

            tile.setPreferredSize(
                    new Dimension(
                            170 * position[2],
                            145 * position[3]
                    )
            );

            collage.add(tile, constraints);

            requiredRows = Math.max(
                    requiredRows,
                    position[1] + position[3]
            );
        }

        if (count == 0) {

            JLabel emptyMessage = new JLabel(
                    "<html><div style='text-align:center;'>"
                            + "No campus images found.<br><br>"
                            + "Add images to:<br>"
                            + IMAGE_DIRECTORY
                            + "</div></html>",
                    SwingConstants.CENTER
            );

            emptyMessage.setFont(FONT);
            emptyMessage.setForeground(MUTED);

            GridBagConstraints constraints = new GridBagConstraints();

            constraints.gridx = 0;
            constraints.gridy = 0;
            constraints.gridwidth = columns;
            constraints.gridheight = rows;
            constraints.fill = GridBagConstraints.BOTH;
            constraints.weightx = 1;
            constraints.weighty = 1;

            collage.add(emptyMessage, constraints);

            requiredRows = rows;
        }

        /*
         * Give each row enough height for its image tiles.
         * The gallery therefore expands naturally with the page.
         */

        int rowHeight = 145;
        int verticalGaps = requiredRows * 8;
        int panelHeight = (requiredRows * rowHeight) + verticalGaps + 4;

        collage.setPreferredSize(
                new Dimension(950, panelHeight)
        );

        collage.setMinimumSize(
                new Dimension(350, panelHeight)
        );

        collage.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, panelHeight)
        );

        collage.setAlignmentX(Component.LEFT_ALIGNMENT);

        return collage;
    }

    // =========================================================
    // IMAGE TILE
    // =========================================================

    private JPanel createGalleryTile(File imageFile) {

        BufferedImage image = readImageFile(imageFile);

        ImagePanel photo = new ImagePanel(
                image,
                ImagePanel.COVER
        );

        photo.setBackground(new Color(232, 238, 249));
        photo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel tile = new JPanel(new BorderLayout());
        tile.setBackground(WHITE);
        tile.setBorder(new LineBorder(WHITE, 2));
        tile.setOpaque(true);

        tile.add(photo, BorderLayout.CENTER);

        MouseAdapter interaction = new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent event) {

                photo.setHovered(true);
                tile.setBorder(new LineBorder(BLUE, 2));
                tile.repaint();
            }

            @Override
            public void mouseExited(MouseEvent event) {

                Component source = event.getComponent();

                Point point = SwingUtilities.convertPoint(
                        source,
                        event.getPoint(),
                        tile
                );

                if (!tile.contains(point)) {
                    photo.setHovered(false);
                    tile.setBorder(new LineBorder(WHITE, 2));
                    tile.repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent event) {

                if (SwingUtilities.isLeftMouseButton(event)) {
                    showImagePreview(imageFile);
                }
            }
        };

        tile.addMouseListener(interaction);
        photo.addMouseListener(interaction);

        return tile;
    }

    // =========================================================
    // IMAGE PREVIEW DIALOG
    // =========================================================

    private void showImagePreview(File imageFile) {

        BufferedImage image = readImageFile(imageFile);

        if (image == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to display this image.",
                    "Image Preview",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JDialog dialog = new JDialog(
                this,
                "Campus Photo",
                true
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.getContentPane().setBackground(NAVY);
        dialog.setLayout(new BorderLayout(0, 10));

        ImagePanel preview = new ImagePanel(
                image,
                ImagePanel.CONTAIN
        );

        preview.setBackground(NAVY);
        preview.setBorder(new EmptyBorder(10, 10, 0, 10));

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 8)
        );

        bottom.setBackground(NAVY);

        JButton closeButton = new JButton("Close");
        closeButton.setFont(FONT_BOLD);
        closeButton.setForeground(WHITE);
        closeButton.setBackground(NAVY_ACTIVE);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        closeButton.addActionListener(event -> dialog.dispose());

        bottom.add(closeButton);

        dialog.add(preview, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);

        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();

        int width = Math.min(1100, screen.width - 100);
        int height = Math.min(760, screen.height - 120);

        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // =========================================================
    // UNIVERSITY EVENTS
    // =========================================================

    private JPanel createEventsSection() {

        JPanel section = new JPanel(new BorderLayout(0, 12));

        section.setBackground(WHITE);

        section.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(16, 19, 18, 19)
                )
        );

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);

        JLabel title = new JLabel("University Events");
        title.setFont(SECTION_FONT);
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Discover university activities, academic events, and student life."
        );
        subtitle.setFont(FONT);
        subtitle.setForeground(MUTED);

        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);

        JPanel eventList = new JPanel();
        eventList.setLayout(new BoxLayout(eventList, BoxLayout.Y_AXIS));
        eventList.setBackground(WHITE);

        eventList.add(createEventRow(
                "OCT",
                "29–30",
                "Two-Day International Conference on Smart Technology and Digital Business Ecosystems",
                "Kristu Jayanti (Deemed to be University)",
                "2026"
        ));

        eventList.add(Box.createVerticalStrut(9));

        eventList.add(createEventRow(
                "OCT",
                "30",
                "Antar-Mann – Intercollegiate Fest",
                "School of Humanities and Social Sciences, Department of Psychology (PG)",
                "2026"
        ));

        eventList.add(Box.createVerticalStrut(9));

        eventList.add(createEventRow(
                "JAN",
                "28–29",
                "International Conference on Computational Intelligence for Sustainable and Collaborative Real-World Impact",
                "School of Computational and Physical Sciences",
                "2027"
        ));

        eventList.add(Box.createVerticalStrut(9));

        eventList.add(createEventRow(
                "FEB",
                "8–9",
                "4th International Conference on Frontiers of Translational Research in Life Sciences",
                "School of Biological and Forensic Sciences",
                "2027"
        ));

        section.add(heading, BorderLayout.NORTH);
        section.add(eventList, BorderLayout.CENTER);

        section.setPreferredSize(new Dimension(1100, 420));
        section.setMinimumSize(new Dimension(400, 320));
        section.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 520)
        );

        return section;
    }

    private JPanel createEventRow(
            String month,
            String days,
            String eventTitle,
            String department,
            String year
    ) {

        JPanel row = new JPanel(new BorderLayout(16, 0));

        row.setBackground(WHITE);
        row.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(BORDER, 1, true),
                        new EmptyBorder(10, 12, 10, 12)
                )
        );

        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
        row.setMinimumSize(new Dimension(300, 85));
        row.setPreferredSize(new Dimension(1000, 92));

        // Date block
        JPanel datePanel = new JPanel();
        datePanel.setLayout(new BoxLayout(datePanel, BoxLayout.Y_AXIS));
        datePanel.setBackground(BLUE_LIGHT);
        datePanel.setBorder(new EmptyBorder(7, 13, 7, 13));
        datePanel.setPreferredSize(new Dimension(83, 68));
        datePanel.setMinimumSize(new Dimension(83, 68));
        datePanel.setMaximumSize(new Dimension(83, 68));

        JLabel monthLabel = new JLabel(month);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        monthLabel.setForeground(BLUE);
        monthLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel dayLabel = new JLabel(days);
        dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dayLabel.setForeground(TEXT);
        dayLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel yearLabel = new JLabel(year);
        yearLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        yearLabel.setForeground(MUTED);
        yearLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        datePanel.add(Box.createVerticalGlue());
        datePanel.add(monthLabel);
        datePanel.add(Box.createVerticalStrut(2));
        datePanel.add(dayLabel);
        datePanel.add(yearLabel);
        datePanel.add(Box.createVerticalGlue());

        // Event information
        JPanel details = new JPanel();
        details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.setBackground(WHITE);

        JLabel eventName = new JLabel(
                "<html><div style='width:850px;'><b>"
                        + escapeHtml(eventTitle)
                        + "</b></div></html>"
        );

        eventName.setFont(FONT_BOLD);
        eventName.setForeground(TEXT);
        eventName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel departmentLabel = new JLabel(
                "<html><div style='width:850px;'>"
                        + escapeHtml(department)
                        + "</div></html>"
        );

        departmentLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        departmentLabel.setForeground(MUTED);
        departmentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        details.add(Box.createVerticalGlue());
        details.add(eventName);
        details.add(Box.createVerticalStrut(6));
        details.add(departmentLabel);
        details.add(Box.createVerticalGlue());

        row.add(datePanel, BorderLayout.WEST);
        row.add(details, BorderLayout.CENTER);

        return row;
    }

    private String escapeHtml(String text) {

        if (text == null) {
            return "";
        }

        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    // =========================================================
    // SCROLL TO PAGE SECTIONS
    // =========================================================

    private void scrollToTop() {

        pageScrollPane.getVerticalScrollBar().setValue(0);
    }

    private void scrollToGallery() {

        if (galleryPanel == null || pageScrollPane == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {

            Point point = SwingUtilities.convertPoint(
                    galleryPanel,
                    0,
                    0,
                    mainContent
            );

            pageScrollPane.getVerticalScrollBar().setValue(
                    Math.max(0, point.y - 10)
            );
        });
    }

    private void scrollToEvents() {

        Component events = findEventsSection(mainContent);

        if (events == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {

            Point point = SwingUtilities.convertPoint(
                    events,
                    0,
                    0,
                    mainContent
            );

            pageScrollPane.getVerticalScrollBar().setValue(
                    Math.max(0, point.y - 10)
            );
        });
    }

    private Component findEventsSection(Container parent) {

        for (Component component : parent.getComponents()) {

            if (component instanceof JPanel panel) {

                for (Component child : panel.getComponents()) {

                    if (child instanceof JLabel label
                            && "University Events".equals(label.getText())) {
                        return panel;
                    }
                }

                Component nested = findEventsSection(panel);

                if (nested != null) {
                    return nested;
                }
            }
        }

        return null;
    }

    // =========================================================
    // LOAD GALLERY IMAGES
    // =========================================================

    private void loadGalleryImages() {

        galleryImages.clear();

        Path directory = Path.of(
                "src",
                "main",
                "resources",
                "images"
        );

        if (!Files.isDirectory(directory)) {
            System.err.println(
                    "Image directory not found: " + directory
            );
            return;
        }

        try (Stream<Path> paths = Files.list(directory)) {

            paths.filter(Files::isRegularFile)
                    .map(Path::toFile)
                    .filter(this::isImageFile)
                    .filter(file -> !file.getName().equalsIgnoreCase(
                            "Dsbanner.png"
                    ))
                    .filter(file -> !file.getName().equalsIgnoreCase(
                            "Loginframe-bg.png"
                    ))
                    .sorted(
                            Comparator.comparingInt(
                                    (File file) -> imageNumber(file.getName())
                            ).thenComparing(
                                    file -> file.getName().toLowerCase(
                                            Locale.ROOT
                                    )
                            )
                    )
                    .forEach(galleryImages::add);

        } catch (IOException exception) {

            System.err.println(
                    "Unable to load gallery images: "
                            + exception.getMessage()
            );
        }

        System.out.println(
                "Campus gallery images loaded: "
                        + galleryImages.size()
        );
    }

    private boolean isImageFile(File file) {

        String name = file.getName().toLowerCase(Locale.ROOT);

        return name.endsWith(".jpg")
                || name.endsWith(".jpeg")
                || name.endsWith(".png")
                || name.endsWith(".webp");
    }

    private int imageNumber(String filename) {

        String name = filename.toLowerCase(Locale.ROOT);

        if (name.startsWith("ds")) {

            int index = 2;
            StringBuilder number = new StringBuilder();

            while (index < name.length()
                    && Character.isDigit(name.charAt(index))) {

                number.append(name.charAt(index));
                index++;
            }

            if (!number.isEmpty()) {

                try {
                    return Integer.parseInt(number.toString());
                } catch (NumberFormatException ignored) {
                    return Integer.MAX_VALUE;
                }
            }
        }

        return Integer.MAX_VALUE;
    }

    private File findImage(String baseName) {

        for (File file : galleryImages) {

            String filename = file.getName();

            int dot = filename.lastIndexOf('.');

            String nameWithoutExtension = dot >= 0
                    ? filename.substring(0, dot)
                    : filename;

            if (nameWithoutExtension.equalsIgnoreCase(baseName)) {
                return file;
            }
        }

        return galleryImages.isEmpty()
                ? null
                : galleryImages.get(0);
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
                        "Could not read resource image: " + filename
                );
            }
        }

        File file = Path.of(
                IMAGE_DIRECTORY,
                filename
        ).toFile();

        return readImageFile(file);
    }

    private BufferedImage readImageFile(File file) {

        if (file == null || !file.isFile()) {
            return null;
        }

        try {
            return ImageIO.read(file);
        } catch (IOException exception) {

            System.err.println(
                    "Could not read image: " + file.getName()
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

        private boolean hovered;

        private ImagePanel(BufferedImage image, int mode) {

            this.image = image;
            this.mode = mode;

            setBackground(new Color(232, 238, 249));
            setOpaque(true);
        }

        private void setHovered(boolean hovered) {

            this.hovered = hovered;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY
            );

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            if (image == null || width <= 0 || height <= 0) {
                g2.dispose();
                return;
            }

            double scaleX = width / (double) image.getWidth();
            double scaleY = height / (double) image.getHeight();

            /*
             * CONTAIN:
             * Displays the entire image without cropping.
             *
             * COVER:
             * Fills the component and can crop image edges.
             */

            double scale = mode == CONTAIN
                    ? Math.min(scaleX, scaleY)
                    : Math.max(scaleX, scaleY);

            if (hovered && mode == COVER) {
                scale *= 1.08;
            }

            int scaledWidth = (int) Math.round(
                    image.getWidth() * scale
            );

            int scaledHeight = (int) Math.round(
                    image.getHeight() * scale
            );

            int x = (width - scaledWidth) / 2;
            int y = (height - scaledHeight) / 2;

            Shape oldClip = g2.getClip();

            g2.clipRect(0, 0, width, height);

            g2.drawImage(
                    image,
                    x,
                    y,
                    scaledWidth,
                    scaledHeight,
                    this
            );

            g2.setClip(oldClip);
            g2.dispose();
        }
    }

    // =========================================================
    // PAGE NAVIGATION / EXISTING FUNCTIONALITY
    // =========================================================

    private void showHomePage() {

        selectNavigationButton(homeButton);
        scrollToTop();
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

            FacultyHomePage dashboard =
                    new FacultyHomePage("faculty1");

            dashboard.setExtendedState(JFrame.MAXIMIZED_BOTH);
            dashboard.setVisible(true);
        });
    }
}