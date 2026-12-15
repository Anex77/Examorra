package com.examoraa.ui;

import com.examoraa.dao.UserDAO;
import com.examoraa.util.EmailValidator;
import com.formdev.flatlaf.FlatLightLaf;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class SignupFrame extends JFrame {

    // =========================================================
    // THEME - MATCHES LoginFrame.java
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
    // FORM FIELDS
    // =========================================================

    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;

    private JComboBox<DepartmentItem> departmentComboBox;
    private JComboBox<SemesterItem> semesterComboBox;

    private JButton createButton;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public SignupFrame() {

        setTitle("Examorra - Create Student Account");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setResizable(true);

        loadCampusImage();

        CampusBackground background = new CampusBackground();
        background.setLayout(new BorderLayout());

        SignupOverlay overlay = new SignupOverlay();
        overlay.setOpaque(false);

        JPanel signupCard = createSignupCard();
        overlay.setSignupCard(signupCard);

        background.add(overlay, BorderLayout.CENTER);
        setContentPane(background);

        // Open the registration page in full-screen mode.
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    // =========================================================
    // LOAD BACKGROUND IMAGE
    // Uses the exact same image as LoginFrame.java.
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
    // CREATE REGISTRATION CARD
    // =========================================================

    private JPanel createSignupCard() {

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(0, 0));

        card.setBorder(new EmptyBorder(20, 28, 18, 28));

        // =====================================================
        // BRANDING
        // =====================================================

        JPanel brandingPanel = new JPanel();
        brandingPanel.setOpaque(false);
        brandingPanel.setLayout(
                new BoxLayout(brandingPanel, BoxLayout.Y_AXIS)
        );

        JPanel logoPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 8, 0)
        );

        logoPanel.setOpaque(false);
        logoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel graduationIcon = new JLabel("\u25C6");
        graduationIcon.setFont(
                new Font("SansSerif", Font.BOLD, 22)
        );
        graduationIcon.setForeground(NAVY);

        JLabel logo = new JLabel("Examorra");
        logo.setFont(
                new Font("Serif", Font.BOLD, 24)
        );
        logo.setForeground(NAVY);

        logoPanel.add(graduationIcon);
        logoPanel.add(logo);

        JLabel portalLabel = new JLabel("Exam Management System");
        portalLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );
        portalLabel.setForeground(NAVY);
        portalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel goldDivider = new JPanel();
        goldDivider.setBackground(GOLD);
        goldDivider.setPreferredSize(new Dimension(52, 3));
        goldDivider.setMinimumSize(new Dimension(52, 3));
        goldDivider.setMaximumSize(new Dimension(52, 3));
        goldDivider.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("Create Account");
        titleLabel.setFont(
                new Font("Serif", Font.BOLD, 27)
        );
        titleLabel.setForeground(NAVY);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
                "Register as a student to continue to Examorra"
        );
        subtitleLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );
        subtitleLabel.setForeground(MUTED_TEXT);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        brandingPanel.add(logoPanel);
        brandingPanel.add(Box.createVerticalStrut(3));
        brandingPanel.add(portalLabel);
        brandingPanel.add(Box.createVerticalStrut(9));
        brandingPanel.add(goldDivider);
        brandingPanel.add(Box.createVerticalStrut(9));
        brandingPanel.add(titleLabel);
        brandingPanel.add(Box.createVerticalStrut(3));
        brandingPanel.add(subtitleLabel);

        // =====================================================
        // REGISTRATION FORM
        // =====================================================

        JPanel formPanel = new JPanel();
        formPanel.setOpaque(false);
        formPanel.setLayout(
                new BoxLayout(formPanel, BoxLayout.Y_AXIS)
        );

        // -----------------------------------------------------
        // FULL NAME
        // -----------------------------------------------------

        JLabel nameLabel = createFieldLabel("Full Name");
        JTextField nameField = createTextField(
                "Enter your full name"
        );

        addFormField(formPanel, nameLabel, nameField, 7);

        // -----------------------------------------------------
        // EMAIL
        // -----------------------------------------------------

        JLabel emailLabel = createFieldLabel("Email Address");
        JTextField emailField = createTextField(
                "Enter your Gmail address"
        );

        addFormField(formPanel, emailLabel, emailField, 7);

        // -----------------------------------------------------
        // PASSWORD
        // -----------------------------------------------------

        JLabel passwordLabel = createFieldLabel("Password");

        passwordField = createPasswordField(
                "Create a password"
        );

        char passwordEchoChar = passwordField.getEchoChar();

        addFormField(formPanel, passwordLabel, passwordField, 7);

        // -----------------------------------------------------
        // CONFIRM PASSWORD
        // -----------------------------------------------------

        JLabel confirmPasswordLabel = createFieldLabel(
                "Confirm Password"
        );

        confirmPasswordField = createPasswordField(
                "Re-enter your password"
        );

        char confirmEchoChar = confirmPasswordField.getEchoChar();

        addFormField(
                formPanel,
                confirmPasswordLabel,
                confirmPasswordField,
                5
        );

        // -----------------------------------------------------
        // SHOW PASSWORD
        // -----------------------------------------------------

        JCheckBox showPasswordBox = new JCheckBox("Show password");
        styleCheckBox(showPasswordBox);
        showPasswordBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        showPasswordBox.addActionListener(event -> {

            if (showPasswordBox.isSelected()) {

                passwordField.setEchoChar((char) 0);
                confirmPasswordField.setEchoChar((char) 0);

            } else {

                passwordField.setEchoChar(passwordEchoChar);
                confirmPasswordField.setEchoChar(confirmEchoChar);
            }
        });

        formPanel.add(showPasswordBox);
        formPanel.add(Box.createVerticalStrut(5));

        // -----------------------------------------------------
        // DEPARTMENT
        // -----------------------------------------------------

        JLabel departmentLabel = createFieldLabel("Department");

        departmentComboBox = new JComboBox<>();

        departmentComboBox.addItem(
                new DepartmentItem(1, "MCA")
        );

        departmentComboBox.addItem(
                new DepartmentItem(2, "MBA")
        );

        styleComboBox(departmentComboBox);

        addFormField(
                formPanel,
                departmentLabel,
                departmentComboBox,
                7
        );

        // -----------------------------------------------------
        // SEMESTER
        // -----------------------------------------------------

        JLabel semesterLabel = createFieldLabel("Semester");

        semesterComboBox = new JComboBox<>();

        semesterComboBox.addItem(
                new SemesterItem(1, "Semester 1")
        );

        semesterComboBox.addItem(
                new SemesterItem(2, "Semester 2")
        );

        semesterComboBox.addItem(
                new SemesterItem(3, "Semester 3")
        );

        semesterComboBox.addItem(
                new SemesterItem(4, "Semester 4")
        );

        styleComboBox(semesterComboBox);

        addFormField(
                formPanel,
                semesterLabel,
                semesterComboBox,
                7
        );

        // -----------------------------------------------------
        // CREATE ACCOUNT BUTTON
        // -----------------------------------------------------

        createButton = new JButton("CREATE ACCOUNT   \u2192");

        createButton.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        createButton.setForeground(WHITE);
        createButton.setBackground(NAVY);
        createButton.setFocusPainted(false);
        createButton.setBorderPainted(false);
        createButton.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        createButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createButton.setPreferredSize(new Dimension(300, 42));
        createButton.setMinimumSize(new Dimension(300, 42));
        createButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 42)
        );

        createButton.addActionListener(event ->
                createAccount(nameField, emailField)
        );

        // =====================================================
        // ENTER-KEY NAVIGATION
        //
        // Full Name      -> Email Address
        // Email Address  -> Password
        // Password       -> Confirm Password
        // Confirm Password -> Submit registration form
        // =====================================================

        nameField.addActionListener(event ->
                emailField.requestFocusInWindow()
        );

        emailField.addActionListener(event ->
                passwordField.requestFocusInWindow()
        );

        passwordField.addActionListener(event ->
                confirmPasswordField.requestFocusInWindow()
        );

        confirmPasswordField.addActionListener(event ->
                createButton.doClick()
        );

        formPanel.add(Box.createVerticalStrut(9));
        formPanel.add(createButton);

        // =====================================================
        // LOGIN LINK
        // =====================================================

        JPanel loginPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 5, 0)
        );

        loginPanel.setOpaque(false);
        loginPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel loginText = new JLabel(
                "Already have an account?"
        );

        loginText.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );
        loginText.setForeground(MUTED_TEXT);

        JLabel loginLink = new JLabel("Login");

        loginLink.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );
        loginLink.setForeground(NAVY);
        loginLink.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        loginLink.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseClicked(
                            java.awt.event.MouseEvent event
                    ) {

                        openLoginPage();
                    }
                }
        );

        loginPanel.add(loginText);
        loginPanel.add(loginLink);

        // =====================================================
        // SCROLLABLE CONTENT
        // Supports smaller displays without cutting off fields.
        // =====================================================

        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(
                new BoxLayout(contentPanel, BoxLayout.Y_AXIS)
        );

        brandingPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(brandingPanel);
        contentPanel.add(Box.createVerticalStrut(12));
        contentPanel.add(formPanel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(loginPanel);

        JScrollPane scrollPane = new JScrollPane(contentPanel);

        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );
        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    // =========================================================
    // ADD A LABEL AND FIELD TO THE FORM
    // =========================================================

    private void addFormField(
            JPanel panel,
            JLabel label,
            JComponent field,
            int gapAfter
    ) {

        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(field);
        panel.add(Box.createVerticalStrut(gapAfter));
    }

    // =========================================================
    // OPEN LOGIN PAGE
    // =========================================================

    private void openLoginPage() {

        LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);

        dispose();
    }

    // =========================================================
    // CREATE ACCOUNT
    // Existing database registration logic is preserved.
    // =========================================================

    private void createAccount(
            JTextField nameField,
            JTextField emailField
    ) {

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        String password = new String(
                passwordField.getPassword()
        );

        String confirmPassword = new String(
                confirmPasswordField.getPassword()
        );

        DepartmentItem department =
                (DepartmentItem) departmentComboBox.getSelectedItem();

        SemesterItem semester =
                (SemesterItem) semesterComboBox.getSelectedItem();

        // -----------------------------------------------------
        // REQUIRED FIELDS
        // -----------------------------------------------------

        if (name.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all fields.",
                    "Signup",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // -----------------------------------------------------
        // NAME VALIDATION
        // -----------------------------------------------------

        if (name.length() < 2) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid full name.",
                    "Signup",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // -----------------------------------------------------
        // GMAIL VALIDATION
        // -----------------------------------------------------

        String emailError =
                EmailValidator.getValidationMessage(email);

        if (emailError != null) {

            JOptionPane.showMessageDialog(
                    this,
                    emailError,
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            emailField.requestFocusInWindow();

            return;
        }

        // -----------------------------------------------------
        // PASSWORD LENGTH
        // -----------------------------------------------------

        if (password.length() < 6) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password must contain at least 6 characters.",
                    "Signup",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // -----------------------------------------------------
        // PASSWORD MATCH
        // -----------------------------------------------------

        if (!password.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match.",
                    "Signup",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // -----------------------------------------------------
        // DEPARTMENT AND SEMESTER
        // -----------------------------------------------------

        if (department == null || semester == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select your department and semester.",
                    "Signup",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // -----------------------------------------------------
        // CREATE ACCOUNT IN DATABASE
        // -----------------------------------------------------

        createButton.setEnabled(false);
        createButton.setText("CREATING ACCOUNT...");

        try {

            UserDAO userDAO = new UserDAO();

            String studentCode = userDAO.createStudentAccount(
                    name,
                    email,
                    password,
                    department.departmentId,
                    department.code,
                    semester.semesterId
            );

            // -------------------------------------------------
            // HANDLE REGISTRATION RESULTS
            // -------------------------------------------------

            if (studentCode == null
                    || studentCode.equals("ERROR")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to create the account. Please try again.",
                        "Signup Failed",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            if (studentCode.equals("INVALID_EMAIL")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid Gmail address ending with @gmail.com.",
                        "Signup Failed",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (studentCode.equals("EMAIL_EXISTS")) {

                JOptionPane.showMessageDialog(
                        this,
                        "An account with this email already exists.",
                        "Signup Failed",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (studentCode.equals("DUPLICATE")) {

                JOptionPane.showMessageDialog(
                        this,
                        "The generated Student ID already exists. Please try again.",
                        "Signup Failed",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // -------------------------------------------------
            // SUCCESS
            // -------------------------------------------------

            showAccountCreatedDialog(studentCode);

        } catch (Exception exception) {

            JOptionPane.showMessageDialog(
                    this,
                    "An unexpected error occurred while creating your account.\n"
                            + "Please try again.",
                    "Signup Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            exception.printStackTrace();

        } finally {

            if (isDisplayable()) {

                createButton.setEnabled(true);
                createButton.setText("CREATE ACCOUNT   \u2192");
            }
        }
    }

    // =========================================================
    // ACCOUNT CREATED DIALOG
    // Preserves Student ID display, copy and login navigation.
    // =========================================================

    private void showAccountCreatedDialog(String studentCode) {

        JDialog dialog = new JDialog(
                this,
                "Account Created",
                true
        );

        dialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        dialog.setSize(520, 500);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);

        JPanel mainPanel = new JPanel();

        mainPanel.setLayout(
                new BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        );

        mainPanel.setBackground(WHITE);
        mainPanel.setBorder(
                new EmptyBorder(30, 35, 30, 35)
        );

        // -----------------------------------------------------
        // SUCCESS ICON
        // -----------------------------------------------------

        JLabel successIcon = new JLabel("\u2713");

        successIcon.setFont(
                new Font("SansSerif", Font.BOLD, 42)
        );
        successIcon.setForeground(
                new Color(55, 170, 95)
        );
        successIcon.setAlignmentX(Component.CENTER_ALIGNMENT);

        // -----------------------------------------------------
        // TITLE
        // -----------------------------------------------------

        JLabel title = new JLabel(
                "Account Created Successfully!"
        );

        title.setFont(
                new Font("SansSerif", Font.BOLD, 22)
        );
        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        // -----------------------------------------------------
        // MESSAGE
        // -----------------------------------------------------

        JLabel message = new JLabel(
                "<html><div style='text-align:center;'>"
                        + "Welcome to Examorra.<br>"
                        + "Your account has been created successfully."
                        + "</div></html>"
        );

        message.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );
        message.setForeground(MUTED_TEXT);
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        // -----------------------------------------------------
        // STUDENT ID LABEL
        // -----------------------------------------------------

        JLabel studentIdLabel = new JLabel(
                "YOUR STUDENT ID"
        );

        studentIdLabel.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );
        studentIdLabel.setForeground(MUTED_TEXT);
        studentIdLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // -----------------------------------------------------
        // STUDENT ID
        // -----------------------------------------------------

        JLabel studentId = new JLabel(studentCode);

        studentId.setFont(
                new Font("SansSerif", Font.BOLD, 32)
        );
        studentId.setForeground(NAVY);
        studentId.setAlignmentX(Component.CENTER_ALIGNMENT);

        // -----------------------------------------------------
        // INSTRUCTION
        // -----------------------------------------------------

        JLabel instruction = new JLabel(
                "<html><div style='text-align:center;'>"
                        + "Please save this ID.<br>"
                        + "You will use it to log in to Examorra."
                        + "</div></html>"
        );

        instruction.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );
        instruction.setForeground(MUTED_TEXT);
        instruction.setAlignmentX(Component.CENTER_ALIGNMENT);

        // -----------------------------------------------------
        // COPY STUDENT ID
        // -----------------------------------------------------

        JButton copyButton = new JButton("COPY STUDENT ID");

        styleDialogButton(copyButton, false);
        copyButton.setPreferredSize(new Dimension(220, 42));
        copyButton.setMaximumSize(new Dimension(220, 42));
        copyButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        final boolean[] idWasCopied = {false};

        copyButton.addActionListener(event -> {

            try {

                StringSelection selection =
                        new StringSelection(studentCode);

                Toolkit.getDefaultToolkit()
                        .getSystemClipboard()
                        .setContents(selection, null);

                idWasCopied[0] = true;
                copyButton.setText("COPIED \u2713");

            } catch (HeadlessException exception) {

                JOptionPane.showMessageDialog(
                        dialog,
                        "Unable to access the system clipboard.",
                        "Copy Student ID",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        });

        // -----------------------------------------------------
        // GO TO LOGIN
        // -----------------------------------------------------

        JButton loginButton = new JButton("GO TO LOGIN   \u2192");

        styleDialogButton(loginButton, true);
        loginButton.setPreferredSize(new Dimension(300, 45));
        loginButton.setMaximumSize(new Dimension(300, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginButton.addActionListener(event -> {

            dialog.dispose();

            LoginFrame loginFrame;

            if (idWasCopied[0]) {
                loginFrame = new LoginFrame(studentCode);
            } else {
                loginFrame = new LoginFrame();
            }

            loginFrame.setVisible(true);

            dispose();
        });

        // -----------------------------------------------------
        // ADD COMPONENTS
        // -----------------------------------------------------

        mainPanel.add(successIcon);
        mainPanel.add(Box.createVerticalStrut(7));
        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(12));
        mainPanel.add(message);
        mainPanel.add(Box.createVerticalStrut(22));
        mainPanel.add(studentIdLabel);
        mainPanel.add(Box.createVerticalStrut(4));
        mainPanel.add(studentId);
        mainPanel.add(Box.createVerticalStrut(6));
        mainPanel.add(instruction);
        mainPanel.add(Box.createVerticalStrut(18));
        mainPanel.add(copyButton);
        mainPanel.add(Box.createVerticalStrut(16));
        mainPanel.add(loginButton);

        dialog.add(mainPanel);
        dialog.setVisible(true);
    }

    // =========================================================
    // DIALOG BUTTON STYLING
    // =========================================================

    private void styleDialogButton(
            JButton button,
            boolean primary
    ) {

        button.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        button.setFocusPainted(false);
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        if (primary) {

            button.setForeground(WHITE);
            button.setBackground(NAVY);
            button.setBorder(
                    new EmptyBorder(10, 14, 10, 14)
            );

        } else {

            button.setForeground(NAVY);
            button.setBackground(new Color(240, 246, 250));
            button.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    FIELD_BORDER
                            ),
                            new EmptyBorder(9, 12, 9, 12)
                    )
            );
        }
    }

    // =========================================================
    // TEXT FIELD
    // =========================================================

    private JTextField createTextField(String placeholder) {

        JTextField field = new JTextField();

        field.putClientProperty(
                "JTextField.placeholderText",
                placeholder
        );

        styleTextField(field);

        return field;
    }

    // =========================================================
    // PASSWORD FIELD
    // =========================================================

    private JPasswordField createPasswordField(
            String placeholder
    ) {

        JPasswordField field = new JPasswordField();

        field.putClientProperty(
                "JTextField.placeholderText",
                placeholder
        );

        styleTextField(field);

        return field;
    }

    // =========================================================
    // SHARED TEXT FIELD STYLING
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
                                FIELD_BORDER,
                                1
                        ),
                        new EmptyBorder(8, 10, 8, 10)
                )
        );

        field.setPreferredSize(new Dimension(300, 38));
        field.setMinimumSize(new Dimension(150, 38));
        field.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // =========================================================
    // FIELD LABEL
    // =========================================================

    private JLabel createFieldLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 11)
        );

        label.setForeground(NAVY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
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
    // COMBO BOX STYLING
    // =========================================================

    private void styleComboBox(JComboBox<?> comboBox) {

        comboBox.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        comboBox.setForeground(TEXT);
        comboBox.setBackground(WHITE);

        comboBox.setPreferredSize(new Dimension(300, 38));
        comboBox.setMinimumSize(new Dimension(150, 38));
        comboBox.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        comboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // =========================================================
    // DEPARTMENT ITEM
    // =========================================================

    private static class DepartmentItem {

        private final int departmentId;
        private final String code;

        private DepartmentItem(
                int departmentId,
                String code
        ) {

            this.departmentId = departmentId;
            this.code = code;
        }

        @Override
        public String toString() {
            return code;
        }
    }

    // =========================================================
    // SEMESTER ITEM
    // =========================================================

    private static class SemesterItem {

        private final int semesterId;
        private final String name;

        private SemesterItem(
                int semesterId,
                String name
        ) {

            this.semesterId = semesterId;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // =========================================================
    // RESPONSIVE SIGNUP OVERLAY
    // Positions the registration card over the campus image.
    // =========================================================

    private class SignupOverlay extends JPanel {

        private JPanel signupCard;

        SignupOverlay() {

            setOpaque(false);
            setLayout(null);
        }

        void setSignupCard(JPanel signupCard) {

            this.signupCard = signupCard;
            add(signupCard);
        }

        @Override
        public void doLayout() {

            if (signupCard == null) {
                return;
            }

            int width = getWidth();
            int height = getHeight();

            // Registration needs more space than the login form.
            int cardWidth = Math.min(
                    500,
                    Math.max(390, (int) (width * 0.34))
            );

            int cardHeight = Math.min(
                    760,
                    Math.max(520, (int) (height * 0.88))
            );

            // Respect the available screen dimensions.
            cardWidth = Math.min(cardWidth, width - 32);
            cardHeight = Math.min(cardHeight, height - 32);

            int x;
            int y = Math.max(16, (height - cardHeight) / 2);

            // On wide displays, position the form on the left,
            // matching the LoginFrame layout.
            if (width >= 1050) {

                x = Math.max(16, (int) (width * 0.045));

            } else {

                // Centre the form on smaller displays.
                x = Math.max(16, (width - cardWidth) / 2);
            }

            signupCard.setBounds(
                    x,
                    y,
                    cardWidth,
                    cardHeight
            );
        }
    }

    // =========================================================
    // CAMPUS BACKGROUND
    // Uses the same image-scaling approach as LoginFrame.java.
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

                // Fill the window while preserving image proportions.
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
                        0,
                        0,
                        new Color(224, 243, 252),
                        0,
                        height,
                        new Color(154, 207, 231)
                );

                g2.setPaint(fallback);
                g2.fillRect(0, 0, width, height);
            }

            g2.dispose();
        }
    }

    // =========================================================
    // TRANSLUCENT GLASS CARD
    // Matches the LoginFrame glass panel.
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

            g2.setColor(
                    new Color(255, 255, 255, 190)
            );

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

            g2.setColor(
                    new Color(255, 255, 255, 220)
            );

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

            SignupFrame frame = new SignupFrame();
            frame.setVisible(true);
        });
    }
}