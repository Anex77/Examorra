package com.examoraa.ui;

import com.examoraa.util.DBConnection;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Admin Room Management
 *
 * Manages examination rooms stored in the exam_halls table.
 *
 * Database table:
 * exam_halls
 * --------------------------------
 * hall_id
 * hall_name
 * room_number
 * capacity
 *
 * The UI uses:
 * - Room Number
 * - Floor (derived automatically from room number)
 * - Capacity
 *
 * hall_name is intentionally not used in the UI because the
 * project uses "Room" terminology.
 */
public class AdminRoomManagementFrame extends JFrame {

    private final String username;

    // =============================================================
    // COLORS
    // =============================================================

    private final Color PRIMARY_COLOR = new Color(108, 92, 231);
    private final Color TEXT_COLOR = new Color(35, 35, 50);
    private final Color SECONDARY_TEXT = new Color(110, 110, 125);
    private final Color BACKGROUND_COLOR = new Color(248, 248, 252);
    private final Color CARD_COLOR = Color.WHITE;
    private final Color BORDER_COLOR = new Color(230, 230, 238);
    private final Color DANGER_COLOR = new Color(210, 55, 65);

    // =============================================================
    // UI COMPONENTS
    // =============================================================

    private JTable roomTable;
    private DefaultTableModel tableModel;

    private JTextField roomNumberField;
    private JTextField capacityField;

    private JLabel floorValueLabel;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton clearButton;

    private int selectedHallId = -1;

    // =============================================================
    // CONSTRUCTOR
    // =============================================================

    public AdminRoomManagementFrame(String username) {

        this.username = username;

        setTitle("Examorra - Room Management");
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        buildUI();
        loadRooms();
    }

    // =============================================================
    // BUILD UI
    // =============================================================

    private void buildUI() {

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);

        // =========================================================
        // TOP BAR
        // =========================================================

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        30,
                        18,
                        30
                )
        );

        // ---------------------------------------------------------
        // LEFT SIDE
        // ---------------------------------------------------------

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(
                new BoxLayout(
                        titlePanel,
                        BoxLayout.Y_AXIS
                )
        );
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Room Management");
        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        24
                )
        );
        titleLabel.setForeground(PRIMARY_COLOR);

        JLabel subtitleLabel = new JLabel(
                "Manage examination rooms and their seating capacity"
        );
        subtitleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );
        subtitleLabel.setForeground(SECONDARY_TEXT);

        titlePanel.add(titleLabel);
        titlePanel.add(
                Box.createVerticalStrut(3)
        );
        titlePanel.add(subtitleLabel);

        topBar.add(
                titlePanel,
                BorderLayout.WEST
        );

        // ---------------------------------------------------------
        // RIGHT SIDE
        // ---------------------------------------------------------

        JButton backButton = new JButton("← Back");
        styleSecondaryButton(backButton);

        backButton.addActionListener(
                e -> goBackToSeatingArrangements()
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
        // CENTER
        // =========================================================

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(
                new BorderLayout(
                        20,
                        20
                )
        );
        contentPanel.setBackground(BACKGROUND_COLOR);
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25,
                        30,
                        30,
                        30
                )
        );

        // =========================================================
        // ROOM FORM CARD
        // =========================================================

        JPanel formCard = new JPanel(
                new BorderLayout()
        );

        formCard.setBackground(CARD_COLOR);
        formCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        BorderFactory.createEmptyBorder(
                                20,
                                22,
                                20,
                                22
                        )
                )
        );

        JLabel formTitle = new JLabel(
                "Room Details"
        );

        formTitle.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        formTitle.setForeground(TEXT_COLOR);

        formCard.add(
                formTitle,
                BorderLayout.NORTH
        );

        JPanel formPanel = new JPanel(
                new GridBagLayout()
        );
        formPanel.setOpaque(false);

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.insets = new Insets(
                10,
                5,
                10,
                15
        );

        gbc.anchor = GridBagConstraints.WEST;

        // ---------------------------------------------------------
        // ROOM NUMBER
        // ---------------------------------------------------------

        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel roomNumberLabel =
                new JLabel("Room Number");

        roomNumberLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        roomNumberLabel.setForeground(
                TEXT_COLOR
        );

        formPanel.add(
                roomNumberLabel,
                gbc
        );

        gbc.gridx = 1;

        roomNumberField =
                new JTextField();

        roomNumberField.setPreferredSize(
                new Dimension(
                        180,
                        34
                )
        );

        roomNumberField.setToolTipText(
                "Example: 101"
        );

        formPanel.add(
                roomNumberField,
                gbc
        );

        // ---------------------------------------------------------
        // FLOOR
        // ---------------------------------------------------------

        gbc.gridx = 0;
        gbc.gridy = 1;

        JLabel floorLabel =
                new JLabel("Floor");

        floorLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        floorLabel.setForeground(
                TEXT_COLOR
        );

        formPanel.add(
                floorLabel,
                gbc
        );

        gbc.gridx = 1;

        floorValueLabel =
                new JLabel("—");

        floorValueLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        floorValueLabel.setForeground(
                SECONDARY_TEXT
        );

        formPanel.add(
                floorValueLabel,
                gbc
        );

        // ---------------------------------------------------------
        // CAPACITY
        // ---------------------------------------------------------

        gbc.gridx = 0;
        gbc.gridy = 2;

        JLabel capacityLabel =
                new JLabel("Capacity");

        capacityLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        capacityLabel.setForeground(
                TEXT_COLOR
        );

        formPanel.add(
                capacityLabel,
                gbc
        );

        gbc.gridx = 1;

        capacityField =
                new JTextField();

        capacityField.setPreferredSize(
                new Dimension(
                        180,
                        34
                )
        );

        capacityField.setToolTipText(
                "Example: 30"
        );

        formPanel.add(
                capacityField,
                gbc
        );

        // ---------------------------------------------------------
        // FORM LISTENERS
        // ---------------------------------------------------------

        roomNumberField.getDocument()
                .addDocumentListener(
                        new javax.swing.event.DocumentListener() {

                            @Override
                            public void insertUpdate(
                                    javax.swing.event.DocumentEvent e
                            ) {
                                updateFloorPreview();
                            }

                            @Override
                            public void removeUpdate(
                                    javax.swing.event.DocumentEvent e
                            ) {
                                updateFloorPreview();
                            }

                            @Override
                            public void changedUpdate(
                                    javax.swing.event.DocumentEvent e
                            ) {
                                updateFloorPreview();
                            }
                        }
                );

        formCard.add(
                formPanel,
                BorderLayout.CENTER
        );

        // =========================================================
        // BUTTON PANEL
        // =========================================================

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT,
                                8,
                                0
                        )
                );

        buttonPanel.setOpaque(false);

        addButton =
                new JButton("Add Room");

        updateButton =
                new JButton("Update Room");

        deleteButton =
                new JButton("Delete Room");

        clearButton =
                new JButton("Clear");

        stylePrimaryButton(addButton);
        stylePrimaryButton(updateButton);

        styleDangerButton(deleteButton);
        styleSecondaryButton(clearButton);

        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        formCard.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        // ---------------------------------------------------------
        // BUTTON ACTIONS
        // ---------------------------------------------------------

        addButton.addActionListener(
                e -> addRoom()
        );

        updateButton.addActionListener(
                e -> updateRoom()
        );

        deleteButton.addActionListener(
                e -> deleteRoom()
        );

        clearButton.addActionListener(
                e -> clearForm()
        );

        contentPanel.add(
                formCard,
                BorderLayout.NORTH
        );

        // =========================================================
        // ROOM TABLE CARD
        // =========================================================

        JPanel tableCard =
                new JPanel(
                        new BorderLayout()
                );

        tableCard.setBackground(
                CARD_COLOR
        );

        tableCard.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        BorderFactory.createEmptyBorder(
                                18,
                                18,
                                18,
                                18
                        )
                )
        );

        JLabel tableTitle =
                new JLabel(
                        "Available Rooms"
                );

        tableTitle.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        17
                )
        );

        tableTitle.setForeground(
                TEXT_COLOR
        );

        tableCard.add(
                tableTitle,
                BorderLayout.NORTH
        );

        // ---------------------------------------------------------
        // TABLE
        // ---------------------------------------------------------

        tableModel =
                new DefaultTableModel(
                        new Object[]{
                                "Room Number",
                                "Floor",
                                "Capacity"
                        },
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

        roomTable =
                new JTable(tableModel);

        roomTable.setRowHeight(34);

        roomTable.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        roomTable.getTableHeader()
                .setFont(
                        new Font(
                                "SansSerif",
                                Font.BOLD,
                                12
                        )
                );

        roomTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        roomTable.setAutoCreateRowSorter(true);

        roomTable.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(180);

        roomTable.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(180);

        roomTable.getColumnModel()
                .getColumn(2)
                .setPreferredWidth(150);

        roomTable.getSelectionModel()
                .addListSelectionListener(
                        e -> {

                            if (!e.getValueIsAdjusting()) {
                                loadSelectedRoom();
                            }
                        }
                );

        JScrollPane scrollPane =
                new JScrollPane(
                        roomTable
                );

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        BORDER_COLOR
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

        mainPanel.add(
                contentPanel,
                BorderLayout.CENTER
        );

        setContentPane(mainPanel);
    }

    // =============================================================
    // LOAD ROOMS
    // =============================================================

    private void loadRooms() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT hall_id, room_number, capacity " +
                        "FROM exam_halls " +
                        "ORDER BY room_number";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                String roomNumber =
                        resultSet.getString(
                                "room_number"
                        );

                int capacity =
                        resultSet.getInt(
                                "capacity"
                        );

                tableModel.addRow(
                        new Object[]{
                                roomNumber,
                                getFloorName(roomNumber),
                                capacity
                        }
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load examination rooms.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // ADD ROOM
    // =============================================================

    private void addRoom() {

        String roomNumber =
                roomNumberField
                        .getText()
                        .trim();

        String capacityText =
                capacityField
                        .getText()
                        .trim();

        if (!validateInput(
                roomNumber,
                capacityText
        )) {
            return;
        }

        int capacity;

        try {

            capacity =
                    Integer.parseInt(
                            capacityText
                    );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Capacity must be a valid number.",
                    "Invalid Capacity",
                    JOptionPane.WARNING_MESSAGE
            );

            capacityField.requestFocus();
            return;
        }

        if (capacity <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Capacity must be greater than 0.",
                    "Invalid Capacity",
                    JOptionPane.WARNING_MESSAGE
            );

            capacityField.requestFocus();
            return;
        }

        if (!isValidRoomNumber(roomNumber)) {
            return;
        }

        if (roomExists(roomNumber)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Room " + roomNumber
                            + " already exists.",
                    "Duplicate Room",
                    JOptionPane.WARNING_MESSAGE
            );

            roomNumberField.requestFocus();
            return;
        }

        String sql =
                "INSERT INTO exam_halls " +
                        "(hall_name, room_number, capacity) " +
                        "VALUES (?, ?, ?)";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            /*
             * hall_name is retained for database compatibility.
             * The UI does not expose this field.
             */
            statement.setString(
                    1,
                    "Room " + roomNumber
            );

            statement.setString(
                    2,
                    roomNumber
            );

            statement.setInt(
                    3,
                    capacity
            );

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Room " + roomNumber
                            + " has been added successfully.",
                    "Room Added",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadRooms();

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to add the room.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // UPDATE ROOM
    // =============================================================

    private void updateRoom() {

        if (selectedHallId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a room first.",
                    "No Room Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String roomNumber =
                roomNumberField
                        .getText()
                        .trim();

        String capacityText =
                capacityField
                        .getText()
                        .trim();

        if (!validateInput(
                roomNumber,
                capacityText
        )) {
            return;
        }

        int capacity;

        try {

            capacity =
                    Integer.parseInt(
                            capacityText
                    );

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Capacity must be a valid number.",
                    "Invalid Capacity",
                    JOptionPane.WARNING_MESSAGE
            );

            capacityField.requestFocus();
            return;
        }

        if (capacity <= 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Capacity must be greater than 0.",
                    "Invalid Capacity",
                    JOptionPane.WARNING_MESSAGE
            );

            capacityField.requestFocus();
            return;
        }

        if (!isValidRoomNumber(roomNumber)) {
            return;
        }

        if (roomExistsForDifferentHall(
                roomNumber,
                selectedHallId
        )) {

            JOptionPane.showMessageDialog(
                    this,
                    "Another room already uses room number "
                            + roomNumber
                            + ".",
                    "Duplicate Room",
                    JOptionPane.WARNING_MESSAGE
            );

            roomNumberField.requestFocus();
            return;
        }

        /*
         * Before reducing capacity, make sure the new capacity
         * does not become smaller than existing seating assignments.
         */
        int assignedSeats =
                getAssignedSeatCount(
                        selectedHallId
                );

        if (capacity < assignedSeats) {

            JOptionPane.showMessageDialog(
                    this,
                    "This room currently has "
                            + assignedSeats
                            + " assigned seat(s).\n\n"
                            + "Capacity cannot be reduced below "
                            + assignedSeats
                            + ".",
                    "Capacity Conflict",
                    JOptionPane.WARNING_MESSAGE
            );

            capacityField.requestFocus();
            return;
        }

        String sql =
                "UPDATE exam_halls " +
                        "SET room_number = ?, capacity = ? " +
                        "WHERE hall_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    roomNumber
            );

            statement.setInt(
                    2,
                    capacity
            );

            statement.setInt(
                    3,
                    selectedHallId
            );

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Room details updated successfully.",
                    "Room Updated",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadRooms();

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update the room.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // DELETE ROOM
    // =============================================================

    private void deleteRoom() {

        if (selectedHallId == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a room first.",
                    "No Room Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String roomNumber =
                roomNumberField
                        .getText()
                        .trim();

        int assignedSeats =
                getAssignedSeatCount(
                        selectedHallId
                );

        if (assignedSeats > 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Room " + roomNumber
                            + " cannot be deleted because "
                            + assignedSeats
                            + " seating assignment(s) are using it.\n\n"
                            + "Remove or change those seating assignments first.",
                    "Room In Use",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to delete Room "
                                + roomNumber
                                + "?",
                        "Delete Room",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "DELETE FROM exam_halls " +
                        "WHERE hall_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    selectedHallId
            );

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Room " + roomNumber
                            + " has been deleted.",
                    "Room Deleted",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();
            loadRooms();

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to delete the room.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // =============================================================
    // LOAD SELECTED ROOM
    // =============================================================

    private void loadSelectedRoom() {

        int selectedRow =
                roomTable.getSelectedRow();

        if (selectedRow == -1) {
            return;
        }

        int modelRow =
                roomTable.convertRowIndexToModel(
                        selectedRow
                );

        String roomNumber =
                String.valueOf(
                        tableModel.getValueAt(
                                modelRow,
                                0
                        )
                );

        String capacity =
                String.valueOf(
                        tableModel.getValueAt(
                                modelRow,
                                2
                        )
                );

        int hallId =
                findHallIdByRoomNumber(
                        roomNumber
                );

        if (hallId == -1) {
            return;
        }

        selectedHallId = hallId;

        roomNumberField.setText(
                roomNumber
        );

        capacityField.setText(
                capacity
        );

        updateFloorPreview();

        addButton.setEnabled(false);
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    // =============================================================
    // CLEAR FORM
    // =============================================================

    private void clearForm() {

        selectedHallId = -1;

        roomNumberField.setText("");
        capacityField.setText("");

        floorValueLabel.setText("—");

        roomTable.clearSelection();

        addButton.setEnabled(true);
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        roomNumberField.requestFocus();
    }

    // =============================================================
    // FLOOR PREVIEW
    // =============================================================

    private void updateFloorPreview() {

        String roomNumber =
                roomNumberField
                        .getText()
                        .trim();

        if (roomNumber.isEmpty()) {

            floorValueLabel.setText("—");
            return;
        }

        floorValueLabel.setText(
                getFloorName(roomNumber)
        );
    }

    // =============================================================
    // FLOOR CALCULATION
    // =============================================================

    private String getFloorName(
            String roomNumber
    ) {

        if (roomNumber == null
                || roomNumber.trim().isEmpty()) {

            return "—";
        }

        String cleaned =
                roomNumber.trim();

        /*
         * Standard project rule:
         *
         * 101 -> 1st Floor
         * 201 -> 2nd Floor
         * 301 -> 3rd Floor
         *
         * We use the hundreds digit.
         */
        try {

            int number =
                    Integer.parseInt(
                            cleaned
                    );

            int floor =
                    number / 100;

            if (floor <= 0) {
                return "Ground Floor";
            }

            return getOrdinalFloorName(
                    floor
            );

        } catch (NumberFormatException e) {

            return "Invalid Room";
        }
    }

    // =============================================================
    // ORDINAL FLOOR NAME
    // =============================================================

    private String getOrdinalFloorName(
            int floor
    ) {

        if (floor % 100 >= 11
                && floor % 100 <= 13) {

            return floor + "th Floor";
        }

        switch (floor % 10) {

            case 1:
                return floor + "st Floor";

            case 2:
                return floor + "nd Floor";

            case 3:
                return floor + "rd Floor";

            default:
                return floor + "th Floor";
        }
    }

    // =============================================================
    // INPUT VALIDATION
    // =============================================================

    private boolean validateInput(
            String roomNumber,
            String capacityText
    ) {

        if (roomNumber.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a room number.",
                    "Missing Room Number",
                    JOptionPane.WARNING_MESSAGE
            );

            roomNumberField.requestFocus();
            return false;
        }

        if (capacityText.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter the room capacity.",
                    "Missing Capacity",
                    JOptionPane.WARNING_MESSAGE
            );

            capacityField.requestFocus();
            return false;
        }

        return true;
    }

    // =============================================================
    // ROOM NUMBER VALIDATION
    // =============================================================

    private boolean isValidRoomNumber(
            String roomNumber
    ) {

        /*
         * Room numbers are kept numeric because the project
         * derives the floor from the room number.
         */
        try {

            int number =
                    Integer.parseInt(
                            roomNumber
                    );

            if (number <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Room number must be greater than 0.",
                        "Invalid Room Number",
                        JOptionPane.WARNING_MESSAGE
                );

                roomNumberField.requestFocus();
                return false;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Room number must contain numbers only.\n\n"
                            + "Example: 101",
                    "Invalid Room Number",
                    JOptionPane.WARNING_MESSAGE
            );

            roomNumberField.requestFocus();
            return false;
        }

        return true;
    }

    // =============================================================
    // CHECK ROOM EXISTS
    // =============================================================

    private boolean roomExists(
            String roomNumber
    ) {

        String sql =
                "SELECT hall_id " +
                        "FROM exam_halls " +
                        "WHERE room_number = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    roomNumber
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to check the room.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return true;
        }
    }

    // =============================================================
    // CHECK ROOM EXISTS FOR DIFFERENT HALL
    // =============================================================

    private boolean roomExistsForDifferentHall(
            String roomNumber,
            int hallId
    ) {

        String sql =
                "SELECT hall_id " +
                        "FROM exam_halls " +
                        "WHERE room_number = ? " +
                        "AND hall_id <> ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    roomNumber
            );

            statement.setInt(
                    2,
                    hallId
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                return resultSet.next();
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to check the room.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return true;
        }
    }

    // =============================================================
    // FIND HALL ID BY ROOM NUMBER
    // =============================================================

    private int findHallIdByRoomNumber(
            String roomNumber
    ) {

        String sql =
                "SELECT hall_id " +
                        "FROM exam_halls " +
                        "WHERE room_number = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    roomNumber
            );

            try (
                    ResultSet resultSet =
                            statement.executeQuery()
            ) {

                if (resultSet.next()) {

                    return resultSet.getInt(
                            "hall_id"
                    );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to find the selected room.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        return -1;
    }

    // =============================================================
    // GET ASSIGNED SEAT COUNT
    // =============================================================

    private int getAssignedSeatCount(
            int hallId
    ) {

        /*
         * seating_arrangements currently stores room_number,
         * not hall_id.
         *
         * Therefore we first obtain the room number and then
         * count seating records using that room number.
         */
        String roomNumber = null;

        String roomSql =
                "SELECT room_number " +
                        "FROM exam_halls " +
                        "WHERE hall_id = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement roomStatement =
                        connection.prepareStatement(
                                roomSql
                        )
        ) {

            roomStatement.setInt(
                    1,
                    hallId
            );

            try (
                    ResultSet roomResult =
                            roomStatement.executeQuery()
            ) {

                if (roomResult.next()) {

                    roomNumber =
                            roomResult.getString(
                                    "room_number"
                            );
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            return 0;
        }

        if (roomNumber == null) {
            return 0;
        }

        String countSql =
                "SELECT COUNT(*) AS assigned_count " +
                        "FROM seating_arrangements " +
                        "WHERE room_number = ?";

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement countStatement =
                        connection.prepareStatement(
                                countSql
                        )
        ) {

            countStatement.setString(
                    1,
                    roomNumber
            );

            try (
                    ResultSet resultSet =
                            countStatement.executeQuery()
            ) {

                if (resultSet.next()) {

                    return resultSet.getInt(
                            "assigned_count"
                    );
                }
            }

        } catch (SQLException e) {

            /*
             * If the seating table is not yet populated,
             * room management should still work.
             */
            e.printStackTrace();
        }

        return 0;
    }

    // =============================================================
    // BACK TO SEATING ARRANGEMENTS
    // =============================================================

    private void goBackToSeatingArrangements() {

        new AdminGenerateSeatingFrame(
                username
        ).setVisible(true);

        dispose();
    }

    // =============================================================
    // BUTTON STYLING
    // =============================================================

    private void stylePrimaryButton(
            JButton button
    ) {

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
    }

    private void styleSecondaryButton(
            JButton button
    ) {

        button.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        button.setForeground(
                TEXT_COLOR
        );

        button.setBackground(
                Color.WHITE
        );

        button.setFocusPainted(false);

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    private void styleDangerButton(
            JButton button
    ) {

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
                DANGER_COLOR
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    // =============================================================
    // MAIN - TESTING
    // =============================================================

    public static void main(
            String[] args
    ) {

        FlatLightLaf.setup();

        SwingUtilities.invokeLater(
                () -> new AdminRoomManagementFrame(
                        "admin1"
                ).setVisible(true)
        );
    }
}