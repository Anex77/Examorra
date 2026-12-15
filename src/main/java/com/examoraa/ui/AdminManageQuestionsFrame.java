package com.examoraa.ui;

import com.examoraa.util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminManageQuestionsFrame extends JFrame {

    private final String username;
    private final int examId;
    private final String examName;
    private final int totalMarks;

    private static final int MARKS_PER_QUESTION = 2;

    private final Color PRIMARY_COLOR =
            new Color(108, 92, 231);

    private final Color TEXT_COLOR =
            new Color(35, 35, 50);

    private final Color SECONDARY_TEXT =
            new Color(110, 110, 125);

    private final Color BACKGROUND_COLOR =
            new Color(248, 248, 252);

    private final Color BORDER_COLOR =
            new Color(230, 230, 238);

    private JPanel questionsPanel;

    private JLabel questionCountLabel;
    private JLabel marksLabel;

    public AdminManageQuestionsFrame(
            String username,
            int examId,
            String examName,
            int totalMarks
    ) {

        this.username = username;
        this.examId = examId;
        this.examName = examName;
        this.totalMarks = totalMarks;

        setTitle(
                "Examorra - Manage Questions"
        );

        setSize(1200, 760);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setResizable(false);

        buildUI();

        loadQuestions();
    }

    private void buildUI() {

        JPanel mainPanel =
                new JPanel(
                        new BorderLayout()
                );

        mainPanel.setBackground(
                BACKGROUND_COLOR
        );

        /*
         * -----------------------------------------------------
         * TOP BAR
         * -----------------------------------------------------
         */

        JPanel topBar =
                new JPanel(
                        new BorderLayout()
                );

        topBar.setBackground(
                Color.WHITE
        );

        topBar.setBorder(
                BorderFactory.createEmptyBorder(
                        18,
                        25,
                        18,
                        25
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
                new JLabel(
                        "Manage Questions"
                );

        titleLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        24
                )
        );

        titleLabel.setForeground(
                TEXT_COLOR
        );

        JLabel examLabel =
                new JLabel(
                        examName
                );

        examLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        examLabel.setForeground(
                SECONDARY_TEXT
        );

        titlePanel.add(titleLabel);

        titlePanel.add(
                Box.createVerticalStrut(4)
        );

        titlePanel.add(examLabel);

        topBar.add(
                titlePanel,
                BorderLayout.WEST
        );

        JButton backButton =
                new JButton(
                        "← Manage Exams"
                );

        styleSecondaryButton(
                backButton
        );

        backButton.addActionListener(
                e -> goBack()
        );

        topBar.add(
                backButton,
                BorderLayout.EAST
        );

        mainPanel.add(
                topBar,
                BorderLayout.NORTH
        );

        /*
         * -----------------------------------------------------
         * CONTENT
         * -----------------------------------------------------
         */

        JPanel content =
                new JPanel(
                        new BorderLayout(
                                0,
                                15
                        )
                );

        content.setBackground(
                BACKGROUND_COLOR
        );

        content.setBorder(
                new EmptyBorder(
                        22,
                        25,
                        25,
                        25
                )
        );

        /*
         * -----------------------------------------------------
         * INFORMATION BAR
         * -----------------------------------------------------
         */

        JPanel informationPanel =
                new JPanel(
                        new BorderLayout()
                );

        informationPanel.setBackground(
                Color.WHITE
        );

        informationPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                14,
                                18,
                                14,
                                18
                        )
                )
        );

        JPanel infoLeft =
                new JPanel();

        infoLeft.setLayout(
                new BoxLayout(
                        infoLeft,
                        BoxLayout.Y_AXIS
                )
        );

        infoLeft.setOpaque(false);

        questionCountLabel =
                new JLabel();

        questionCountLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        13
                )
        );

        questionCountLabel.setForeground(
                TEXT_COLOR
        );

        marksLabel =
                new JLabel(
                        "Each question: "
                                + MARKS_PER_QUESTION
                                + " marks"
                );

        marksLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        marksLabel.setForeground(
                SECONDARY_TEXT
        );

        infoLeft.add(
                questionCountLabel
        );

        infoLeft.add(
                Box.createVerticalStrut(4)
        );

        infoLeft.add(
                marksLabel
        );

        informationPanel.add(
                infoLeft,
                BorderLayout.WEST
        );

        JButton addQuestionButton =
                createPrimaryButton(
                        "+ Add Question"
                );

        addQuestionButton.addActionListener(
                e -> showQuestionDialog(
                        null
                )
        );

        informationPanel.add(
                addQuestionButton,
                BorderLayout.EAST
        );

        content.add(
                informationPanel,
                BorderLayout.NORTH
        );

        /*
         * -----------------------------------------------------
         * QUESTIONS PANEL
         * -----------------------------------------------------
         */

        questionsPanel =
                new JPanel();

        questionsPanel.setLayout(
                new BoxLayout(
                        questionsPanel,
                        BoxLayout.Y_AXIS
                )
        );

        questionsPanel.setBackground(
                BACKGROUND_COLOR
        );

        JScrollPane scrollPane =
                new JScrollPane(
                        questionsPanel
                );

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        BORDER_COLOR
                )
        );

        scrollPane.getVerticalScrollBar()
                .setUnitIncrement(16);

        content.add(
                scrollPane,
                BorderLayout.CENTER
        );

        mainPanel.add(
                content,
                BorderLayout.CENTER
        );

        setContentPane(
                mainPanel
        );
    }

    /*
     * ---------------------------------------------------------
     * LOAD QUESTIONS
     * ---------------------------------------------------------
     */

    private void loadQuestions() {

        questionsPanel.removeAll();

        List<QuestionData> questions =
                getQuestions();

        int requiredQuestions =
                getRequiredQuestionCount();

        questionCountLabel.setText(
                "Questions: "
                        + questions.size()
                        + " / "
                        + requiredQuestions
        );

        if (questions.isEmpty()) {

            JPanel emptyPanel =
                    new JPanel();

            emptyPanel.setLayout(
                    new BoxLayout(
                            emptyPanel,
                            BoxLayout.Y_AXIS
                    )
            );

            emptyPanel.setBackground(
                    Color.WHITE
            );

            emptyPanel.setBorder(
                    new EmptyBorder(
                            50,
                            30,
                            50,
                            30
                    )
            );

            JLabel emptyTitle =
                    new JLabel(
                            "No questions added yet."
                    );

            emptyTitle.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            16
                    )
            );

            emptyTitle.setForeground(
                    TEXT_COLOR
            );

            emptyTitle.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            JLabel emptyDescription =
                    new JLabel(
                            "Click '+ Add Question' to create the first question."
                    );

            emptyDescription.setFont(
                    new Font(
                            "SansSerif",
                            Font.PLAIN,
                            12
                    )
            );

            emptyDescription.setForeground(
                    SECONDARY_TEXT
            );

            emptyDescription.setAlignmentX(
                    Component.CENTER_ALIGNMENT
            );

            emptyPanel.add(
                    emptyTitle
            );

            emptyPanel.add(
                    Box.createVerticalStrut(8)
            );

            emptyPanel.add(
                    emptyDescription
            );

            questionsPanel.add(
                    emptyPanel
            );

        } else {

            int number = 1;

            for (QuestionData question : questions) {

                JPanel questionCard =
                        createQuestionCard(
                                question,
                                number
                        );

                questionCard.setAlignmentX(
                        Component.LEFT_ALIGNMENT
                );

                questionsPanel.add(
                        questionCard
                );

                questionsPanel.add(
                        Box.createVerticalStrut(12)
                );

                number++;
            }
        }

        questionsPanel.revalidate();
        questionsPanel.repaint();
    }

    /*
     * ---------------------------------------------------------
     * QUESTION CARD
     * ---------------------------------------------------------
     */

    private JPanel createQuestionCard(
            QuestionData question,
            int questionNumber
    ) {

        JPanel card =
                new JPanel();

        card.setLayout(
                new BorderLayout(
                        15,
                        0
                )
        );

        card.setBackground(
                Color.WHITE
        );

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                BORDER_COLOR
                        ),
                        new EmptyBorder(
                                16,
                                18,
                                16,
                                18
                        )
                )
        );

        JPanel left =
                new JPanel();

        left.setLayout(
                new BoxLayout(
                        left,
                        BoxLayout.Y_AXIS
                )
        );

        left.setOpaque(false);

        JLabel questionNumberLabel =
                new JLabel(
                        "Question "
                                + questionNumber
                                + "   •   "
                                + MARKS_PER_QUESTION
                                + " marks"
                );

        questionNumberLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.BOLD,
                        12
                )
        );

        questionNumberLabel.setForeground(
                PRIMARY_COLOR
        );

        JLabel questionTextLabel =
                new JLabel(
                        "<html>"
                                + formatHtml(
                                question.questionText
                        )
                                + "</html>"
                );

        questionTextLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        questionTextLabel.setForeground(
                TEXT_COLOR
        );

        questionTextLabel.setBorder(
                new EmptyBorder(
                        8,
                        0,
                        10,
                        0
                )
        );

        left.add(
                questionNumberLabel
        );

        left.add(
                questionTextLabel
        );

        addOptionLabel(
                left,
                "A",
                question.optionA,
                question.correctOption
        );

        addOptionLabel(
                left,
                "B",
                question.optionB,
                question.correctOption
        );

        addOptionLabel(
                left,
                "C",
                question.optionC,
                question.correctOption
        );

        addOptionLabel(
                left,
                "D",
                question.optionD,
                question.correctOption
        );

        card.add(
                left,
                BorderLayout.CENTER
        );

        JPanel actions =
                new JPanel();

        actions.setLayout(
                new BoxLayout(
                        actions,
                        BoxLayout.Y_AXIS
                )
        );

        actions.setOpaque(false);

        JButton editButton =
                new JButton("Edit");

        JButton deleteButton =
                new JButton("Delete");

        styleSecondaryButton(
                editButton
        );

        styleDangerButton(
                deleteButton
        );

        editButton.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        deleteButton.setAlignmentX(
                Component.CENTER_ALIGNMENT
        );

        editButton.addActionListener(
                e -> showQuestionDialog(
                        question
                )
        );

        deleteButton.addActionListener(
                e -> deleteQuestion(
                        question
                )
        );

        actions.add(
                editButton
        );

        actions.add(
                Box.createVerticalStrut(8)
        );

        actions.add(
                deleteButton
        );

        card.add(
                actions,
                BorderLayout.EAST
        );

        return card;
    }

    private void addOptionLabel(
            JPanel panel,
            String option,
            String text,
            String correctOption
    ) {

        boolean correct =
                option.equalsIgnoreCase(
                        correctOption
                );

        String correctText =
                correct
                        ? "  ✓ Correct"
                        : "";

        JLabel label =
                new JLabel(
                        "<html><b>"
                                + option
                                + ".</b> "
                                + formatHtml(text)
                                + "<font color='#6C5CE7'>"
                                + correctText
                                + "</font></html>"
                );

        label.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        12
                )
        );

        label.setForeground(
                TEXT_COLOR
        );

        label.setBorder(
                new EmptyBorder(
                        3,
                        5,
                        3,
                        0
                )
        );

        panel.add(
                label
        );
    }

    private String formatHtml(
            String text
    ) {

        if (text == null) {
            return "";
        }

        return escapeHtml(
                text
        ).replace(
                "\n",
                "<br>"
        );
    }

    private String escapeHtml(
            String text
    ) {

        return text
                .replace(
                        "&",
                        "&amp;"
                )
                .replace(
                        "<",
                        "&lt;"
                )
                .replace(
                        ">",
                        "&gt;"
                )
                .replace(
                        "\"",
                        "&quot;"
                );
    }

    /*
     * ---------------------------------------------------------
     * ADD / EDIT QUESTION
     * ---------------------------------------------------------
     */

    private void showQuestionDialog(
            QuestionData existing
    ) {

        boolean editing =
                existing != null;

        int currentQuestionCount =
                getQuestions().size();

        int requiredQuestionCount =
                getRequiredQuestionCount();

        if (!editing
                && currentQuestionCount
                >= requiredQuestionCount) {

            showError(
                    this,
                    "You have already added all "
                            + requiredQuestionCount
                            + " questions required for this exam."
            );

            return;
        }

        JDialog dialog =
                new JDialog(
                        this,
                        editing
                                ? "Edit Question"
                                : "Add Question",
                        true
                );

        dialog.setSize(
                650,
                620
        );

        dialog.setLocationRelativeTo(
                this
        );

        dialog.setResizable(
                false
        );

        JPanel main =
                new JPanel();

        main.setLayout(
                new BoxLayout(
                        main,
                        BoxLayout.Y_AXIS
                )
        );

        main.setBackground(
                Color.WHITE
        );

        main.setBorder(
                new EmptyBorder(
                        22,
                        28,
                        20,
                        28
                )
        );

        JTextArea questionField =
                new JTextArea(
                        existing == null
                                ? ""
                                : existing.questionText
                );

        JTextField optionAField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.optionA
                );

        JTextField optionBField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.optionB
                );

        JTextField optionCField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.optionC
                );

        JTextField optionDField =
                new JTextField(
                        existing == null
                                ? ""
                                : existing.optionD
                );

        JComboBox<String> correctOptionCombo =
                new JComboBox<>(
                        new String[]{
                                "A",
                                "B",
                                "C",
                                "D"
                        }
                );

        if (existing != null) {

            correctOptionCombo.setSelectedItem(
                    existing.correctOption
            );
        }

        /*
         * Question text area
         */

        JLabel questionLabel =
                new JLabel(
                        "Question"
                );

        styleFieldLabel(
                questionLabel
        );

        questionField.setFont(
                new Font(
                        "SansSerif",
                        Font.PLAIN,
                        13
                )
        );

        questionField.setLineWrap(
                true
        );

        questionField.setWrapStyleWord(
                true
        );

        JScrollPane questionScroll =
                new JScrollPane(
                        questionField
                );

        questionScroll.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        questionScroll.setPreferredSize(
                new Dimension(
                        580,
                        100
                )
        );

        questionScroll.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        100
                )
        );

        main.add(
                questionLabel
        );

        main.add(
                Box.createVerticalStrut(5)
        );

        main.add(
                questionScroll
        );

        main.add(
                Box.createVerticalStrut(12)
        );

        addField(
                main,
                "Option A",
                optionAField
        );

        addField(
                main,
                "Option B",
                optionBField
        );

        addField(
                main,
                "Option C",
                optionCField
        );

        addField(
                main,
                "Option D",
                optionDField
        );

        addField(
                main,
                "Correct Answer",
                correctOptionCombo
        );

        JLabel marksLabel =
                new JLabel(
                        "This question carries "
                                + MARKS_PER_QUESTION
                                + " marks."
                );

        marksLabel.setFont(
                new Font(
                        "SansSerif",
                        Font.ITALIC,
                        11
                )
        );

        marksLabel.setForeground(
                SECONDARY_TEXT
        );

        marksLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        main.add(
                marksLabel
        );

        main.add(
                Box.createVerticalStrut(15)
        );

        JPanel buttons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT,
                                10,
                                0
                        )
                );

        buttons.setOpaque(
                false
        );

        JButton cancel =
                new JButton(
                        "Cancel"
                );

        JButton save =
                createPrimaryButton(
                        editing
                                ? "Save Changes"
                                : "Save Question"
                );

        cancel.setFocusPainted(
                false
        );

        cancel.addActionListener(
                e -> dialog.dispose()
        );

        save.addActionListener(
                e -> {

                    String questionText =
                            questionField
                                    .getText()
                                    .trim();

                    String optionA =
                            optionAField
                                    .getText()
                                    .trim();

                    String optionB =
                            optionBField
                                    .getText()
                                    .trim();

                    String optionC =
                            optionCField
                                    .getText()
                                    .trim();

                    String optionD =
                            optionDField
                                    .getText()
                                    .trim();

                    String correctOption =
                            String.valueOf(
                                    correctOptionCombo
                                            .getSelectedItem()
                            );

                    if (questionText.isEmpty()) {

                        showError(
                                dialog,
                                "Question text is required."
                        );

                        return;
                    }

                    if (optionA.isEmpty()
                            || optionB.isEmpty()
                            || optionC.isEmpty()
                            || optionD.isEmpty()) {

                        showError(
                                dialog,
                                "All four options are required."
                        );

                        return;
                    }

                    boolean success;

                    if (editing) {

                        success =
                                updateQuestion(
                                        existing.questionId,
                                        questionText,
                                        optionA,
                                        optionB,
                                        optionC,
                                        optionD,
                                        correctOption
                                );

                    } else {

                        success =
                                insertQuestion(
                                        questionText,
                                        optionA,
                                        optionB,
                                        optionC,
                                        optionD,
                                        correctOption
                                );
                    }

                    if (success) {

                        JOptionPane.showMessageDialog(
                                dialog,
                                editing
                                        ? "Question updated successfully."
                                        : "Question added successfully.",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        dialog.dispose();

                        loadQuestions();
                    }
                }
        );

        buttons.add(
                cancel
        );

        buttons.add(
                save
        );

        main.add(
                buttons
        );

        dialog.setContentPane(
                main
        );

        dialog.setVisible(
                true
        );
    }

    /*
     * ---------------------------------------------------------
     * DATABASE - INSERT QUESTION
     * ---------------------------------------------------------
     */

    private boolean insertQuestion(
            String questionText,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            String correctOption
    ) {

        String sql = """
                INSERT INTO exam_questions
                    (
                        exam_id,
                        question_text,
                        option_a,
                        option_b,
                        option_c,
                        option_d,
                        correct_option
                    )
                VALUES (?, ?, ?, ?, ?, ?, ?)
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
                    examId
            );

            statement.setString(
                    2,
                    questionText
            );

            statement.setString(
                    3,
                    optionA
            );

            statement.setString(
                    4,
                    optionB
            );

            statement.setString(
                    5,
                    optionC
            );

            statement.setString(
                    6,
                    optionD
            );

            statement.setString(
                    7,
                    correctOption
            );

            statement.executeUpdate();

            return true;

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to add question.",
                    e
            );

            return false;
        }
    }

    /*
     * ---------------------------------------------------------
     * DATABASE - UPDATE QUESTION
     * ---------------------------------------------------------
     */

    private boolean updateQuestion(
            int questionId,
            String questionText,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            String correctOption
    ) {

        String sql = """
                UPDATE exam_questions
                SET
                    question_text = ?,
                    option_a = ?,
                    option_b = ?,
                    option_c = ?,
                    option_d = ?,
                    correct_option = ?
                WHERE question_id = ?
                  AND exam_id = ?
                """;

        try (
                Connection connection =
                        DBConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(
                                sql
                        )
        ) {

            statement.setString(
                    1,
                    questionText
            );

            statement.setString(
                    2,
                    optionA
            );

            statement.setString(
                    3,
                    optionB
            );

            statement.setString(
                    4,
                    optionC
            );

            statement.setString(
                    5,
                    optionD
            );

            statement.setString(
                    6,
                    correctOption
            );

            statement.setInt(
                    7,
                    questionId
            );

            statement.setInt(
                    8,
                    examId
            );

            statement.executeUpdate();

            return true;

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to update question.",
                    e
            );

            return false;
        }
    }

    /*
     * ---------------------------------------------------------
     * DATABASE - DELETE QUESTION
     * ---------------------------------------------------------
     */

    private void deleteQuestion(
            QuestionData question
    ) {

        int choice =
                JOptionPane.showConfirmDialog(
                        this,
                        "Delete this question?\n\n"
                                + question.questionText,
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = """
                DELETE FROM exam_questions
                WHERE question_id = ?
                  AND exam_id = ?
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
                    question.questionId
            );

            statement.setInt(
                    2,
                    examId
            );

            statement.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Question deleted successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            loadQuestions();

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to delete question.",
                    e
            );
        }
    }

    /*
     * ---------------------------------------------------------
     * DATABASE - GET QUESTIONS
     * ---------------------------------------------------------
     */

    private List<QuestionData> getQuestions() {

        List<QuestionData> questions =
                new ArrayList<>();

        String sql = """
                SELECT
                    question_id,
                    exam_id,
                    question_text,
                    option_a,
                    option_b,
                    option_c,
                    option_d,
                    correct_option
                FROM exam_questions
                WHERE exam_id = ?
                ORDER BY question_id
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
                    examId
            );

            try (
                    ResultSet rs =
                            statement.executeQuery()
            ) {

                while (rs.next()) {

                    questions.add(
                            new QuestionData(
                                    rs.getInt(
                                            "question_id"
                                    ),
                                    rs.getInt(
                                            "exam_id"
                                    ),
                                    rs.getString(
                                            "question_text"
                                    ),
                                    rs.getString(
                                            "option_a"
                                    ),
                                    rs.getString(
                                            "option_b"
                                    ),
                                    rs.getString(
                                            "option_c"
                                    ),
                                    rs.getString(
                                            "option_d"
                                    ),
                                    rs.getString(
                                            "correct_option"
                                    )
                            )
                    );
                }
            }

        } catch (SQLException e) {

            showDatabaseError(
                    "Unable to load questions.",
                    e
            );
        }

        return questions;
    }

    /*
     * ---------------------------------------------------------
     * QUESTION COUNT
     * ---------------------------------------------------------
     */

    private int getRequiredQuestionCount() {

        return totalMarks
                / MARKS_PER_QUESTION;
    }

    /*
     * ---------------------------------------------------------
     * NAVIGATION
     * ---------------------------------------------------------
     */

    private void goBack() {

        new AdminManageExamsFrame(
                username
        ).setVisible(true);

        dispose();
    }

    /*
     * ---------------------------------------------------------
     * UI HELPERS
     * ---------------------------------------------------------
     */

    private void addField(
            JPanel panel,
            String label,
            JComponent component
    ) {

        JLabel fieldLabel =
                new JLabel(
                        label
                );

        styleFieldLabel(
                fieldLabel
        );

        component.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        34
                )
        );

        component.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        panel.add(
                fieldLabel
        );

        panel.add(
                Box.createVerticalStrut(5)
        );

        panel.add(
                component
        );

        panel.add(
                Box.createVerticalStrut(11)
        );
    }

    private void styleFieldLabel(
            JLabel label
    ) {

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

        label.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );
    }

    private JButton createPrimaryButton(
            String text
    ) {

        JButton button =
                new JButton(
                        text
                );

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

        button.setFocusPainted(
                false
        );

        button.setBorderPainted(
                false
        );

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );

        return button;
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

        button.setFocusPainted(
                false
        );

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

        button.setFocusPainted(
                false
        );

        button.setForeground(
                new Color(
                        190,
                        45,
                        55
                )
        );

        button.setCursor(
                new Cursor(
                        Cursor.HAND_CURSOR
                )
        );
    }

    private void showError(
            Component parent,
            String message
    ) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Validation",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void showDatabaseError(
            String message,
            SQLException e
    ) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                message
                        + "\n\n"
                        + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /*
     * ---------------------------------------------------------
     * QUESTION MODEL
     * ---------------------------------------------------------
     */

    private static class QuestionData {

        private final int questionId;
        private final int examId;
        private final String questionText;
        private final String optionA;
        private final String optionB;
        private final String optionC;
        private final String optionD;
        private final String correctOption;

        QuestionData(
                int questionId,
                int examId,
                String questionText,
                String optionA,
                String optionB,
                String optionC,
                String optionD,
                String correctOption
        ) {

            this.questionId =
                    questionId;

            this.examId =
                    examId;

            this.questionText =
                    questionText;

            this.optionA =
                    optionA;

            this.optionB =
                    optionB;

            this.optionC =
                    optionC;

            this.optionD =
                    optionD;

            this.correctOption =
                    correctOption;
        }
    }

    /*
     * ---------------------------------------------------------
     * MAIN
     * ---------------------------------------------------------
     */

    public static void main(
            String[] args
    ) {

        try {

            com.formdev.flatlaf.FlatLightLaf.setup();

        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(
                () -> new AdminManageQuestionsFrame(
                        "admin1",
                        1,
                        "DBMS Mid-Term Examination",
                        20
                ).setVisible(true)
        );
    }
}