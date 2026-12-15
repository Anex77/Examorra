package com.examoraa.ui;

import com.examoraa.dao.UserDAO;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

public class ChangePasswordFrame extends JDialog {

    // =====================================================
    // EXAMORRA THEME
    // =====================================================

    private static final Color PURPLE =
            new Color(82, 67, 170);

    private static final Color DARK_PURPLE =
            new Color(55, 45, 120);

    private static final Color DARK_TEXT =
            new Color(35, 40, 55);

    private static final Color LIGHT_TEXT =
            new Color(105, 110, 125);

    private static final Color BACKGROUND =
            new Color(247, 248, 252);

    private static final Color BORDER =
            new Color(228, 231, 241);

    private static final Color WHITE =
            Color.WHITE;

    private final String username;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public ChangePasswordFrame(
            String username,
            JFrame parentFrame
    ) {

        super(
                parentFrame,
                "Change Password",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        this.username = username;

        setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        setSize(680, 620);

        setMinimumSize(
                new Dimension(600, 560)
        );

        setResizable(false);

        buildInterface();

        setLocationRelativeTo(parentFrame);
    }

    // =====================================================
    // BUILD INTERFACE
    // =====================================================

    private void buildInterface() {

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(BACKGROUND);

        // =================================================
        // HEADER
        // =================================================

        JPanel headerPanel =
                new JPanel(new BorderLayout());

        headerPanel.setBackground(WHITE);

        headerPanel.setBorder(
                new EmptyBorder(17, 25, 17, 20)
        );

        JLabel headerTitle =
                new JLabel("Change Password");

        headerTitle.setFont(
                new Font("SansSerif", Font.BOLD, 16)
        );

        headerTitle.setForeground(DARK_TEXT);

        JButton closeButton =
                new JButton("×");

        closeButton.setFont(
                new Font("SansSerif", Font.PLAIN, 25)
        );

        closeButton.setForeground(LIGHT_TEXT);
        closeButton.setBackground(WHITE);

        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        closeButton.addActionListener(
                e -> dispose()
        );

        headerPanel.add(
                headerTitle,
                BorderLayout.WEST
        );

        headerPanel.add(
                closeButton,
                BorderLayout.EAST
        );

        headerPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, BORDER
                        ),
                        new EmptyBorder(13, 25, 13, 20)
                )
        );

        // =================================================
        // CONTENT
        // =================================================

        JPanel contentPanel =
                new JPanel();

        contentPanel.setLayout(
                new BoxLayout(
                        contentPanel,
                        BoxLayout.Y_AXIS
                )
        );

        contentPanel.setBackground(WHITE);

        contentPanel.setBorder(
                new EmptyBorder(25, 30, 25, 30)
        );

        // =================================================
        // TITLE SECTION
        // =================================================

        JPanel titlePanel =
                new JPanel(
                        new BorderLayout(18, 0)
                );

        titlePanel.setOpaque(false);

        titlePanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        // Lock icon

        JLabel lockIcon =
                new JLabel("▣", SwingConstants.CENTER);

        lockIcon.setFont(
                new Font("SansSerif", Font.BOLD, 32)
        );

        lockIcon.setForeground(PURPLE);

        lockIcon.setOpaque(true);

        lockIcon.setBackground(
                new Color(240, 237, 255)
        );

        lockIcon.setPreferredSize(
                new Dimension(72, 72)
        );

        lockIcon.setMinimumSize(
                new Dimension(72, 72)
        );

        // Title and subtitle

        JPanel titleTextPanel =
                new JPanel();

        titleTextPanel.setLayout(
                new BoxLayout(
                        titleTextPanel,
                        BoxLayout.Y_AXIS
                )
        );

        titleTextPanel.setOpaque(false);

        JLabel titleLabel =
                new JLabel("Change Password");

        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 27)
        );

        titleLabel.setForeground(DARK_TEXT);

        JLabel subtitleLabel =
                new JLabel(
                        "Update your password to keep your account secure."
                );

        subtitleLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        subtitleLabel.setForeground(LIGHT_TEXT);

        titleTextPanel.add(titleLabel);

        titleTextPanel.add(
                Box.createVerticalStrut(6)
        );

        titleTextPanel.add(subtitleLabel);

        titlePanel.add(
                lockIcon,
                BorderLayout.WEST
        );

        titlePanel.add(
                titleTextPanel,
                BorderLayout.CENTER
        );

        contentPanel.add(titlePanel);

        contentPanel.add(
                Box.createVerticalStrut(22)
        );

        // =================================================
        // DIVIDER
        // =================================================

        JSeparator separator =
                new JSeparator();

        separator.setForeground(BORDER);

        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

        separator.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        contentPanel.add(separator);

        contentPanel.add(
                Box.createVerticalStrut(22)
        );

        // =================================================
        // PASSWORD CARD
        // =================================================

        JPanel passwordCard =
                new JPanel();

        passwordCard.setLayout(
                new BoxLayout(
                        passwordCard,
                        BoxLayout.Y_AXIS
                )
        );

        passwordCard.setBackground(WHITE);

        passwordCard.setOpaque(false);

        passwordCard.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        // =================================================
        // CURRENT PASSWORD
        // =================================================

        JLabel currentPasswordLabel =
                createLabel("Current Password");

        JPanel currentPasswordPanel =
                createPasswordPanel(
                        "Enter your current password"
                );

        JPasswordField currentPasswordField =
                (JPasswordField)
                        currentPasswordPanel.getClientProperty(
                                "passwordField"
                        );

        JButton currentVisibilityButton =
                (JButton)
                        currentPasswordPanel.getClientProperty(
                                "visibilityButton"
                        );

        passwordCard.add(currentPasswordLabel);

        passwordCard.add(
                Box.createVerticalStrut(8)
        );

        passwordCard.add(currentPasswordPanel);

        passwordCard.add(
                Box.createVerticalStrut(17)
        );

        // =================================================
        // NEW PASSWORD
        // =================================================

        JLabel newPasswordLabel =
                createLabel("New Password");

        JPanel newPasswordPanel =
                createPasswordPanel(
                        "Enter a new password"
                );

        JPasswordField newPasswordField =
                (JPasswordField)
                        newPasswordPanel.getClientProperty(
                                "passwordField"
                        );

        JButton newVisibilityButton =
                (JButton)
                        newPasswordPanel.getClientProperty(
                                "visibilityButton"
                        );

        passwordCard.add(newPasswordLabel);

        passwordCard.add(
                Box.createVerticalStrut(8)
        );

        passwordCard.add(newPasswordPanel);

        passwordCard.add(
                Box.createVerticalStrut(17)
        );

        // =================================================
        // CONFIRM PASSWORD
        // =================================================

        JLabel confirmPasswordLabel =
                createLabel("Confirm New Password");

        JPanel confirmPasswordPanel =
                createPasswordPanel(
                        "Re-enter your new password"
                );

        JPasswordField confirmPasswordField =
                (JPasswordField)
                        confirmPasswordPanel.getClientProperty(
                                "passwordField"
                        );

        JButton confirmVisibilityButton =
                (JButton)
                        confirmPasswordPanel.getClientProperty(
                                "visibilityButton"
                        );

        passwordCard.add(confirmPasswordLabel);

        passwordCard.add(
                Box.createVerticalStrut(8)
        );

        passwordCard.add(confirmPasswordPanel);

        passwordCard.add(
                Box.createVerticalStrut(15)
        );

        // =================================================
        // PASSWORD REQUIREMENT
        // =================================================

        JPanel requirementPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                9,
                                8
                        )
                );

        requirementPanel.setBackground(
                new Color(240, 244, 255)
        );

        requirementPanel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        requirementPanel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        43
                )
        );

        JLabel infoIcon =
                new JLabel("ⓘ");

        infoIcon.setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );

        infoIcon.setForeground(PURPLE);

        JLabel requirementLabel =
                new JLabel(
                        "Password must contain at least 6 characters."
                );

        requirementLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        requirementLabel.setForeground(
                DARK_PURPLE
        );

        requirementPanel.add(infoIcon);
        requirementPanel.add(requirementLabel);

        passwordCard.add(requirementPanel);

        contentPanel.add(passwordCard);

        // =================================================
        // FOOTER BUTTONS
        // =================================================

        JPanel footerPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                10,
                                0
                        )
                );

        footerPanel.setBackground(BACKGROUND);

        footerPanel.setBorder(
                new EmptyBorder(17, 25, 17, 25)
        );

        JButton cancelButton =
                new JButton("Cancel");

        cancelButton.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        cancelButton.setForeground(DARK_TEXT);
        cancelButton.setBackground(WHITE);

        cancelButton.setFocusPainted(false);

        cancelButton.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(9, 20, 9, 20)
                )
        );

        cancelButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        cancelButton.addActionListener(
                e -> dispose()
        );

        JButton changeButton =
                new JButton("Change Password");

        changeButton.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        changeButton.setForeground(WHITE);
        changeButton.setBackground(PURPLE);

        changeButton.setFocusPainted(false);
        changeButton.setBorderPainted(false);

        changeButton.setBorder(
                new EmptyBorder(11, 22, 11, 22)
        );

        changeButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        changeButton.addActionListener(
                e -> changePassword(
                        currentPasswordField,
                        newPasswordField,
                        confirmPasswordField
                )
        );

        footerPanel.add(cancelButton);
        footerPanel.add(changeButton);

        // =================================================
        // COMBINE PANELS
        // =================================================

        mainPanel.add(
                headerPanel,
                BorderLayout.NORTH
        );

        mainPanel.add(
                contentPanel,
                BorderLayout.CENTER
        );

        mainPanel.add(
                footerPanel,
                BorderLayout.SOUTH
        );

        setContentPane(mainPanel);

        // =================================================
        // PASSWORD VISIBILITY
        // =================================================

        setupVisibilityToggle(
                currentPasswordField,
                currentVisibilityButton
        );

        setupVisibilityToggle(
                newPasswordField,
                newVisibilityButton
        );

        setupVisibilityToggle(
                confirmPasswordField,
                confirmVisibilityButton
        );

        // =================================================
        // ENTER KEY
        // =================================================

        getRootPane().setDefaultButton(
                changeButton
        );
    }

    // =====================================================
    // CREATE LABEL
    // =====================================================

    private JLabel createLabel(String text) {

        JLabel label =
                new JLabel(text);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        label.setForeground(DARK_TEXT);

        label.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        return label;
    }

    // =====================================================
    // CREATE PASSWORD PANEL
    // =====================================================

    private JPanel createPasswordPanel(String placeholder) {

        JPanel panel =
                new JPanel(new BorderLayout());

        panel.setBackground(WHITE);

        panel.setBorder(
                new LineBorder(
                        new Color(205, 212, 228),
                        1
                )
        );

        panel.setPreferredSize(
                new Dimension(500, 43)
        );

        panel.setMinimumSize(
                new Dimension(300, 43)
        );

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 43)
        );

        panel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        // Password field

        JPasswordField passwordField =
                new JPasswordField();

        passwordField.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        passwordField.setEchoChar('•');

        passwordField.setBorder(
                new EmptyBorder(7, 11, 7, 8)
        );

        passwordField.putClientProperty(
                "JTextField.placeholderText",
                placeholder
        );

        // Visibility button

        JButton visibilityButton =
                new JButton("◉");

        visibilityButton.setFont(
                new Font("SansSerif", Font.PLAIN, 16)
        );

        visibilityButton.setForeground(LIGHT_TEXT);
        visibilityButton.setBackground(WHITE);

        visibilityButton.setBorder(
                new EmptyBorder(0, 12, 0, 12)
        );

        visibilityButton.setFocusPainted(false);
        visibilityButton.setBorderPainted(false);

        visibilityButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        visibilityButton.setToolTipText(
                "Show password"
        );

        panel.add(
                passwordField,
                BorderLayout.CENTER
        );

        panel.add(
                visibilityButton,
                BorderLayout.EAST
        );

        panel.putClientProperty(
                "passwordField",
                passwordField
        );

        panel.putClientProperty(
                "visibilityButton",
                visibilityButton
        );

        return panel;
    }

    // =====================================================
    // PASSWORD VISIBILITY TOGGLE
    // =====================================================

    private void setupVisibilityToggle(
            JPasswordField passwordField,
            JButton visibilityButton
    ) {

        visibilityButton.addActionListener(e -> {

            if (passwordField.getEchoChar() == 0) {

                passwordField.setEchoChar('•');

                visibilityButton.setText("◉");

                visibilityButton.setToolTipText(
                        "Show password"
                );

            } else {

                passwordField.setEchoChar((char) 0);

                visibilityButton.setText("◎");

                visibilityButton.setToolTipText(
                        "Hide password"
                );
            }
        });
    }

    // =====================================================
    // CHANGE PASSWORD
    // =====================================================

    private void changePassword(
            JPasswordField currentPasswordField,
            JPasswordField newPasswordField,
            JPasswordField confirmPasswordField
    ) {

        String currentPassword =
                new String(
                        currentPasswordField.getPassword()
                );

        String newPassword =
                new String(
                        newPasswordField.getPassword()
                );

        String confirmPassword =
                new String(
                        confirmPasswordField.getPassword()
                );

        // CURRENT PASSWORD EMPTY

        if (currentPassword.isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your current password.",
                    "Missing Password",
                    JOptionPane.WARNING_MESSAGE
            );

            currentPasswordField.requestFocus();

            return;
        }

        // NEW PASSWORD EMPTY

        if (newPassword.isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a new password.",
                    "Missing Password",
                    JOptionPane.WARNING_MESSAGE
            );

            newPasswordField.requestFocus();

            return;
        }

        // MINIMUM LENGTH

        if (newPassword.length() < 6) {

            JOptionPane.showMessageDialog(
                    this,
                    "New password must contain at least 6 characters.",
                    "Invalid Password",
                    JOptionPane.WARNING_MESSAGE
            );

            newPasswordField.requestFocus();

            return;
        }

        // SAME PASSWORD

        if (newPassword.equals(currentPassword)) {

            JOptionPane.showMessageDialog(
                    this,
                    "New password must be different from your current password.",
                    "Invalid Password",
                    JOptionPane.WARNING_MESSAGE
            );

            newPasswordField.requestFocus();

            return;
        }

        // CONFIRM PASSWORD

        if (!newPassword.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                    this,
                    "New password and confirmation password do not match.",
                    "Password Mismatch",
                    JOptionPane.WARNING_MESSAGE
            );

            confirmPasswordField.requestFocus();

            return;
        }

        // CHANGE PASSWORD IN DATABASE

        UserDAO userDAO =
                new UserDAO();

        boolean changed =
                userDAO.changePassword(
                        username,
                        currentPassword,
                        newPassword
                );

        if (!changed) {

            JOptionPane.showMessageDialog(
                    this,
                    "Current password is incorrect.",
                    "Password Change Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            currentPasswordField.setText("");

            currentPasswordField.requestFocus();

            return;
        }

        // SUCCESS

        JOptionPane.showMessageDialog(
                this,
                "Your password has been changed successfully.",
                "Password Changed",
                JOptionPane.INFORMATION_MESSAGE
        );

        dispose();
    }

    // =====================================================
    // MAIN METHOD FOR TESTING
    // =====================================================

    public static void main(String[] args) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(() -> {

            ChangePasswordFrame dialog =
                    new ChangePasswordFrame(
                            "testuser",
                            null
                    );

            dialog.setVisible(true);
        });
    }
}