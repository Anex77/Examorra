package com.examoraa.ui;

import com.examoraa.dao.UserDAO;
import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class LoginFrame extends JFrame {

    // =========================================================
    // COLOURS
    // =========================================================

    private static final Color NAVY = new Color(8, 48, 77);
    private static final Color TEXT = new Color(12, 47, 72);
    private static final Color MUTED_TEXT = new Color(73, 99, 119);
    private static final Color GOLD = new Color(239, 181, 48);
    private static final Color FIELD_BORDER = new Color(185, 207, 220);
    private static final Color WHITE = Color.WHITE;

    // =========================================================
    // BACKGROUND IMAGE
    // =========================================================

    private BufferedImage campusImage;

    // =========================================================
    // CONSTRUCTORS
    // =========================================================

    public LoginFrame() {
        this(null);
    }

    public LoginFrame(String studentId) {
        setTitle("Examorra - Exam Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setResizable(true);

        loadCampusImage();

        CampusBackground background = new CampusBackground();
        background.setLayout(new BorderLayout());

        LoginOverlay overlay = new LoginOverlay();
        overlay.setOpaque(false);

        JPanel loginCard = createLoginCard(studentId);
        overlay.setLoginCard(loginCard);

        background.add(overlay, BorderLayout.CENTER);
        setContentPane(background);

        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // =========================================================
    // LOAD BACKGROUND IMAGE
    // =========================================================

    private void loadCampusImage() {
        String imagePath = "/images/Loginframe-bg.png";
        URL imageURL = getClass().getResource(imagePath);

        if (imageURL == null) {
            throw new IllegalStateException(
                    "Background image not found: " + imagePath
                            + "\nExpected location: "
                            + "src/main/resources/images/Loginframe-bg.png"
            );
        }

        try {
            campusImage = ImageIO.read(imageURL);

            if (campusImage == null) {
                throw new IOException("Unsupported image format.");
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to load the Examorra background image.",
                    exception
            );
        }
    }

    // =========================================================
    // LOGIN CARD
    // =========================================================

    private JPanel createLoginCard(String studentId) {

        GlassPanel card = new GlassPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        // Compact panel padding.
        card.setBorder(new EmptyBorder(20, 24, 20, 24));

        // =====================================================
        // BRANDING
        // =====================================================

        JPanel logoPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 8, 0)
        );
        logoPanel.setOpaque(false);
        logoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel graduationIcon = new JLabel("\u25C6");
        graduationIcon.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );
        graduationIcon.setForeground(NAVY);

        JLabel logo = new JLabel("Examorra");
        logo.setFont(new Font("Serif", Font.BOLD, 24));
        logo.setForeground(NAVY);

        logoPanel.add(graduationIcon);
        logoPanel.add(logo);

        card.add(logoPanel);
        card.add(Box.createVerticalStrut(5));

        JLabel portalLabel = new JLabel("Exam Management System");
        portalLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );
        portalLabel.setForeground(NAVY);
        portalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(portalLabel);
        card.add(Box.createVerticalStrut(10));

        JPanel goldDivider = new JPanel();
        goldDivider.setBackground(GOLD);
        goldDivider.setPreferredSize(new Dimension(52, 3));
        goldDivider.setMinimumSize(new Dimension(52, 3));
        goldDivider.setMaximumSize(new Dimension(52, 3));
        goldDivider.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(goldDivider);

        // =====================================================
        // WELCOME TEXT
        // =====================================================

        card.add(Box.createVerticalStrut(12));

        JLabel welcome = new JLabel("Welcome Back");
        welcome.setFont(new Font("Serif", Font.BOLD, 27));
        welcome.setForeground(NAVY);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(welcome);
        card.add(Box.createVerticalStrut(3));

        JLabel subtitle = new JLabel(
                "Sign in to continue to Examorra"
        );
        subtitle.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );
        subtitle.setForeground(NAVY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(subtitle);

        // =====================================================
        // CENTRED LOGIN FORM
        // =====================================================

        card.add(Box.createVerticalStrut(17));

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        Dimension formSize = new Dimension(300, 0);
        formPanel.setMaximumSize(
                new Dimension(300, Integer.MAX_VALUE)
        );
        formPanel.setPreferredSize(formSize);

        // -----------------------------------------------------
        // USERNAME
        // -----------------------------------------------------

        JLabel usernameLabel = createFieldLabel("ID / Username");
        usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(usernameLabel);
        formPanel.add(Box.createVerticalStrut(5));

        JTextField usernameField = new JTextField();

        usernameField.putClientProperty(
                "JTextField.placeholderText",
                "Enter Student ID or username"
        );

        styleTextField(usernameField);
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (studentId != null && !studentId.isBlank()) {
            usernameField.setText(studentId);
        }

        formPanel.add(usernameField);

        // -----------------------------------------------------
        // PASSWORD
        // -----------------------------------------------------

        formPanel.add(Box.createVerticalStrut(11));

        JLabel passwordLabel = createFieldLabel("Password");
        passwordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(passwordLabel);
        formPanel.add(Box.createVerticalStrut(5));

        JPasswordField passwordField = new JPasswordField();

        passwordField.putClientProperty(
                "JTextField.placeholderText",
                "Enter your password"
        );

        styleTextField(passwordField);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        char defaultEchoChar = passwordField.getEchoChar();

        formPanel.add(passwordField);

        // -----------------------------------------------------
        // SHOW PASSWORD
        // -----------------------------------------------------

        formPanel.add(Box.createVerticalStrut(3));

        JCheckBox showPassword = new JCheckBox("Show password");
        styleCheckBox(showPassword);
        showPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        showPassword.addActionListener(event -> {
            if (showPassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(defaultEchoChar);
            }
        });

        formPanel.add(showPassword);

        // -----------------------------------------------------
        // REMEMBER ME
        // -----------------------------------------------------

        JCheckBox rememberMe = new JCheckBox("Remember me");
        styleCheckBox(rememberMe);
        rememberMe.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(Box.createVerticalStrut(1));
        formPanel.add(rememberMe);

        // -----------------------------------------------------
        // LOGIN BUTTON
        // -----------------------------------------------------

        formPanel.add(Box.createVerticalStrut(10));

        JButton loginButton = new JButton("LOGIN   \u2192");

        loginButton.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );
        loginButton.setForeground(WHITE);
        loginButton.setBackground(NAVY);
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
        loginButton.setBorder(
                new EmptyBorder(11, 12, 11, 12)
        );

        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setPreferredSize(new Dimension(300, 42));
        loginButton.setMinimumSize(new Dimension(300, 42));
        loginButton.setMaximumSize(new Dimension(300, 42));

        formPanel.add(loginButton);

        // =====================================================
        // EXISTING LOGIN FUNCTIONALITY
        // =====================================================

        loginButton.addActionListener(event -> {

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter your ID/username and password.",
                        "Login",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            UserDAO userDAO = new UserDAO();
            String role = userDAO.getUserRole(username, password);

            if (role == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid ID/username or password.",
                        "Login Failed",
                        JOptionPane.ERROR_MESSAGE
                );

            } else if (role.equalsIgnoreCase("STUDENT")) {

                new StudentDashboard(username).setVisible(true);
                dispose();

            } else if (role.equalsIgnoreCase("ADMIN")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Admin login is not available yet.",
                        "Admin Access",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else if (role.equalsIgnoreCase("FACULTY")) {

                new FacultyHomePage(username).setVisible(true);
                dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Login successful, but this account type is not supported here.",
                        "Login",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

        // =====================================================
        // ENTER-KEY NAVIGATION
        // =====================================================

        // Pressing Enter in the ID / Username field moves focus
        // to the Password field instead of submitting the form.
        usernameField.addActionListener(event -> passwordField.requestFocusInWindow());

        // Pressing Enter in the Password field submits the login form.
        passwordField.addActionListener(event -> loginButton.doClick());

        // =====================================================
        // REGISTRATION SEPARATOR
        // =====================================================

        formPanel.add(Box.createVerticalStrut(9));

        JPanel separator = new JPanel(new BorderLayout(8, 0));
        separator.setOpaque(false);
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);

        separator.setPreferredSize(new Dimension(300, 17));
        separator.setMinimumSize(new Dimension(300, 17));
        separator.setMaximumSize(new Dimension(300, 17));

        separator.add(
                new JSeparator(),
                BorderLayout.CENTER
        );

        JLabel orLabel = new JLabel("OR");
        orLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 10)
        );
        orLabel.setForeground(MUTED_TEXT);
        orLabel.setHorizontalAlignment(SwingConstants.CENTER);

        separator.add(orLabel, BorderLayout.EAST);

        formPanel.add(separator);

        // =====================================================
        // REGISTRATION BUTTON
        // =====================================================

        formPanel.add(Box.createVerticalStrut(7));

        JButton signupButton = new JButton("New Registration");

        signupButton.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );
        signupButton.setForeground(NAVY);
        signupButton.setBackground(
                new Color(255, 255, 255, 190)
        );

        signupButton.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(NAVY, 1),
                        new EmptyBorder(9, 12, 9, 12)
                )
        );

        signupButton.setFocusPainted(false);
        signupButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        signupButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signupButton.setPreferredSize(new Dimension(300, 39));
        signupButton.setMinimumSize(new Dimension(300, 39));
        signupButton.setMaximumSize(new Dimension(300, 39));

        signupButton.addActionListener(event -> {
            new SignupFrame().setVisible(true);
            dispose();
        });

        formPanel.add(signupButton);

        // Add the complete, centred form column to the card.
        card.add(formPanel);

        return card;
    }

    // =========================================================
    // FIELD LABEL
    // =========================================================

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );
        label.setForeground(NAVY);
        return label;
    }

    // =========================================================
    // FIELD STYLING
    // =========================================================

    private void styleTextField(JTextField field) {
        field.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        field.setForeground(TEXT);
        field.setBackground(
                new Color(255, 255, 255, 235)
        );
        field.setCaretColor(NAVY);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                FIELD_BORDER, 1
                        ),
                        new EmptyBorder(8, 10, 8, 10)
                )
        );

        field.setPreferredSize(new Dimension(300, 40));
        field.setMinimumSize(new Dimension(300, 40));
        field.setMaximumSize(new Dimension(300, 40));
    }

    // =========================================================
    // CHECKBOX STYLING
    // =========================================================

    private void styleCheckBox(JCheckBox checkBox) {
        checkBox.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );
        checkBox.setForeground(NAVY);
        checkBox.setOpaque(false);
        checkBox.setFocusPainted(false);
        checkBox.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // =========================================================
    // RESPONSIVE LOGIN OVERLAY
    // =========================================================

    private class LoginOverlay extends JPanel {

        private JPanel loginCard;

        LoginOverlay() {
            setOpaque(false);
            setLayout(null);
        }

        void setLoginCard(JPanel loginCard) {
            this.loginCard = loginCard;
            add(loginCard);
        }

        @Override
        public void doLayout() {

            if (loginCard == null) {
                return;
            }

            int width = getWidth();
            int height = getHeight();

            // Compact card width.
            int cardWidth = Math.min(
                    420,
                    Math.max(340, (int) (width * 0.29))
            );

            // Keep the card shorter than the previous version.
            int cardHeight = Math.min(
                    540,
                    Math.max(470, (int) (height * 0.68))
            );

            // Never exceed the available window dimensions.
            cardWidth = Math.min(cardWidth, width - 32);
            cardHeight = Math.min(cardHeight, height - 32);

            // Keep the panel on the left side of the background.
            int x = Math.max(16, (int) (width * 0.045));

            // Centre it vertically.
            int y = Math.max(16, (height - cardHeight) / 2);

            // Centre the panel on smaller screens.
            if (width < 1050) {
                x = Math.max(16, (width - cardWidth) / 2);
            }

            loginCard.setBounds(
                    x,
                    y,
                    cardWidth,
                    cardHeight
            );
        }
    }

    // =========================================================
    // CAMPUS BACKGROUND PANEL
    // =========================================================

    private class CampusBackground extends JPanel {

        CampusBackground() {
            setOpaque(true);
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

            if (campusImage != null) {

                int imageWidth = campusImage.getWidth();
                int imageHeight = campusImage.getHeight();

                // Fill the screen while preserving the image ratio.
                double scale = Math.max(
                        (double) width / imageWidth,
                        (double) height / imageHeight
                );

                int scaledWidth = (int) Math.ceil(
                        imageWidth * scale
                );

                int scaledHeight = (int) Math.ceil(
                        imageHeight * scale
                );

                int x = (width - scaledWidth) / 2;
                int y = (height - scaledHeight) / 2;

                g2.drawImage(
                        campusImage,
                        x,
                        y,
                        scaledWidth,
                        scaledHeight,
                        this
                );

            } else {

                GradientPaint fallback = new GradientPaint(
                        0, 0,
                        new Color(224, 243, 252),
                        0, height,
                        new Color(154, 207, 231)
                );

                g2.setPaint(fallback);
                g2.fillRect(0, 0, width, height);
            }

            g2.dispose();
        }
    }

    // =========================================================
    // TRANSLUCENT LOGIN CARD
    // =========================================================

    private static class GlassPanel extends JPanel {

        GlassPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            // Translucent white glass effect.
            g2.setColor(new Color(255, 255, 255, 190));

            g2.fill(
                    new RoundRectangle2D.Float(
                            0,
                            0,
                            width - 1,
                            height - 1,
                            22,
                            22
                    )
            );

            // Subtle white outline.
            g2.setColor(new Color(255, 255, 255, 220));

            g2.draw(
                    new RoundRectangle2D.Float(
                            0,
                            0,
                            width - 1,
                            height - 1,
                            22,
                            22
                    )
            );

            g2.dispose();

            super.paintComponent(graphics);
        }
    }

    // =========================================================
    // MAIN
    // =========================================================

    public static void main(String[] args) {
        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {
            LoginFrame frame = new LoginFrame();
            frame.setVisible(true);
        });
    }
}
