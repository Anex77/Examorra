package com.examoraa.ui;

import com.examoraa.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminManageCoursesFrame extends JFrame {

    private final String username;

    private final Color PRIMARY_COLOR = new Color(108, 92, 231);
    private final Color TEXT_COLOR = new Color(35, 35, 50);
    private final Color SECONDARY_TEXT = new Color(110, 110, 125);
    private final Color BACKGROUND_COLOR = new Color(248, 248, 252);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color BORDER_COLOR = new Color(230, 230, 238);

    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    public AdminManageCoursesFrame(String username) {
        this.username = username;

        setTitle("Examorra - Manage Courses");
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        buildUI();
        loadCourses();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 30));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Manage Courses");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);

        JLabel subtitleLabel = new JLabel("Add, edit, search and manage courses.");
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLabel.setForeground(SECONDARY_TEXT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(subtitleLabel);

        topBar.add(titlePanel, BorderLayout.WEST);

        JButton backButton = createSecondaryButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            new AdminDashboard(username).setVisible(true);
            dispose();
        });
        topBar.add(backButton, BorderLayout.EAST);

        mainPanel.add(topBar, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new BorderLayout(0, 18));
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(new EmptyBorder(25, 35, 30, 35));

        JPanel toolbar = new JPanel(new BorderLayout(15, 0));
        toolbar.setOpaque(false);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setOpaque(false);

        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        searchLabel.setForeground(TEXT_COLOR);

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(320, 38));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setToolTipText("Search by course ID, code, name, department, year or semester");
        searchField.addActionListener(e -> searchCourses());

        JButton searchButton = createPrimaryButton("Search");
        searchButton.addActionListener(e -> searchCourses());

        JButton clearButton = createSecondaryButton("Clear");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadCourses();
        });

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(searchButton);
        searchButtons.add(clearButton);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        toolbar.add(searchPanel, BorderLayout.WEST);

        JButton addButton = createPrimaryButton("+ Add Course");
        addButton.addActionListener(e -> showCourseDialog(null));
        toolbar.add(addButton, BorderLayout.EAST);

        contentPanel.add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{
                        "Course ID",
                        "Course Code",
                        "Course Name",
                        "Department",
                        "Year",
                        "Semester"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(34);
        courseTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        courseTable.setForeground(TEXT_COLOR);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.setAutoCreateRowSorter(true);
        courseTable.setShowGrid(false);
        courseTable.setIntercellSpacing(new Dimension(0, 0));

        courseTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        courseTable.getTableHeader().setPreferredSize(new Dimension(0, 38));
        courseTable.getTableHeader().setReorderingAllowed(false);

        courseTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        courseTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        courseTable.getColumnModel().getColumn(2).setPreferredWidth(300);
        courseTable.getColumnModel().getColumn(3).setPreferredWidth(180);
        courseTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        courseTable.getColumnModel().getColumn(5).setPreferredWidth(120);

        JScrollPane scrollPane = new JScrollPane(courseTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        contentPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottomPanel.setOpaque(false);

        JButton editButton = createPrimaryButton("Edit Selected");
        editButton.addActionListener(e -> editSelectedCourse());

        JButton deleteButton = createDangerButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedCourse());

        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);

        contentPanel.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(contentPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private void loadCourses() {
        tableModel.setRowCount(0);

        String sql = """
                SELECT
                    c.course_id,
                    c.course_code,
                    c.course_name,
                    d.department_name,
                    y.year_name,
                    s.semester_name
                FROM courses c
                JOIN departments d
                    ON c.department_id = d.department_id
                JOIN semesters s
                    ON c.semester_id = s.semester_id
                JOIN years y
                    ON s.year_id = y.year_id
                ORDER BY c.course_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                addCourseRow(resultSet);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to load courses.", e);
        }
    }

    private void searchCourses() {
        String searchText = searchField.getText().trim();

        if (searchText.isEmpty()) {
            loadCourses();
            return;
        }

        tableModel.setRowCount(0);

        String sql = """
                SELECT
                    c.course_id,
                    c.course_code,
                    c.course_name,
                    d.department_name,
                    y.year_name,
                    s.semester_name
                FROM courses c
                JOIN departments d
                    ON c.department_id = d.department_id
                JOIN semesters s
                    ON c.semester_id = s.semester_id
                JOIN years y
                    ON s.year_id = y.year_id
                WHERE
                    CAST(c.course_id AS CHAR) LIKE ?
                    OR c.course_code LIKE ?
                    OR c.course_name LIKE ?
                    OR d.department_name LIKE ?
                    OR y.year_name LIKE ?
                    OR s.semester_name LIKE ?
                ORDER BY c.course_id
                """;

        String value = "%" + searchText + "%";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 1; i <= 6; i++) {
                statement.setString(i, value);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    addCourseRow(resultSet);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to search courses.", e);
        }
    }

    private void addCourseRow(ResultSet resultSet) throws SQLException {
        tableModel.addRow(new Object[]{
                resultSet.getInt("course_id"),
                resultSet.getString("course_code"),
                resultSet.getString("course_name"),
                resultSet.getString("department_name"),
                resultSet.getString("year_name"),
                resultSet.getString("semester_name")
        });
    }

    private void showCourseDialog(Integer courseId) {
        boolean editing = courseId != null;
        CourseData existingCourse = editing ? getCourseData(courseId) : null;

        if (editing && existingCourse == null) {
            return;
        }

        JDialog dialog = new JDialog(
                this,
                editing ? "Edit Course" : "Add Course",
                true
        );
        dialog.setSize(540, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(25, 30, 20, 30));
        mainPanel.setBackground(Color.WHITE);

        JLabel heading = new JLabel(editing ? "Edit Course" : "Add New Course");
        heading.setFont(new Font("SansSerif", Font.BOLD, 21));
        heading.setForeground(TEXT_COLOR);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(heading);
        mainPanel.add(Box.createVerticalStrut(22));

        JTextField codeField = new JTextField();
        JTextField nameField = new JTextField();

        JComboBox<DepartmentItem> departmentCombo = new JComboBox<>();
        JComboBox<YearItem> yearCombo = new JComboBox<>();
        JComboBox<SemesterItem> semesterCombo = new JComboBox<>();

        loadDepartments(departmentCombo);
        loadYears(yearCombo);

        if (existingCourse != null) {
            selectDepartment(departmentCombo, existingCourse.departmentId);
            selectYear(yearCombo, existingCourse.yearId);
            loadSemesters(semesterCombo, existingCourse.yearId);
            selectSemester(semesterCombo, existingCourse.semesterId);

            codeField.setText(existingCourse.courseCode);
            nameField.setText(existingCourse.courseName);
        }

        yearCombo.addActionListener(e -> {
            YearItem selectedYear = (YearItem) yearCombo.getSelectedItem();
            if (selectedYear != null) {
                loadSemesters(semesterCombo, selectedYear.id);
            } else {
                semesterCombo.removeAllItems();
            }
        });

        if (existingCourse == null && yearCombo.getSelectedItem() != null) {
            YearItem selectedYear = (YearItem) yearCombo.getSelectedItem();
            loadSemesters(semesterCombo, selectedYear.id);
        }

        addField(mainPanel, "Course Code", codeField);
        addField(mainPanel, "Course Name", nameField);
        addField(mainPanel, "Department", departmentCombo);
        addField(mainPanel, "Year", yearCombo);
        addField(mainPanel, "Semester", semesterCombo);

        JLabel note = new JLabel(
                "Year is derived from the selected semester and is not stored separately in courses."
        );
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setForeground(SECONDARY_TEXT);
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(Box.createVerticalStrut(3));
        mainPanel.add(note);
        mainPanel.add(Box.createVerticalStrut(20));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFocusPainted(false);
        cancelButton.addActionListener(e -> dialog.dispose());

        JButton saveButton = createPrimaryButton(editing ? "Save Changes" : "Add Course");
        saveButton.addActionListener(e -> {
            String courseCode = codeField.getText().trim();
            String courseName = nameField.getText().trim();
            DepartmentItem department = (DepartmentItem) departmentCombo.getSelectedItem();
            YearItem year = (YearItem) yearCombo.getSelectedItem();
            SemesterItem semester = (SemesterItem) semesterCombo.getSelectedItem();

            if (courseCode.isEmpty()) {
                showError(dialog, "Course code is required.");
                return;
            }

            if (courseName.isEmpty()) {
                showError(dialog, "Course name is required.");
                return;
            }

            if (department == null) {
                showError(dialog, "Please select a department.");
                return;
            }

            if (year == null) {
                showError(dialog, "Please select a year.");
                return;
            }

            if (semester == null) {
                showError(dialog, "Please select a semester.");
                return;
            }

            if (!isSemesterBelongsToYear(semester.id, year.id)) {
                showError(dialog, "The selected semester does not belong to the selected year.");
                return;
            }

            boolean success;

            if (editing) {
                success = updateCourse(
                        existingCourse.courseId,
                        courseCode,
                        courseName,
                        department.id,
                        semester.id
                );
            } else {
                success = addCourse(
                        courseCode,
                        courseName,
                        department.id,
                        semester.id
                );
            }

            if (success) {
                JOptionPane.showMessageDialog(
                        dialog,
                        editing ? "Course updated successfully." : "Course added successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                dialog.dispose();
                loadCourses();
            }
        });

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        mainPanel.add(buttonPanel);

        dialog.setContentPane(mainPanel);
        dialog.setVisible(true);
    }

    private CourseData getCourseData(int courseId) {
        String sql = """
                SELECT
                    c.course_id,
                    c.course_code,
                    c.course_name,
                    c.department_id,
                    c.semester_id,
                    s.year_id
                FROM courses c
                JOIN semesters s
                    ON c.semester_id = s.semester_id
                WHERE c.course_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new CourseData(
                            resultSet.getInt("course_id"),
                            resultSet.getString("course_code"),
                            resultSet.getString("course_name"),
                            resultSet.getInt("department_id"),
                            resultSet.getInt("semester_id"),
                            resultSet.getInt("year_id")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to load course details.", e);
        }

        return null;
    }

    private boolean addCourse(
            String courseCode,
            String courseName,
            int departmentId,
            int semesterId
    ) {
        if (courseCodeExists(courseCode, null)) {
            JOptionPane.showMessageDialog(
                    this,
                    "A course with this course code already exists.",
                    "Duplicate Course Code",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        String sql = """
                INSERT INTO courses
                    (course_code, course_name, department_id, semester_id)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, courseCode);
            statement.setString(2, courseName);
            statement.setInt(3, departmentId);
            statement.setInt(4, semesterId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to add course.", e);
            return false;
        }
    }

    private boolean updateCourse(
            int courseId,
            String courseCode,
            String courseName,
            int departmentId,
            int semesterId
    ) {
        if (courseCodeExists(courseCode, courseId)) {
            JOptionPane.showMessageDialog(
                    this,
                    "A different course already uses this course code.",
                    "Duplicate Course Code",
                    JOptionPane.WARNING_MESSAGE
            );
            return false;
        }

        String sql = """
                UPDATE courses
                SET course_code = ?,
                    course_name = ?,
                    department_id = ?,
                    semester_id = ?
                WHERE course_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, courseCode);
            statement.setString(2, courseName);
            statement.setInt(3, departmentId);
            statement.setInt(4, semesterId);
            statement.setInt(5, courseId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to update course.", e);
            return false;
        }
    }

    private boolean courseCodeExists(String courseCode, Integer excludedCourseId) {
        String sql;

        if (excludedCourseId == null) {
            sql = "SELECT course_id FROM courses WHERE LOWER(course_code) = LOWER(?)";
        } else {
            sql = "SELECT course_id FROM courses WHERE LOWER(course_code) = LOWER(?) AND course_id <> ?";
        }

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, courseCode);

            if (excludedCourseId != null) {
                statement.setInt(2, excludedCourseId);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to validate course code.", e);
            return true;
        }
    }

    private void editSelectedCourse() {
        int selectedRow = courseTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a course to edit.",
                    "No Course Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = courseTable.convertRowIndexToModel(selectedRow);
        int courseId = (Integer) tableModel.getValueAt(modelRow, 0);
        showCourseDialog(courseId);
    }

    private void deleteSelectedCourse() {
        int selectedRow = courseTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a course to delete.",
                    "No Course Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = courseTable.convertRowIndexToModel(selectedRow);
        int courseId = (Integer) tableModel.getValueAt(modelRow, 0);
        String courseCode = String.valueOf(tableModel.getValueAt(modelRow, 1));
        String courseName = String.valueOf(tableModel.getValueAt(modelRow, 2));

        if (hasCourseDependencies(courseId)) {
            JOptionPane.showMessageDialog(
                    this,
                    "This course cannot be deleted because it is already used by other examination records.\n\n"
                            + "Create/edit the related records first or keep the course in the system.",
                    "Course In Use",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete this course?\n\n"
                        + courseCode + " - " + courseName,
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM courses WHERE course_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);

            if (statement.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Course deleted successfully.",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
                loadCourses();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError(
                    "Unable to delete course. It may still be referenced by another table.",
                    e
            );
        }
    }

    private boolean hasCourseDependencies(int courseId) {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM exams WHERE course_id = ?) AS exam_count,
                    (SELECT COUNT(*) FROM faculty_course_assignments WHERE course_id = ?) AS assignment_count,
                    (SELECT COUNT(*) FROM attendance WHERE course_id = ?) AS attendance_count
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);
            statement.setInt(2, courseId);
            statement.setInt(3, courseId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("exam_count") > 0
                            || resultSet.getInt("assignment_count") > 0
                            || resultSet.getInt("attendance_count") > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to check whether the course is in use.", e);
            return true;
        }

        return false;
    }

    private void loadDepartments(JComboBox<DepartmentItem> comboBox) {
        comboBox.removeAllItems();

        String sql = """
                SELECT department_id, department_name, department_code
                FROM departments
                ORDER BY department_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                comboBox.addItem(new DepartmentItem(
                        resultSet.getInt("department_id"),
                        resultSet.getString("department_name"),
                        resultSet.getString("department_code")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to load departments.", e);
        }
    }

    private void loadYears(JComboBox<YearItem> comboBox) {
        comboBox.removeAllItems();

        String sql = """
                SELECT year_id, year_name
                FROM years
                ORDER BY year_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                comboBox.addItem(new YearItem(
                        resultSet.getInt("year_id"),
                        resultSet.getString("year_name")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to load years.", e);
        }
    }

    private void loadSemesters(JComboBox<SemesterItem> comboBox, int yearId) {
        comboBox.removeAllItems();

        String sql = """
                SELECT semester_id, semester_name
                FROM semesters
                WHERE year_id = ?
                ORDER BY semester_id
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, yearId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    comboBox.addItem(new SemesterItem(
                            resultSet.getInt("semester_id"),
                            resultSet.getString("semester_name")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to load semesters.", e);
        }
    }

    private boolean isSemesterBelongsToYear(int semesterId, int yearId) {
        String sql = """
                SELECT semester_id
                FROM semesters
                WHERE semester_id = ?
                AND year_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, semesterId);
            statement.setInt(2, yearId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showDatabaseError("Unable to validate semester and year.", e);
            return false;
        }
    }

    private void selectDepartment(JComboBox<DepartmentItem> comboBox, int departmentId) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            DepartmentItem item = comboBox.getItemAt(i);
            if (item.id == departmentId) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectYear(JComboBox<YearItem> comboBox, int yearId) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            YearItem item = comboBox.getItemAt(i);
            if (item.id == yearId) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void selectSemester(JComboBox<SemesterItem> comboBox, int semesterId) {
        for (int i = 0; i < comboBox.getItemCount(); i++) {
            SemesterItem item = comboBox.getItemAt(i);
            if (item.id == semesterId) {
                comboBox.setSelectedIndex(i);
                return;
            }
        }
    }

    private void addField(JPanel panel, String labelText, JComponent component) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(115, 32));
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_COLOR);

        if (component instanceof JTextField textField) {
            textField.setPreferredSize(new Dimension(0, 34));
            textField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        } else if (component instanceof JComboBox<?>) {
            component.setPreferredSize(new Dimension(0, 34));
            component.setFont(new Font("SansSerif", Font.PLAIN, 13));
        }

        row.add(label, BorderLayout.WEST);
        row.add(component, BorderLayout.CENTER);
        panel.add(row);
        panel.add(Box.createVerticalStrut(12));
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(125, 36));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(TEXT_COLOR);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(145, 36));
        return button;
    }

    private JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(220, 70, 70));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(135, 36));
        return button;
    }

    private void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                "Validation Error",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showDatabaseError(String message, SQLException e) {
        JOptionPane.showMessageDialog(
                this,
                message + "\n\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private static class CourseData {
        private final int courseId;
        private final String courseCode;
        private final String courseName;
        private final int departmentId;
        private final int semesterId;
        private final int yearId;

        private CourseData(
                int courseId,
                String courseCode,
                String courseName,
                int departmentId,
                int semesterId,
                int yearId
        ) {
            this.courseId = courseId;
            this.courseCode = courseCode;
            this.courseName = courseName;
            this.departmentId = departmentId;
            this.semesterId = semesterId;
            this.yearId = yearId;
        }
    }

    private static class DepartmentItem {
        private final int id;
        private final String name;
        private final String code;

        private DepartmentItem(int id, String name, String code) {
            this.id = id;
            this.name = name;
            this.code = code;
        }

        @Override
        public String toString() {
            if (code == null || code.isBlank()) {
                return name;
            }
            return code + " - " + name;
        }
    }

    private static class YearItem {
        private final int id;
        private final String name;

        private YearItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static class SemesterItem {
        private final int id;
        private final String name;

        private SemesterItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new AdminManageCoursesFrame("admin1").setVisible(true)
        );
    }
}
