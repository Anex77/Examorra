package com.examoraa.ui;

import com.examoraa.util.DBConnection;
import com.examoraa.util.EmailValidator;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class AdminManageUsersFrame extends JFrame {

    private final String username;

    private final Color PRIMARY_COLOR = new Color(108, 92, 231);
    private final Color TEXT_COLOR = new Color(35, 35, 50);
    private final Color SECONDARY_TEXT = new Color(110, 110, 125);
    private final Color BACKGROUND_COLOR = new Color(248, 248, 252);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color BORDER_COLOR = new Color(230, 230, 238);

    private JTable userTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    /*
     * Stores the ID generated during the most recent
     * Add User operation.
     *
     * Example:
     * FAC002
     * 26MCA02
     */
    private String lastGeneratedLoginId;

    public AdminManageUsersFrame(String username) {

        this.username = username;

        setTitle("Examorra - Manage Users");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        buildUI();
        loadUsers();
    }

    // =============================================================
    // BUILD UI
    // =============================================================

    private void buildUI() {

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(
                BACKGROUND_COLOR
        );

        // =========================================================
        // TOP BAR
        // =========================================================

        JPanel topBar =
                new JPanel(new BorderLayout());

        topBar.setBackground(Color.WHITE);

        topBar.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        30,
                        18,
                        30
                )
        );

        JPanel titlePanel =
                new JPanel();

        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS
                )
        );

        titlePanel.setOpaque(false);

        JLabel titleLabel =
                new JLabel("Manage Users");

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        24
                )
        );

        titleLabel.setForeground(
                PRIMARY_COLOR
        );

        JLabel subtitleLabel =
                new JLabel(
                        "Manage user accounts, students and faculty"
                );

        subtitleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        subtitleLabel.setForeground(
                SECONDARY_TEXT
        );

        titlePanel.add(titleLabel);

        titlePanel.add(
                Box.createVerticalStrut(3)
        );

        titlePanel.add(subtitleLabel);

        topBar.add(
                titlePanel,
                BorderLayout.WEST
        );

        JButton backButton =
                new JButton("← Back");

        backButton.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        backButton.setFocusPainted(false);

        backButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        backButton.addActionListener(
                e -> {

                    new AdminDashboard(
                            username
                    ).setVisible(true);

                    dispose();
                }
        );

        topBar.add(
                backButton,
                BorderLayout.EAST
        );

        mainPanel.add(
                topBar,
                BorderLayout.NORTH
        );

        // =========================================================
        // CENTER CONTENT
        // =========================================================

        JPanel contentPanel =
                new JPanel(
                        new BorderLayout()
                );

        contentPanel.setBackground(
                BACKGROUND_COLOR
        );

        contentPanel.setBorder(
                new EmptyBorder(
                        25,
                        35,
                        30,
                        35
                )
        );

        // =========================================================
        // TOOLBAR
        // =========================================================

        JPanel toolbar =
                new JPanel(
                        new BorderLayout(
                                15,
                                0
                        )
                );

        toolbar.setOpaque(false);

        // ---------------------------------------------------------
        // SEARCH
        // ---------------------------------------------------------

        JPanel searchPanel =
                new JPanel(
                        new BorderLayout(
                                8,
                                0
                        )
                );

        searchPanel.setOpaque(false);

        JLabel searchLabel =
                new JLabel("Search:");

        searchLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        searchLabel.setForeground(
                TEXT_COLOR
        );

        searchField =
                new JTextField();

        searchField.setPreferredSize(
                new Dimension(
                        280,
                        35
                )
        );

        JButton searchButton =
                createPrimaryButton(
                        "Search"
                );

        searchPanel.add(
                searchLabel,
                BorderLayout.WEST
        );

        searchPanel.add(
                searchField,
                BorderLayout.CENTER
        );

        searchPanel.add(
                searchButton,
                BorderLayout.EAST
        );

        toolbar.add(
                searchPanel,
                BorderLayout.WEST
        );

        // ---------------------------------------------------------
        // RIGHT ACTIONS
        // ---------------------------------------------------------

        JPanel actionPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                8,
                                0
                        )
                );

        actionPanel.setOpaque(false);

        JButton refreshButton =
                new JButton("Refresh");

        refreshButton.setFocusPainted(false);

        refreshButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        JButton addButton =
                createPrimaryButton(
                        "+ Add User"
                );

        actionPanel.add(
                refreshButton
        );

        actionPanel.add(
                addButton
        );

        toolbar.add(
                actionPanel,
                BorderLayout.EAST
        );

        contentPanel.add(
                toolbar,
                BorderLayout.NORTH
        );

        // =========================================================
        // USER TABLE
        // =========================================================

        String[] columns = {
                "User ID",
                "Login ID",
                "Role",
                "Name",
                "Email",
                "Department",
                "Year",
                "Semester"
        };

        tableModel =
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

        userTable =
                new JTable(tableModel);

        userTable.setRowHeight(34);

        userTable.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        userTable.getTableHeader()
                .setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                12
                        )
                );

        userTable.getTableHeader()
                .setBackground(
                        Color.WHITE
                );

        userTable.getTableHeader()
                .setForeground(
                        TEXT_COLOR
                );

        userTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        userTable.setAutoCreateRowSorter(
                true
        );

        JScrollPane scrollPane =
                new JScrollPane(
                        userTable
                );

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        BORDER_COLOR
                )
        );

        JPanel tableCard =
                new JPanel(
                        new BorderLayout()
                );

        tableCard.setBackground(
                CARD_COLOR
        );

        tableCard.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        18,
                        18,
                        18
                )
        );

        tableCard.add(
                scrollPane,
                BorderLayout.CENTER
        );

        contentPanel.add(
                tableCard,
                BorderLayout.CENTER
        );

        // =========================================================
        // BOTTOM BUTTONS
        // =========================================================

        JPanel bottomPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                10,
                                15
                        )
                );

        bottomPanel.setOpaque(false);

        JButton editButton =
                createPrimaryButton(
                        "Edit Selected"
                );

        JButton deleteButton =
                new JButton(
                        "Delete Selected"
                );

        deleteButton.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        deleteButton.setFocusPainted(false);

        deleteButton.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        bottomPanel.add(
                editButton
        );

        bottomPanel.add(
                deleteButton
        );

        contentPanel.add(
                bottomPanel,
                BorderLayout.SOUTH
        );

        mainPanel.add(
                contentPanel,
                BorderLayout.CENTER
        );

        // =========================================================
        // ACTIONS
        // =========================================================

        searchButton.addActionListener(
                e -> searchUsers()
        );

        searchField.addActionListener(
                e -> searchUsers()
        );

        refreshButton.addActionListener(
                e -> {

                    searchField.setText("");

                    loadUsers();
                }
        );

        addButton.addActionListener(
                e -> showUserDialog(null)
        );

        editButton.addActionListener(
                e -> editSelectedUser()
        );

        deleteButton.addActionListener(
                e -> deleteSelectedUser()
        );

        setContentPane(
                mainPanel
        );
    }

    // =============================================================
    // LOAD USERS
    // =============================================================

    private void loadUsers() {

        tableModel.setRowCount(0);

        String sql = """
                SELECT
                    u.user_id,
                    u.username,
                    u.role,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.student_code
                        WHEN u.role = 'FACULTY'
                            THEN f.faculty_code
                        ELSE u.username
                    END AS login_id,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.name
                        WHEN u.role = 'FACULTY'
                            THEN f.name
                        ELSE NULL
                    END AS name,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.email
                        WHEN u.role = 'FACULTY'
                            THEN f.email
                        ELSE NULL
                    END AS email,

                    d.department_name,
                    y.year_name,
                    sem.semester_name

                FROM users u

                LEFT JOIN students s
                    ON u.username = s.username
                    AND u.role = 'STUDENT'

                LEFT JOIN faculty f
                    ON u.username = f.username
                    AND u.role = 'FACULTY'

                LEFT JOIN departments d
                    ON s.department_id = d.department_id

                LEFT JOIN semesters sem
                    ON s.semester_id = sem.semester_id

                LEFT JOIN years y
                    ON sem.year_id = y.year_id

                ORDER BY u.user_id
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                tableModel.addRow(
                        new Object[]{
                                resultSet.getInt(
                                        "user_id"
                                ),
                                resultSet.getString(
                                        "login_id"
                                ),
                                resultSet.getString(
                                        "role"
                                ),
                                resultSet.getString(
                                        "name"
                                ),
                                resultSet.getString(
                                        "email"
                                ),
                                resultSet.getString(
                                        "department_name"
                                ),
                                resultSet.getString(
                                        "year_name"
                                ),
                                resultSet.getString(
                                        "semester_name"
                                )
                        }
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load users.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // SEARCH USERS
    // =============================================================

    private void searchUsers() {

        String searchText =
                searchField.getText()
                        .trim();

        if (searchText.isEmpty()) {

            loadUsers();

            return;
        }

        tableModel.setRowCount(0);

        String sql = """
                SELECT
                    u.user_id,
                    u.username,
                    u.role,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.student_code
                        WHEN u.role = 'FACULTY'
                            THEN f.faculty_code
                        ELSE u.username
                    END AS login_id,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.name
                        WHEN u.role = 'FACULTY'
                            THEN f.name
                        ELSE NULL
                    END AS name,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.email
                        WHEN u.role = 'FACULTY'
                            THEN f.email
                        ELSE NULL
                    END AS email,

                    d.department_name,
                    y.year_name,
                    sem.semester_name

                FROM users u

                LEFT JOIN students s
                    ON u.username = s.username
                    AND u.role = 'STUDENT'

                LEFT JOIN faculty f
                    ON u.username = f.username
                    AND u.role = 'FACULTY'

                LEFT JOIN departments d
                    ON s.department_id = d.department_id

                LEFT JOIN semesters sem
                    ON s.semester_id = sem.semester_id

                LEFT JOIN years y
                    ON sem.year_id = y.year_id

                WHERE
                    CAST(u.user_id AS CHAR) LIKE ?
                    OR u.username LIKE ?
                    OR u.role LIKE ?
                    OR s.student_code LIKE ?
                    OR f.faculty_code LIKE ?
                    OR s.name LIKE ?
                    OR f.name LIKE ?
                    OR s.email LIKE ?
                    OR f.email LIKE ?
                    OR d.department_name LIKE ?
                    OR y.year_name LIKE ?
                    OR sem.semester_name LIKE ?

                ORDER BY u.user_id
                """;

        String value =
                "%" + searchText + "%";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            for (int i = 1; i <= 12; i++) {

                statement.setString(
                        i,
                        value
                );
            }

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    tableModel.addRow(
                            new Object[]{
                                    resultSet.getInt(
                                            "user_id"
                                    ),
                                    resultSet.getString(
                                            "login_id"
                                    ),
                                    resultSet.getString(
                                            "role"
                                    ),
                                    resultSet.getString(
                                            "name"
                                    ),
                                    resultSet.getString(
                                            "email"
                                    ),
                                    resultSet.getString(
                                            "department_name"
                                    ),
                                    resultSet.getString(
                                            "year_name"
                                    ),
                                    resultSet.getString(
                                            "semester_name"
                                    )
                            }
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to search users.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // USER DIALOG
    // =============================================================

    private void showUserDialog(
            UserData existingUser
    ) {

        boolean editing =
                existingUser != null;

        JDialog dialog =
                new JDialog(
                        this,
                        editing
                                ? "Edit User"
                                : "Add User",
                        true
                );

        dialog.setSize(
                560,
                700
        );

        dialog.setLocationRelativeTo(
                this
        );

        dialog.setResizable(false);

        JPanel mainPanel =
                new JPanel();

        mainPanel.setLayout(
                new BoxLayout(
                        mainPanel,
                        BoxLayout.Y_AXIS
                )
        );

        mainPanel.setBorder(
                new EmptyBorder(
                        25,
                        30,
                        20,
                        30
                )
        );

        mainPanel.setBackground(
                Color.WHITE
        );

        // =========================================================
        // ACCOUNT INFORMATION
        // =========================================================

        JLabel accountTitle =
                createSectionTitle(
                        "Account Information"
                );

        mainPanel.add(
                accountTitle
        );

        mainPanel.add(
                Box.createVerticalStrut(12)
        );

        JTextField loginIdField =
                new JTextField();

        JPasswordField passwordField =
                new JPasswordField();

        JComboBox<String> roleCombo =
                new JComboBox<>(
                        new String[]{
                                "STUDENT",
                                "FACULTY",
                                "ATTENDANCE_OFFICER",
                                "ADMIN"
                        }
                );

        mainPanel.add(
                createFormRow(
                        "Login ID:",
                        loginIdField
                )
        );

        mainPanel.add(
                Box.createVerticalStrut(10)
        );

        mainPanel.add(
                createFormRow(
                        editing
                                ? "Password (optional):"
                                : "Temporary Password:",
                        passwordField
                )
        );

        mainPanel.add(
                Box.createVerticalStrut(10)
        );

        mainPanel.add(
                createFormRow(
                        "Role:",
                        roleCombo
                )
        );

        mainPanel.add(
                Box.createVerticalStrut(22)
        );

        // =========================================================
        // PROFILE INFORMATION
        // =========================================================

        JLabel detailsTitle =
                createSectionTitle(
                        "Profile Information"
                );

        mainPanel.add(
                detailsTitle
        );

        mainPanel.add(
                Box.createVerticalStrut(12)
        );

        JTextField nameField =
                new JTextField();

        JTextField emailField =
                new JTextField();

        JComboBox<DepartmentItem>
                departmentCombo =
                new JComboBox<>();

        JComboBox<YearItem>
                yearCombo =
                new JComboBox<>();

        JComboBox<SemesterItem>
                semesterCombo =
                new JComboBox<>();

        loadDepartments(
                departmentCombo
        );

        loadYears(
                yearCombo
        );

        YearItem initialYear =
                (YearItem) yearCombo.getSelectedItem();

        if (initialYear != null) {

            loadSemesters(
                    semesterCombo,
                    initialYear.id
            );
        }

        // ---------------------------------------------------------
        // YEAR → SEMESTER DEPENDENCY
        // ---------------------------------------------------------

        yearCombo.addActionListener(
                e -> {

                    YearItem selectedYear =
                            (YearItem)
                                    yearCombo.getSelectedItem();

                    if (selectedYear == null) {

                        semesterCombo.removeAllItems();

                        return;
                    }

                    loadSemesters(
                            semesterCombo,
                            selectedYear.id
                    );
                }
        );

        mainPanel.add(
                createFormRow(
                        "Name:",
                        nameField
                )
        );

        mainPanel.add(
                Box.createVerticalStrut(10)
        );

        mainPanel.add(
                createFormRow(
                        "Email:",
                        emailField
                )
        );

        mainPanel.add(
                Box.createVerticalStrut(10)
        );

        mainPanel.add(
                createFormRow(
                        "Department:",
                        departmentCombo
                )
        );

        mainPanel.add(
                Box.createVerticalStrut(10)
        );

        mainPanel.add(
                createFormRow(
                        "Year:",
                        yearCombo
                )
        );

        mainPanel.add(
                Box.createVerticalStrut(10)
        );

        mainPanel.add(
                createFormRow(
                        "Semester:",
                        semesterCombo
                )
        );

        // =========================================================
        // LOAD EXISTING USER
        // =========================================================

        if (editing) {

            loginIdField.setText(
                    existingUser.loginId
            );

            roleCombo.setSelectedItem(
                    existingUser.role
            );

            nameField.setText(
                    existingUser.name == null
                            ? ""
                            : existingUser.name
            );

            emailField.setText(
                    existingUser.email == null
                            ? ""
                            : existingUser.email
            );

            selectDepartment(
                    departmentCombo,
                    existingUser.departmentId
            );

            selectYear(
                    yearCombo,
                    existingUser.yearId
            );

            if (existingUser.yearId != null) {

                loadSemesters(
                        semesterCombo,
                        existingUser.yearId
                );
            }

            selectSemester(
                    semesterCombo,
                    existingUser.semesterId
            );

            /*
             * Login IDs are system-generated for students
             * and faculty. They should not be edited here.
             */
            loginIdField.setEnabled(false);
        }

        // =========================================================
        // ROLE FIELD CONTROL
        // =========================================================

        Runnable updateFields =
                () -> {

                    String role =
                            String.valueOf(
                                    roleCombo
                                            .getSelectedItem()
                            );

                    boolean student =
                            "STUDENT".equals(role);

                    boolean faculty =
                            "FACULTY".equals(role);

                    boolean profile =
                            student || faculty;

                    nameField.setEnabled(
                            profile
                    );

                    emailField.setEnabled(
                            profile
                    );

                    departmentCombo.setEnabled(
                            student
                    );

                    yearCombo.setEnabled(
                            student
                    );

                    semesterCombo.setEnabled(
                            student
                    );

                    /*
                     * Student and Faculty Login IDs are
                     * generated automatically.
                     *
                     * Admin and Attendance Officer IDs
                     * are entered manually.
                     */
                    if (!editing) {

                        if (student) {

                            loginIdField.setText(
                                    "Generated automatically"
                            );

                            loginIdField.setEnabled(
                                    false
                            );

                        } else if (faculty) {

                            loginIdField.setText(
                                    "Generated automatically"
                            );

                            loginIdField.setEnabled(
                                    false
                            );

                        } else {

                            loginIdField.setText("");

                            loginIdField.setEnabled(
                                    true
                            );
                        }
                    }
                };

        roleCombo.addActionListener(
                e -> updateFields.run()
        );

        updateFields.run();

        mainPanel.add(
                Box.createVerticalStrut(22)
        );

        // =========================================================
        // BUTTONS
        // =========================================================

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                10,
                                0
                        )
                );

        buttonPanel.setOpaque(false);

        JButton cancelButton =
                new JButton("Cancel");

        JButton saveButton =
                createPrimaryButton(
                        editing
                                ? "Save Changes"
                                : "Add User"
                );

        cancelButton.setFocusPainted(
                false
        );

        cancelButton.addActionListener(
                e -> dialog.dispose()
        );

        saveButton.addActionListener(
                e -> {

                    String newUsername =
                            loginIdField
                                    .getText()
                                    .trim();

                    String password =
                            new String(
                                    passwordField
                                            .getPassword()
                            );

                    String role =
                            String.valueOf(
                                    roleCombo
                                            .getSelectedItem()
                            );

                    String name =
                            nameField
                                    .getText()
                                    .trim();

                    String email =
                            emailField
                                    .getText()
                                    .trim();

                    // -------------------------------------------------
                    // VALIDATION
                    // -------------------------------------------------

                    boolean manualLoginIdRole =
                            "ATTENDANCE_OFFICER".equals(role)
                                    || "ADMIN".equals(role);

                    if (!editing
                            && manualLoginIdRole
                            && newUsername.isEmpty()) {

                        showError(
                                dialog,
                                "Login ID is required."
                        );

                        return;
                    }

                    if (!editing
                            && password.isEmpty()) {

                        showError(
                                dialog,
                                "Temporary password is required."
                        );

                        return;
                    }

                    boolean profileRole =
                            "STUDENT".equals(role)
                                    || "FACULTY".equals(role);

                    if (profileRole
                            && name.isEmpty()) {

                        showError(
                                dialog,
                                "Name is required."
                        );

                        return;
                    }

                    if (profileRole
                            && email.isEmpty()) {

                        showError(
                                dialog,
                                "Email is required."
                        );

                        return;
                    }

                    if (profileRole
                            && !editing) {

                        String emailError =
                                EmailValidator.getValidationMessage(
                                        email
                                );

                        if (emailError != null) {

                            showError(
                                    dialog,
                                    emailError
                            );

                            emailField.requestFocusInWindow();

                            return;
                        }
                    }

                    Integer departmentId =
                            null;

                    Integer yearId =
                            null;

                    Integer semesterId =
                            null;

                    if ("STUDENT".equals(role)) {

                        DepartmentItem department =
                                (DepartmentItem)
                                        departmentCombo
                                                .getSelectedItem();

                        YearItem year =
                                (YearItem)
                                        yearCombo
                                                .getSelectedItem();

                        SemesterItem semester =
                                (SemesterItem)
                                        semesterCombo
                                                .getSelectedItem();

                        if (department == null) {

                            showError(
                                    dialog,
                                    "Please select a department."
                            );

                            return;
                        }

                        if (year == null) {

                            showError(
                                    dialog,
                                    "Please select a year."
                            );

                            return;
                        }

                        if (semester == null) {

                            showError(
                                    dialog,
                                    "Please select a semester."
                            );

                            return;
                        }

                        departmentId =
                                department.id;

                        yearId =
                                year.id;

                        semesterId =
                                semester.id;

                        if (!isSemesterBelongsToYear(
                                semesterId,
                                yearId
                        )) {

                            showError(
                                    dialog,
                                    "The selected semester does not belong "
                                            + "to the selected year."
                            );

                            return;
                        }
                    }

                    boolean success;

                    if (editing) {

                        success =
                                updateUser(
                                        existingUser.userId,
                                        existingUser.username,
                                        password,
                                        role,
                                        name,
                                        email,
                                        departmentId,
                                        semesterId
                                );

                    } else {

                        success =
                                addUser(
                                        newUsername,
                                        password,
                                        role,
                                        name,
                                        email,
                                        departmentId,
                                        semesterId
                                );
                    }

                    if (success) {

                        String successMessage;

                        if (editing) {

                            successMessage =
                                    "User updated successfully.";

                        } else if (
                                "STUDENT".equals(role)
                                        || "FACULTY".equals(role)
                        ) {

                            successMessage =
                                    "User added successfully."
                                            + "\n\nLogin ID: "
                                            + lastGeneratedLoginId;

                        } else {

                            successMessage =
                                    "User added successfully."
                                            + "\n\nLogin ID: "
                                            + newUsername;
                        }

                        JOptionPane.showMessageDialog(
                                dialog,
                                successMessage,
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        dialog.dispose();

                        loadUsers();
                    }
                }
        );

        buttonPanel.add(
                cancelButton
        );

        buttonPanel.add(
                saveButton
        );

        mainPanel.add(
                buttonPanel
        );

        dialog.setContentPane(
                mainPanel
        );

        dialog.setVisible(true);
    }

    // =============================================================
    // LOAD DEPARTMENTS
    // =============================================================

    private void loadDepartments(
            JComboBox<DepartmentItem> comboBox
    ) {

        comboBox.removeAllItems();

        String sql = """
                SELECT
                    department_id,
                    department_name,
                    department_code
                FROM departments
                ORDER BY department_id
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                comboBox.addItem(
                        new DepartmentItem(
                                resultSet.getInt(
                                        "department_id"
                                ),
                                resultSet.getString(
                                        "department_name"
                                ),
                                resultSet.getString(
                                        "department_code"
                                )
                        )
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load departments.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // LOAD YEARS
    // =============================================================

    private void loadYears(
            JComboBox<YearItem> comboBox
    ) {

        comboBox.removeAllItems();

        String sql = """
                SELECT
                    year_id,
                    year_name
                FROM years
                ORDER BY year_id
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                comboBox.addItem(
                        new YearItem(
                                resultSet.getInt(
                                        "year_id"
                                ),
                                resultSet.getString(
                                        "year_name"
                                )
                        )
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load years.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // LOAD SEMESTERS FOR SELECTED YEAR
    // =============================================================

    private void loadSemesters(
            JComboBox<SemesterItem> comboBox,
            int yearId
    ) {

        comboBox.removeAllItems();

        String sql = """
                SELECT
                    semester_id,
                    semester_name
                FROM semesters
                WHERE year_id = ?
                ORDER BY semester_id
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    yearId
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                while (resultSet.next()) {

                    comboBox.addItem(
                            new SemesterItem(
                                    resultSet.getInt(
                                            "semester_id"
                                    ),
                                    resultSet.getString(
                                            "semester_name"
                                    )
                            )
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load semesters.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // CHECK SEMESTER/YEAR RELATIONSHIP
    // =============================================================

    private boolean isSemesterBelongsToYear(
            int semesterId,
            int yearId
    ) {

        String sql = """
                SELECT semester_id
                FROM semesters
                WHERE semester_id = ?
                  AND year_id = ?
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    semesterId
            );

            statement.setInt(
                    2,
                    yearId
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }

    // =============================================================
    // SELECT DEPARTMENT DURING EDIT
    // =============================================================

    private void selectDepartment(
            JComboBox<DepartmentItem> comboBox,
            Integer departmentId
    ) {

        if (departmentId == null) {
            return;
        }

        for (int i = 0;
             i < comboBox.getItemCount();
             i++) {

            DepartmentItem item =
                    comboBox.getItemAt(i);

            if (item.id == departmentId) {

                comboBox.setSelectedIndex(i);

                return;
            }
        }
    }

    // =============================================================
    // SELECT YEAR DURING EDIT
    // =============================================================

    private void selectYear(
            JComboBox<YearItem> comboBox,
            Integer yearId
    ) {

        if (yearId == null) {
            return;
        }

        for (int i = 0;
             i < comboBox.getItemCount();
             i++) {

            YearItem item =
                    comboBox.getItemAt(i);

            if (item.id == yearId) {

                comboBox.setSelectedIndex(i);

                return;
            }
        }
    }

    // =============================================================
    // SELECT SEMESTER DURING EDIT
    // =============================================================

    private void selectSemester(
            JComboBox<SemesterItem> comboBox,
            Integer semesterId
    ) {

        if (semesterId == null) {
            return;
        }

        for (int i = 0;
             i < comboBox.getItemCount();
             i++) {

            SemesterItem item =
                    comboBox.getItemAt(i);

            if (item.id == semesterId) {

                comboBox.setSelectedIndex(i);

                return;
            }
        }
    }

    // =============================================================
    // ADD USER
    // =============================================================

    private boolean addUser(
            String requestedLoginId,
            String password,
            String role,
            String name,
            String email,
            Integer departmentId,
            Integer semesterId
    ) {

        Connection connection = null;

        lastGeneratedLoginId = null;

        email = EmailValidator.normalize(email);

        if (("STUDENT".equals(role) || "FACULTY".equals(role))
                && !EmailValidator.isValidGmailAddress(email)) {

            JOptionPane.showMessageDialog(
                    this,
                    EmailValidator.getValidationMessage(email),
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        try {

            connection =
                    DBConnection.getConnection();

            connection.setAutoCommit(false);

            String loginId =
                    requestedLoginId;

            /*
             * -----------------------------------------------------
             * GENERATE STUDENT ID
             * -----------------------------------------------------
             */

            if ("STUDENT".equals(role)) {

                if (departmentId == null) {

                    throw new SQLException(
                            "Department is required for a student."
                    );
                }

                String departmentCode =
                        getDepartmentCode(
                                connection,
                                departmentId
                        );

                if (departmentCode == null
                        || departmentCode.isBlank()) {

                    throw new SQLException(
                            "Unable to determine the department code."
                    );
                }

                loginId =
                        generateNextStudentCode(
                                connection,
                                departmentCode
                        );
            }

            /*
             * -----------------------------------------------------
             * GENERATE FACULTY ID
             * -----------------------------------------------------
             */

            else if ("FACULTY".equals(role)) {

                long nextFacultyId =
                        getNextAutoIncrementValue(
                                connection,
                                "faculty"
                        );

                loginId =
                        String.format(
                                "FAC%03d",
                                nextFacultyId
                        );
            }

            lastGeneratedLoginId =
                    loginId;

            /*
             * -----------------------------------------------------
             * INSERT ACCOUNT
             * -----------------------------------------------------
             *
             * For Student and Faculty, the public Login ID is
             * also stored as the internal username for the new
             * account.
             *
             * Existing accounts are not changed here.
             */

            String userSql = """
                    INSERT INTO users
                        (
                            username,
                            password,
                            role
                        )
                    VALUES (?, ?, ?)
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    userSql
                            )
            ) {

                statement.setString(
                        1,
                        loginId
                );

                statement.setString(
                        2,
                        password
                );

                statement.setString(
                        3,
                        role
                );

                statement.executeUpdate();
            }

            /*
             * -----------------------------------------------------
             * STUDENT PROFILE
             * -----------------------------------------------------
             */

            if ("STUDENT".equals(role)) {

                String studentSql = """
                        INSERT INTO students
                            (
                                student_code,
                                name,
                                email,
                                username,
                                department_id,
                                semester_id
                            )
                        VALUES (?, ?, ?, ?, ?, ?)
                        """;

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        studentSql
                                )
                ) {

                    statement.setString(
                            1,
                            loginId
                    );

                    statement.setString(
                            2,
                            name
                    );

                    statement.setString(
                            3,
                            email
                    );

                    statement.setString(
                            4,
                            loginId
                    );

                    statement.setInt(
                            5,
                            departmentId
                    );

                    statement.setInt(
                            6,
                            semesterId
                    );

                    statement.executeUpdate();
                }
            }

            /*
             * -----------------------------------------------------
             * FACULTY PROFILE
             * -----------------------------------------------------
             */

            else if ("FACULTY".equals(role)) {

                String facultySql = """
                        INSERT INTO faculty
                            (
                                faculty_code,
                                name,
                                email,
                                username
                            )
                        VALUES (?, ?, ?, ?)
                        """;

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        facultySql
                                )
                ) {

                    statement.setString(
                            1,
                            loginId
                    );

                    statement.setString(
                            2,
                            name
                    );

                    statement.setString(
                            3,
                            email
                    );

                    statement.setString(
                            4,
                            loginId
                    );

                    statement.executeUpdate();
                }
            }

            connection.commit();

            return true;

        } catch (SQLIntegrityConstraintViolationException e) {

            if (connection != null) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();

            String message;

            if ("FACULTY".equals(role)) {

                message =
                        "Unable to add faculty.\n\n"
                                + "The generated Faculty ID or email "
                                + "may already exist.\n\n"
                                + e.getMessage();

            } else if ("STUDENT".equals(role)) {

                message =
                        "Unable to add student.\n\n"
                                + "The generated Student ID, email, "
                                + "or account information may already exist.\n\n"
                                + e.getMessage();

            } else {

                message =
                        "Unable to add user.\n\n"
                                + e.getMessage();
            }

            JOptionPane.showMessageDialog(
                    this,
                    message,
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;

        } catch (SQLException e) {

            if (connection != null) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to add user.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;

        } finally {

            closeConnection(
                    connection
            );
        }
    }

    // =============================================================
    // GET NEXT AUTO-INCREMENT VALUE
    // =============================================================

    private long getNextAutoIncrementValue(
            Connection connection,
            String tableName
    ) throws SQLException {

        /*
         * Make sure INFORMATION_SCHEMA returns the latest
         * AUTO_INCREMENT value for this connection.
         */
        try (
                Statement statement =
                        connection.createStatement()
        ) {

            statement.execute(
                    "SET SESSION information_schema_stats_expiry = 0"
            );
        }

        String sql = """
                SELECT AUTO_INCREMENT
                FROM INFORMATION_SCHEMA.TABLES
                WHERE TABLE_SCHEMA = DATABASE()
                  AND TABLE_NAME = ?
                """;

        try (
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    tableName
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    long value =
                            resultSet.getLong(
                                    "AUTO_INCREMENT"
                            );

                    if (resultSet.wasNull()) {

                        throw new SQLException(
                                "Unable to determine the next "
                                        + "AUTO_INCREMENT value for "
                                        + tableName
                        );
                    }

                    return value;
                }
            }
        }

        throw new SQLException(
                "Unable to determine the next "
                        + "AUTO_INCREMENT value for "
                        + tableName
        );
    }

    // =============================================================
    // GET DEPARTMENT CODE
    // =============================================================

    private String getDepartmentCode(
            Connection connection,
            int departmentId
    ) throws SQLException {

        String sql = """
                SELECT department_code
                FROM departments
                WHERE department_id = ?
                """;

        try (
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    departmentId
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    return resultSet.getString(
                            "department_code"
                    );
                }
            }
        }

        return null;
    }

    // =============================================================
    // GENERATE NEXT STUDENT CODE
    // =============================================================

    private String generateNextStudentCode(
            Connection connection,
            String departmentCode
    ) throws SQLException {

        String code =
                departmentCode.trim()
                        .toUpperCase();

        int admissionYear =
                LocalDate.now()
                        .getYear() % 100;

        String prefix =
                String.format(
                        "%02d%s",
                        admissionYear,
                        code
                );

        String sql = """
                SELECT
                    COALESCE(
                        MAX(
                            CAST(
                                SUBSTRING(
                                    student_code,
                                    ?
                                ) AS UNSIGNED
                            )
                        ),
                        0
                    ) + 1 AS next_sequence
                FROM students
                WHERE student_code LIKE ?
                """;

        try (
                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    prefix.length() + 1
            );

            statement.setString(
                    2,
                    prefix + "%"
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    int nextSequence =
                            resultSet.getInt(
                                    "next_sequence"
                            );

                    return prefix
                            + String.format(
                            "%02d",
                            nextSequence
                    );
                }
            }
        }

        throw new SQLException(
                "Unable to generate the next Student ID."
        );
    }

    // =============================================================
    // UPDATE USER
    // =============================================================

    private boolean updateUser(
            int userId,
            String oldUsername,
            String password,
            String role,
            String name,
            String email,
            Integer departmentId,
            Integer semesterId
    ) {

        Connection connection = null;

        try {

            connection =
                    DBConnection.getConnection();

            connection.setAutoCommit(false);

            // -----------------------------------------------------
            // GET OLD ROLE
            // -----------------------------------------------------

            String oldRole;

            String oldRoleSql = """
                    SELECT role
                    FROM users
                    WHERE user_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    oldRoleSql
                            )
            ) {

                statement.setInt(
                        1,
                        userId
                );

                try (
                        ResultSet resultSet =
                                statement.executeQuery()
                ) {

                    if (!resultSet.next()) {

                        throw new SQLException(
                                "User not found."
                        );
                    }

                    oldRole =
                            resultSet.getString(
                                    "role"
                            );
                }
            }

            // -----------------------------------------------------
            // UPDATE USER ACCOUNT
            // -----------------------------------------------------

            String userSql;

            if (password.isEmpty()) {

                userSql = """
                        UPDATE users
                        SET role = ?
                        WHERE user_id = ?
                        """;

            } else {

                userSql = """
                        UPDATE users
                        SET password = ?,
                            role = ?
                        WHERE user_id = ?
                        """;
            }

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    userSql
                            )
            ) {

                if (password.isEmpty()) {

                    statement.setString(
                            1,
                            role
                    );

                    statement.setInt(
                            2,
                            userId
                    );

                } else {

                    statement.setString(
                            1,
                            password
                    );

                    statement.setString(
                            2,
                            role
                    );

                    statement.setInt(
                            3,
                            userId
                    );
                }

                statement.executeUpdate();
            }

            // -----------------------------------------------------
            // REMOVE OLD STUDENT PROFILE
            // -----------------------------------------------------

            if ("STUDENT".equals(oldRole)
                    && !"STUDENT".equals(role)) {

                String sql = """
                        DELETE FROM students
                        WHERE username = ?
                        """;

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(sql)
                ) {

                    statement.setString(
                            1,
                            oldUsername
                    );

                    statement.executeUpdate();
                }
            }

            // -----------------------------------------------------
            // REMOVE OLD FACULTY PROFILE
            // -----------------------------------------------------

            if ("FACULTY".equals(oldRole)
                    && !"FACULTY".equals(role)) {

                String sql = """
                        DELETE FROM faculty
                        WHERE username = ?
                        """;

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(sql)
                ) {

                    statement.setString(
                            1,
                            oldUsername
                    );

                    statement.executeUpdate();
                }
            }

            // -----------------------------------------------------
            // STUDENT PROFILE
            // -----------------------------------------------------

            if ("STUDENT".equals(role)) {

                String checkSql = """
                        SELECT student_id
                        FROM students
                        WHERE username = ?
                        """;

                boolean exists;

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        checkSql
                                )
                ) {

                    statement.setString(
                            1,
                            oldUsername
                    );

                    try (
                            ResultSet resultSet =
                                    statement.executeQuery()
                    ) {

                        exists =
                                resultSet.next();
                    }
                }

                if (exists) {

                    String updateSql = """
                            UPDATE students
                            SET name = ?,
                                email = ?,
                                department_id = ?,
                                semester_id = ?
                            WHERE username = ?
                            """;

                    try (
                            PreparedStatement statement =
                                    connection.prepareStatement(
                                            updateSql
                                    )
                    ) {

                        statement.setString(
                                1,
                                name
                        );

                        statement.setString(
                                2,
                                email
                        );

                        statement.setInt(
                                3,
                                departmentId
                        );

                        statement.setInt(
                                4,
                                semesterId
                        );

                        statement.setString(
                                5,
                                oldUsername
                        );

                        statement.executeUpdate();
                    }

                } else {

                    String studentCode =
                            generateNextStudentCode(
                                    connection,
                                    getDepartmentCode(
                                            connection,
                                            departmentId
                                    )
                            );

                    String insertSql = """
                            INSERT INTO students
                                (
                                    student_code,
                                    name,
                                    email,
                                    username,
                                    department_id,
                                    semester_id
                                )
                            VALUES (?, ?, ?, ?, ?, ?)
                            """;

                    try (
                            PreparedStatement statement =
                                    connection.prepareStatement(
                                            insertSql
                                    )
                    ) {

                        statement.setString(
                                1,
                                studentCode
                        );

                        statement.setString(
                                2,
                                name
                        );

                        statement.setString(
                                3,
                                email
                        );

                        statement.setString(
                                4,
                                oldUsername
                        );

                        statement.setInt(
                                5,
                                departmentId
                        );

                        statement.setInt(
                                6,
                                semesterId
                        );

                        statement.executeUpdate();
                    }
                }
            }

            // -----------------------------------------------------
            // FACULTY PROFILE
            // -----------------------------------------------------

            else if ("FACULTY".equals(role)) {

                String checkSql = """
                        SELECT faculty_id
                        FROM faculty
                        WHERE username = ?
                        """;

                boolean exists;

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        checkSql
                                )
                ) {

                    statement.setString(
                            1,
                            oldUsername
                    );

                    try (
                            ResultSet resultSet =
                                    statement.executeQuery()
                    ) {

                        exists =
                                resultSet.next();
                    }
                }

                if (exists) {

                    String updateSql = """
                            UPDATE faculty
                            SET name = ?,
                                email = ?
                            WHERE username = ?
                            """;

                    try (
                            PreparedStatement statement =
                                    connection.prepareStatement(
                                            updateSql
                                    )
                    ) {

                        statement.setString(
                                1,
                                name
                        );

                        statement.setString(
                                2,
                                email
                        );

                        statement.setString(
                                3,
                                oldUsername
                        );

                        statement.executeUpdate();
                    }

                } else {

                    long nextFacultyId =
                            getNextAutoIncrementValue(
                                    connection,
                                    "faculty"
                            );

                    String facultyCode =
                            String.format(
                                    "FAC%03d",
                                    nextFacultyId
                            );

                    String insertSql = """
                            INSERT INTO faculty
                                (
                                    faculty_code,
                                    name,
                                    email,
                                    username
                                )
                            VALUES (?, ?, ?, ?)
                            """;

                    try (
                            PreparedStatement statement =
                                    connection.prepareStatement(
                                            insertSql
                                    )
                    ) {

                        statement.setString(
                                1,
                                facultyCode
                        );

                        statement.setString(
                                2,
                                name
                        );

                        statement.setString(
                                3,
                                email
                        );

                        statement.setString(
                                4,
                                oldUsername
                        );

                        statement.executeUpdate();
                    }
                }
            }

            connection.commit();

            return true;

        } catch (SQLIntegrityConstraintViolationException e) {

            if (connection != null) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update this user.\n\n"
                            + "The account may have related records "
                            + "or conflicting information.\n\n"
                            + e.getMessage(),
                    "Update Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;

        } catch (SQLException e) {

            if (connection != null) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update user.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return false;

        } finally {

            closeConnection(
                    connection
            );
        }
    }

    // =============================================================
    // EDIT SELECTED USER
    // =============================================================

    private void editSelectedUser() {

        int selectedRow =
                userTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a user first.",
                    "No User Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow =
                userTable.convertRowIndexToModel(
                        selectedRow
                );

        int userId =
                (int) tableModel.getValueAt(
                        modelRow,
                        0
                );

        UserData user =
                getUserData(userId);

        if (user == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load the selected user.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        showUserDialog(
                user
        );
    }

    // =============================================================
    // GET USER DATA
    // =============================================================

    private UserData getUserData(
            int userId
    ) {

        String sql = """
                SELECT
                    u.user_id,
                    u.username,
                    u.role,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.student_code
                        WHEN u.role = 'FACULTY'
                            THEN f.faculty_code
                        ELSE u.username
                    END AS login_id,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.name
                        WHEN u.role = 'FACULTY'
                            THEN f.name
                        ELSE NULL
                    END AS name,

                    CASE
                        WHEN u.role = 'STUDENT'
                            THEN s.email
                        WHEN u.role = 'FACULTY'
                            THEN f.email
                        ELSE NULL
                    END AS email,

                    s.department_id,
                    s.semester_id,
                    sem.year_id

                FROM users u

                LEFT JOIN students s
                    ON u.username = s.username
                    AND u.role = 'STUDENT'

                LEFT JOIN faculty f
                    ON u.username = f.username
                    AND u.role = 'FACULTY'

                LEFT JOIN semesters sem
                    ON s.semester_id = sem.semester_id

                WHERE u.user_id = ?
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setInt(
                    1,
                    userId
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    Integer departmentId =
                            resultSet.getObject(
                                    "department_id",
                                    Integer.class
                            );

                    Integer semesterId =
                            resultSet.getObject(
                                    "semester_id",
                                    Integer.class
                            );

                    Integer yearId =
                            resultSet.getObject(
                                    "year_id",
                                    Integer.class
                            );

                    return new UserData(
                            resultSet.getInt(
                                    "user_id"
                            ),
                            resultSet.getString(
                                    "username"
                            ),
                            resultSet.getString(
                                    "login_id"
                            ),
                            resultSet.getString(
                                    "role"
                            ),
                            resultSet.getString(
                                    "name"
                            ),
                            resultSet.getString(
                                    "email"
                            ),
                            departmentId,
                            yearId,
                            semesterId
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return null;
    }

    // =============================================================
    // DELETE SELECTED USER
    // =============================================================

    private void deleteSelectedUser() {

        int selectedRow =
                userTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a user first.",
                    "No User Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow =
                userTable.convertRowIndexToModel(
                        selectedRow
                );

        int userId =
                (int) tableModel.getValueAt(
                        modelRow,
                        0
                );

        UserData selectedUser =
                getUserData(userId);

        if (selectedUser == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load the selected user.",
                    "Delete Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        String selectedLoginId =
                selectedUser.loginId;

        String selectedRole =
                selectedUser.role;

        String selectedUsername =
                selectedUser.username;

        // ---------------------------------------------------------
        // PROTECT CURRENT ACCOUNT
        // ---------------------------------------------------------

        if (selectedUsername.equals(
                username
        )) {

            JOptionPane.showMessageDialog(
                    this,
                    "You cannot delete the currently logged-in "
                            + "admin account.",
                    "Delete Not Allowed",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete\n"
                                + "Login ID: "
                                + selectedLoginId
                                + "\nRole: "
                                + selectedRole
                                + "\n\n"
                                + "If this account has academic "
                                + "records, deletion will be blocked.",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (choice !=
                JOptionPane.YES_OPTION) {

            return;
        }

        deleteUser(
                userId,
                selectedUsername,
                selectedRole,
                selectedLoginId
        );
    }

    // =============================================================
    // DELETE USER
    // =============================================================

    private void deleteUser(
            int userId,
            String selectedUsername,
            String role,
            String loginId
    ) {

        Connection connection = null;

        try {

            connection =
                    DBConnection.getConnection();

            connection.setAutoCommit(false);

            // -----------------------------------------------------
            // DELETE STUDENT PROFILE
            // -----------------------------------------------------

            if ("STUDENT".equals(role)) {

                String sql = """
                        DELETE FROM students
                        WHERE username = ?
                        """;

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        sql
                                )
                ) {

                    statement.setString(
                            1,
                            selectedUsername
                    );

                    statement.executeUpdate();
                }
            }

            // -----------------------------------------------------
            // DELETE FACULTY PROFILE
            // -----------------------------------------------------

            else if ("FACULTY".equals(role)) {

                String sql = """
                        DELETE FROM faculty
                        WHERE username = ?
                        """;

                try (
                        PreparedStatement statement =
                                connection.prepareStatement(
                                        sql
                                )
                ) {

                    statement.setString(
                            1,
                            selectedUsername
                    );

                    statement.executeUpdate();
                }
            }

            // -----------------------------------------------------
            // DELETE USER ACCOUNT
            // -----------------------------------------------------

            String deleteUserSql = """
                    DELETE FROM users
                    WHERE user_id = ?
                    """;

            try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    deleteUserSql
                            )
            ) {

                statement.setInt(
                        1,
                        userId
                );

                statement.executeUpdate();
            }

            connection.commit();

            JOptionPane.showMessageDialog(
                    this,
                    "User deleted successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadUsers();

        } catch (SQLIntegrityConstraintViolationException e) {

            if (connection != null) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            String message;

            if ("STUDENT".equals(role)) {

                message =
                        "Student " + loginId
                                + " cannot be deleted.\n\n"
                                + "This student has related academic "
                                + "records such as registrations, "
                                + "attendance, results or seating "
                                + "information.\n\n"
                                + "Deleting the account would break "
                                + "those records, so Examorra has "
                                + "blocked the deletion.";

            } else if ("FACULTY".equals(role)) {

                message =
                        "Faculty " + loginId
                                + " cannot be deleted.\n\n"
                                + "This faculty member has related "
                                + "records such as course assignments "
                                + "or assigned examinations.\n\n"
                                + "Deleting the account would break "
                                + "those records, so Examorra has "
                                + "blocked the deletion.";

            } else {

                message =
                        "This user cannot be deleted because "
                                + "other records depend on this account.";
            }

            JOptionPane.showMessageDialog(
                    this,
                    message,
                    "Delete Not Allowed",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            if (connection != null) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to delete this user.\n\n"
                            + e.getMessage(),
                    "Delete Failed",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            closeConnection(
                    connection
            );
        }
    }

    // =============================================================
    // CLOSE CONNECTION
    // =============================================================

    private void closeConnection(
            Connection connection
    ) {

        if (connection != null) {

            try {

                connection.setAutoCommit(
                        true
                );

                connection.close();

            } catch (SQLException e) {

                e.printStackTrace();
            }
        }
    }

    // =============================================================
    // FORM HELPERS
    // =============================================================

    private JPanel createFormRow(
            String labelText,
            JComponent component
    ) {

        JPanel panel =
                new JPanel(
                        new BorderLayout(
                                12,
                                0
                        )
                );

        panel.setOpaque(false);

        JLabel label =
                new JLabel(labelText);

        label.setPreferredSize(
                new Dimension(
                        145,
                        32
                )
        );

        label.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        label.setForeground(
                TEXT_COLOR
        );

        component.setPreferredSize(
                new Dimension(
                        290,
                        32
                )
        );

        panel.add(
                label,
                BorderLayout.WEST
        );

        panel.add(
                component,
                BorderLayout.CENTER
        );

        return panel;
    }

    private JLabel createSectionTitle(
            String text
    ) {

        JLabel label =
                new JLabel(text);

        label.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        16
                )
        );

        label.setForeground(
                PRIMARY_COLOR
        );

        return label;
    }

    private JButton createPrimaryButton(
            String text
    ) {

        JButton button =
                new JButton(text);

        button.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        button.setForeground(
                Color.WHITE
        );

        button.setBackground(
                PRIMARY_COLOR
        );

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        return button;
    }

    private void showError(
            Component parent,
            String message
    ) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Invalid Information",
                JOptionPane.WARNING_MESSAGE
        );
    }

    // =============================================================
    // DEPARTMENT ITEM
    // =============================================================

    private static class DepartmentItem {

        int id;
        String name;
        String code;

        DepartmentItem(
                int id,
                String name,
                String code
        ) {

            this.id = id;
            this.name = name;
            this.code = code;
        }

        @Override
        public String toString() {

            if (code == null
                    || code.isBlank()) {

                return name;
            }

            return code + " - " + name;
        }
    }

    // =============================================================
    // YEAR ITEM
    // =============================================================

    private static class YearItem {

        int id;
        String name;

        YearItem(
                int id,
                String name
        ) {

            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {

            return name;
        }
    }

    // =============================================================
    // SEMESTER ITEM
    // =============================================================

    private static class SemesterItem {

        int id;
        String name;

        SemesterItem(
                int id,
                String name
        ) {

            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {

            return name;
        }
    }

    // =============================================================
    // USER DATA
    // =============================================================

    private static class UserData {

        int userId;

        /*
         * Internal database username.
         *
         * This is kept hidden from the UI because existing
         * relationships may still depend on it.
         */
        String username;

        /*
         * User-facing ID:
         *
         * Student → 26MCA01
         * Faculty → FAC001
         * Admin/Attendance → existing username
         */
        String loginId;

        String role;
        String name;
        String email;

        Integer departmentId;
        Integer yearId;
        Integer semesterId;

        UserData(
                int userId,
                String username,
                String loginId,
                String role,
                String name,
                String email,
                Integer departmentId,
                Integer yearId,
                Integer semesterId
        ) {

            this.userId = userId;
            this.username = username;
            this.loginId = loginId;
            this.role = role;
            this.name = name;
            this.email = email;
            this.departmentId = departmentId;
            this.yearId = yearId;
            this.semesterId = semesterId;
        }
    }

    // =============================================================
    // MAIN - TESTING
    // =============================================================

    public static void main(
            String[] args
    ) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(
                () -> new AdminManageUsersFrame(
                        "admin1"
                ).setVisible(true)
        );
    }
}