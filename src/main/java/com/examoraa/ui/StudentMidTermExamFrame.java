package com.examoraa.ui;

import com.examoraa.dao.ExamAttemptDAO;
import com.examoraa.dao.StudentDAO;
import com.examoraa.model.Exam;
import com.examoraa.model.ExamQuestion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Secure, full-screen Mid-Term examination interface.
 *
 * <p>This class preserves the existing examination workflow and database
 * integration. It contains no timer or countdown functionality.</p>
 */
public class StudentMidTermExamFrame extends JFrame {

    // =========================================================
    // PALETTE
    // =========================================================

    private static final Color NAVY =
            new Color(11, 42, 104);          // #0B2A68

    private static final Color DARK_NAVY =
            new Color(7, 29, 70);            // #071D46

    private static final Color BACKGROUND =
            new Color(243, 246, 252);        // #F3F6FC

    private static final Color CARD =
            Color.WHITE;

    private static final Color TEXT =
            new Color(20, 38, 77);           // #14264D

    private static final Color MUTED =
            new Color(100, 116, 139);        // #64748B

    private static final Color BORDER =
            new Color(220, 228, 241);        // #DCE4F1

    private static final Color SUCCESS =
            new Color(22, 163, 106);         // #16A36A

    private static final Color REVIEW =
            new Color(117, 69, 232);         // #7545E8

    private static final Color SOFT_BLUE =
            new Color(238, 244, 255);

    private static final Color SOFT_GREEN =
            new Color(235, 248, 242);

    private static final Color SOFT_PURPLE =
            new Color(240, 234, 255);

    private static final Color ICON_BACKGROUND =
            new Color(232, 240, 254);

    // =========================================================
    // DATA
    // =========================================================

    private final String username;
    private final Exam exam;

    private final ExamAttemptDAO attemptDAO;
    private final StudentDAO studentDAO;

    private int studentId;
    private int attemptId;

    private List<ExamQuestion> questions;

    private int currentQuestionIndex = 0;

    /** questionId -> selected option ("A".."D"). */
    private final Map<Integer, String> selectedAnswers =
            new HashMap<>();

    /** questionId -> marked for review. */
    private final Map<Integer, Boolean> reviewStates =
            new HashMap<>();

    // =========================================================
    // UI COMPONENTS
    // =========================================================

    private JLabel questionCounterLabel;
    private JLabel questionTextLabel;

    private JRadioButton optionA;
    private JRadioButton optionB;
    private JRadioButton optionC;
    private JRadioButton optionD;

    private ButtonGroup optionGroup;

    private OptionRow[] optionRows;
    private JLabel[] optionTextLabels;

    private JButton previousButton;
    private JButton nextButton;
    private JButton submitButton;
    private JButton reviewButton;

    private JLabel attemptedCountLabel;
    private JLabel skippedCountLabel;
    private JLabel reviewCountLabel;

    private JPanel paletteGrid;
    private final List<PaletteButton> paletteButtons =
            new ArrayList<>();

    private JLabel legendAttemptedLabel;
    private JLabel legendSkippedLabel;
    private JLabel legendReviewLabel;

    private JScrollPane questionScrollPane;
    private RoundedPanel questionCard;

    private int lastRenderedViewportWidth = -1;

    /**
     * Swing's HTML renderer converts CSS pixel widths with an internal
     * scale factor. Measured once so text wraps at the intended width.
     */
    private double htmlWidthScale = -1;

    private KeyEventDispatcher copyBlocker;

    /** Prevents further answer changes while submission is in progress. */
    private boolean submitting = false;

    /** True when startup validation failed; the window must not open. */
    private boolean startupFailed = false;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public StudentMidTermExamFrame(
            String username,
            Exam exam
    ) {

        this.username = username;
        this.exam = exam;

        this.attemptDAO = new ExamAttemptDAO();
        this.studentDAO = new StudentDAO();

        initializeWindow();

        if (!initializeExam()) {
            return;
        }

        buildUI();

        loadCurrentQuestion();

        SwingUtilities.invokeLater(this::refreshQuestionWrapping);
    }

    // =========================================================
    // WINDOW SETUP
    // =========================================================

    private void initializeWindow() {

        setTitle("Examorra - Mid-Term Examination");

        // Must be called before the frame is displayable.
        setUndecorated(true);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        setResizable(false);

        Rectangle screenBounds =
                GraphicsEnvironment
                        .getLocalGraphicsEnvironment()
                        .getMaximumWindowBounds();

        setBounds(screenBounds);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent event) {

                handleWindowClosing();
            }

            @Override
            public void windowOpened(WindowEvent event) {

                SwingUtilities.invokeLater(
                        StudentMidTermExamFrame.this::refreshQuestionWrapping
                );
            }

            @Override
            public void windowIconified(WindowEvent event) {

                restoreExaminationWindow();
            }
        });

        installCopyProtection();
    }

    // =========================================================
    // INITIALIZE EXAM
    // =========================================================

    private boolean initializeExam() {

        if (exam == null) {

            showError(
                    "Exam information could not be loaded."
            );

            startupFailed = true;

            return false;
        }

        // -----------------------------------------------------
        // MID-TERM CHECK
        // -----------------------------------------------------

        if (
                exam.getExamType() == null
                        ||
                        !exam.getExamType()
                                .equalsIgnoreCase(
                                        "Mid-Term Examination"
                                )
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "This screen can only be used for a Mid-Term Examination.",
                    "Invalid Examination",
                    JOptionPane.WARNING_MESSAGE
            );

            startupFailed = true;

            return false;
        }

        // -----------------------------------------------------
        // GET STUDENT ID
        // -----------------------------------------------------

        studentId =
                studentDAO.getStudentIdByUsername(
                        username
                );

        if (studentId <= 0) {

            showError(
                    "Unable to identify the logged-in student."
            );

            startupFailed = true;

            return false;
        }

        // -----------------------------------------------------
        // CHECK REGISTRATION
        // -----------------------------------------------------

        if (
                !attemptDAO.isStudentRegistered(
                        studentId,
                        exam.getExamId()
                )
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "You are not registered for this examination.",
                    "Registration Required",
                    JOptionPane.WARNING_MESSAGE
            );

            startupFailed = true;

            return false;
        }

        // -----------------------------------------------------
        // LOAD QUESTIONS
        // -----------------------------------------------------

        questions =
                attemptDAO.getQuestionsByExamId(
                        exam.getExamId()
                );

        if (questions == null || questions.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No questions have been added to this examination yet.",
                    "No Questions",
                    JOptionPane.WARNING_MESSAGE
            );

            startupFailed = true;

            return false;
        }

        // -----------------------------------------------------
        // CHECK EXISTING ATTEMPT
        // -----------------------------------------------------

        if (
                attemptDAO.attemptExists(
                        studentId,
                        exam.getExamId()
                )
        ) {

            // Already submitted: block re-entry.

            if (
                    attemptDAO.isAttemptSubmitted(
                            studentId,
                            exam.getExamId()
                    )
            ) {

                JOptionPane.showMessageDialog(
                        this,
                        "You have already submitted this examination.",
                        "Exam Already Submitted",
                        JOptionPane.INFORMATION_MESSAGE
                );

                startupFailed = true;

                return false;
            }

            // Resume the existing attempt.

            attemptId =
                    attemptDAO.getAttemptId(
                            studentId,
                            exam.getExamId()
                    );

            if (attemptId <= 0) {

                showError(
                        "Unable to resume your examination attempt."
                );

                startupFailed = true;

                return false;
            }

            selectedAnswers.putAll(
                    attemptDAO.getSavedAnswers(
                            attemptId
                    )
            );

            reviewStates.putAll(
                    attemptDAO.getSavedReviewStates(
                            attemptId
                    )
            );

        } else {

            // Create a new attempt.

            attemptId =
                    attemptDAO.createAttempt(
                            studentId,
                            exam.getExamId()
                    );

            if (attemptId <= 0) {

                showError(
                        "Unable to start the examination."
                );

                startupFailed = true;

                return false;
            }
        }

        return true;
    }

    // =========================================================
    // BUILD UI
    // =========================================================

    private void buildUI() {

        JPanel root = new JPanel(new BorderLayout());

        root.setBackground(BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());

        top.setOpaque(false);

        top.add(createSecurityStrip(), BorderLayout.NORTH);

        top.add(createHeader(), BorderLayout.CENTER);

        root.add(top, BorderLayout.NORTH);

        JPanel body = new JPanel(
                new BorderLayout(20, 0)
        );

        body.setBackground(BACKGROUND);

        body.setBorder(
                new EmptyBorder(20, 24, 20, 24)
        );

        body.add(createPaletteCard(), BorderLayout.WEST);

        body.add(createQuestionSection(), BorderLayout.CENTER);

        root.add(body, BorderLayout.CENTER);

        setContentPane(root);

        disablePopupMenus(root);
    }

    // =========================================================
    // HEADER
    // =========================================================

    private JPanel createSecurityStrip() {

        JPanel strip = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 0)
        );

        strip.setBackground(DARK_NAVY);

        strip.setBorder(
                new EmptyBorder(9, 24, 9, 24)
        );

        JLabel icon = new JLabel(
                new ShieldIcon(15, Color.WHITE, DARK_NAVY)
        );

        JLabel text = new JLabel("Exam Mode – Secure");

        text.setFont(font(Font.BOLD, 12));

        text.setForeground(Color.WHITE);

        strip.add(icon);

        strip.add(text);

        return strip;
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new BorderLayout(20, 0)
        );

        header.setBackground(CARD);

        header.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, BORDER
                        ),
                        new EmptyBorder(18, 24, 18, 24)
                )
        );

        JPanel left = new JPanel(
                new BorderLayout(16, 0)
        );

        left.setOpaque(false);

        left.add(createExamIcon(), BorderLayout.WEST);

        JPanel identity = new JPanel();

        identity.setOpaque(false);

        identity.setLayout(
                new BoxLayout(identity, BoxLayout.Y_AXIS)
        );

        JLabel examName = new JLabel(
                safeText(
                        exam.getExamName(),
                        "Examination"
                )
        );

        examName.setFont(font(Font.BOLD, 24));

        examName.setForeground(NAVY);

        examName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel meta = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        meta.setOpaque(false);

        meta.setAlignmentX(Component.LEFT_ALIGNMENT);

        meta.add(
                createMetaItem(
                        0,
                        "Total Questions: " + questions.size()
                )
        );

        JLabel divider = new JLabel("   |   ");

        divider.setFont(font(Font.PLAIN, 12));

        divider.setForeground(BORDER);

        meta.add(divider);

        meta.add(
                createMetaItem(
                        1,
                        "Total Marks: " + exam.getTotalMarks()
                )
        );

        identity.add(examName);

        identity.add(Box.createVerticalStrut(6));

        identity.add(meta);

        left.add(identity, BorderLayout.CENTER);

        header.add(left, BorderLayout.CENTER);

        return header;
    }

    private RoundedPanel createExamIcon() {

        RoundedPanel circle = new RoundedPanel(
                52,
                ICON_BACKGROUND,
                ICON_BACKGROUND
        );

        circle.setPreferredSize(new Dimension(52, 52));

        circle.setMinimumSize(new Dimension(52, 52));

        circle.setMaximumSize(new Dimension(52, 52));

        circle.setLayout(new BorderLayout());

        JLabel icon = new JLabel(
                new ClipboardIcon(26, NAVY),
                SwingConstants.CENTER
        );

        circle.add(icon, BorderLayout.CENTER);

        return circle;
    }

    private JPanel createMetaItem(
            int iconType,
            String text
    ) {

        JPanel item = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 6, 0)
        );

        item.setOpaque(false);

        JLabel icon = new JLabel(
                new MetaIcon(14, MUTED, iconType)
        );

        JLabel label = new JLabel(text);

        label.setFont(font(Font.PLAIN, 12));

        label.setForeground(MUTED);

        item.add(icon);

        item.add(label);

        return item;
    }

    // =========================================================
    // QUESTION PALETTE CARD
    // =========================================================

    private RoundedPanel createPaletteCard() {

        RoundedPanel card = new RoundedPanel(
                18,
                CARD,
                BORDER
        );

        card.setLayout(new BorderLayout(0, 14));

        card.setBorder(
                new EmptyBorder(20, 18, 18, 18)
        );

        card.setPreferredSize(
                new Dimension(300, 0)
        );

        JPanel heading = new JPanel();

        heading.setOpaque(false);

        heading.setLayout(
                new BoxLayout(heading, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Question Palette");

        title.setFont(font(Font.BOLD, 17));

        title.setForeground(NAVY);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        heading.add(title);

        paletteGrid = new JPanel(
                new GridLayout(0, 5, 8, 8)
        );

        paletteGrid.setOpaque(false);

        buildPaletteButtons();

        JPanel gridWrapper = new JPanel(
                new BorderLayout()
        );

        gridWrapper.setOpaque(false);

        gridWrapper.add(paletteGrid, BorderLayout.NORTH);

        JScrollPane paletteScroll = new JScrollPane(
                gridWrapper
        );

        paletteScroll.setBorder(null);

        paletteScroll.setOpaque(false);

        paletteScroll.getViewport().setOpaque(false);

        paletteScroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        paletteScroll.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        paletteScroll.getVerticalScrollBar()
                .setUnitIncrement(16);

        card.add(heading, BorderLayout.NORTH);

        card.add(paletteScroll, BorderLayout.CENTER);

        card.add(createLegendPanel(), BorderLayout.SOUTH);

        return card;
    }

    private JPanel createLegendPanel() {

        JPanel panel = new JPanel();

        panel.setOpaque(false);

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBorder(
                new EmptyBorder(18, 0, 0, 0)
        );

        JSeparator separator = new JSeparator();

        separator.setForeground(BORDER);

        separator.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

        panel.add(separator);

        panel.add(Box.createVerticalStrut(12));

        legendAttemptedLabel =
                createLegendText("Attempted (0)");

        legendSkippedLabel =
                createLegendText("Not Attempted (0)");

        legendReviewLabel =
                createLegendText("Marked for Review (0)");

        panel.add(
                createLegendRow(
                        SOFT_GREEN,
                        SUCCESS,
                        legendAttemptedLabel
                )
        );

        panel.add(
                createLegendRow(
                        CARD,
                        BORDER,
                        legendSkippedLabel
                )
        );

        panel.add(
                createLegendRow(
                        SOFT_PURPLE,
                        REVIEW,
                        legendReviewLabel
                )
        );

        panel.add(Box.createVerticalStrut(4));

        JLabel note = new JLabel(
                "<html><div style='width:"
                        + toHtmlWidth(240)
                        + "px;'>"
                        + "A green dot on a purple question means it "
                        + "is answered and marked for review."
                        + "</div></html>"
        );

        note.setFont(font(Font.PLAIN, 10));

        note.setForeground(MUTED);

        note.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(note);

        return panel;
    }

    private JLabel createLegendText(String text) {

        JLabel label = new JLabel(text);

        label.setFont(font(Font.PLAIN, 12));

        label.setForeground(TEXT);

        return label;
    }

    private JPanel createLegendRow(
            Color fill,
            Color border,
            JLabel label
    ) {

        JPanel row = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 4)
        );

        row.setOpaque(false);

        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedPanel swatch = new RoundedPanel(
                5,
                fill,
                border
        );

        swatch.setPreferredSize(new Dimension(18, 18));

        swatch.setMinimumSize(new Dimension(18, 18));

        swatch.setMaximumSize(new Dimension(18, 18));

        row.add(swatch);

        row.add(label);

        row.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 28)
        );

        return row;
    }

    // =========================================================
    // QUESTION SECTION
    // =========================================================

    private JPanel createQuestionSection() {

        JPanel section = new JPanel(
                new BorderLayout(0, 12)
        );

        section.setOpaque(false);

        questionCard = new RoundedPanel(18, CARD, BORDER);

        questionCard.setLayout(
                new BoxLayout(questionCard, BoxLayout.Y_AXIS)
        );

        questionCard.setBorder(
                new EmptyBorder(24, 26, 24, 26)
        );

        // -----------------------------------------------------
        // IN-CARD HEADER: COUNTER + LIVE STATUS
        // -----------------------------------------------------

        JPanel cardHeader = createQuestionMetaBar();

        cardHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardHeader.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 64)
        );

        questionCard.add(cardHeader);

        questionCard.add(Box.createVerticalStrut(14));

        JSeparator headerDivider = new JSeparator();

        headerDivider.setForeground(BORDER);

        headerDivider.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 1)
        );

        questionCard.add(headerDivider);

        questionCard.add(Box.createVerticalStrut(20));

        // -----------------------------------------------------
        // QUESTION TEXT
        // -----------------------------------------------------

        questionTextLabel = new JLabel();

        questionTextLabel.setFont(font(Font.BOLD, 20));

        questionTextLabel.setForeground(TEXT);

        questionTextLabel.setAlignmentX(
                Component.LEFT_ALIGNMENT
        );

        questionCard.add(questionTextLabel);

        questionCard.add(Box.createVerticalStrut(22));

        // -----------------------------------------------------
        // OPTIONS
        // -----------------------------------------------------

        optionA = createOptionRadio();

        optionB = createOptionRadio();

        optionC = createOptionRadio();

        optionD = createOptionRadio();

        optionGroup = new ButtonGroup();

        optionGroup.add(optionA);
        optionGroup.add(optionB);
        optionGroup.add(optionC);
        optionGroup.add(optionD);

        optionRows = new OptionRow[4];

        optionTextLabels = new JLabel[4];

        optionRows[0] = createOptionRow(optionA, 0);

        optionRows[1] = createOptionRow(optionB, 1);

        optionRows[2] = createOptionRow(optionC, 2);

        optionRows[3] = createOptionRow(optionD, 3);

        for (int i = 0; i < optionRows.length; i++) {

            questionCard.add(optionRows[i]);

            questionCard.add(Box.createVerticalStrut(10));
        }

        // -----------------------------------------------------
        // REVIEW ACTION
        // -----------------------------------------------------

        reviewButton = createReviewButton();

        JPanel reviewPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 4)
        );

        reviewPanel.setOpaque(false);

        reviewPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        reviewPanel.add(reviewButton);

        questionCard.add(Box.createVerticalStrut(6));

        questionCard.add(reviewPanel);

        questionCard.add(Box.createVerticalGlue());

        // -----------------------------------------------------
        // SCROLLABLE QUESTION CARD
        // -----------------------------------------------------

        questionScrollPane = new JScrollPane(
                createQuestionCardHolder()
        );

        questionScrollPane.setBorder(null);

        questionScrollPane.setOpaque(false);

        questionScrollPane.getViewport().setOpaque(false);

        questionScrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        questionScrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        questionScrollPane.getVerticalScrollBar()
                .setUnitIncrement(18);

        questionScrollPane.getViewport()
                .addComponentListener(
                        new ComponentAdapter() {

                            @Override
                            public void componentResized(
                                    ComponentEvent event
                            ) {

                                handleViewportResize();
                            }
                        }
                );

        section.add(questionScrollPane, BorderLayout.CENTER);

        section.add(createNavigationBar(), BorderLayout.SOUTH);

        return section;
    }

    /**
     * Lets the question card fill the viewport width and, when the
     * content is short, the viewport height as well. Long content
     * scrolls vertically instead of being clipped.
     */
    private JPanel createQuestionCardHolder() {

        ScrollablePanel holder = new ScrollablePanel();

        holder.setLayout(new BorderLayout());

        holder.add(questionCard, BorderLayout.CENTER);

        return holder;
    }

    private JPanel createQuestionMetaBar() {

        JPanel bar = new JPanel(
                new BorderLayout(16, 0)
        );

        bar.setOpaque(false);

        questionCounterLabel = new JLabel(
                "Question 1 of " + questions.size()
        );

        questionCounterLabel.setFont(font(Font.BOLD, 20));

        questionCounterLabel.setForeground(NAVY);

        // -----------------------------------------------------
        // LIVE STATUS INDICATORS
        // -----------------------------------------------------

        attemptedCountLabel = createStatusText("Attempted: 0");

        skippedCountLabel = createStatusText("Skipped: 0");

        reviewCountLabel = createStatusText(
                "Marked for Review: 0"
        );

        JPanel chips = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        chips.setOpaque(false);

        chips.add(
                createStatusChip(
                        SOFT_GREEN,
                        SUCCESS,
                        attemptedCountLabel
                )
        );

        chips.add(
                createStatusChip(
                        ICON_BACKGROUND,
                        NAVY,
                        skippedCountLabel
                )
        );

        chips.add(
                createStatusChip(
                        SOFT_PURPLE,
                        REVIEW,
                        reviewCountLabel
                )
        );

        bar.add(questionCounterLabel, BorderLayout.WEST);

        bar.add(chips, BorderLayout.EAST);

        return bar;
    }

    private JLabel createStatusText(String text) {

        JLabel label = new JLabel(text);

        label.setFont(font(Font.BOLD, 12));

        label.setForeground(TEXT);

        return label;
    }

    private RoundedPanel createStatusChip(
            Color background,
            Color textColor,
            JLabel valueLabel
    ) {

        RoundedPanel chip = new RoundedPanel(
                18,
                background,
                background
        );

        chip.setLayout(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        chip.setBorder(
                new EmptyBorder(6, 14, 6, 14)
        );

        valueLabel.setForeground(textColor);

        chip.add(valueLabel);

        return chip;
    }

    // =========================================================
    // OPTION ROW
    // =========================================================

    private JRadioButton createOptionRadio() {

        JRadioButton radio = new JRadioButton();

        radio.setOpaque(false);

        radio.setFocusPainted(false);

        radio.setFont(font(Font.PLAIN, 14));

        radio.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        return radio;
    }

    private OptionRow createOptionRow(
            JRadioButton radio,
            int index
    ) {

        OptionRow row = new OptionRow();

        row.setLayout(new BorderLayout(14, 0));

        row.setBorder(
                new EmptyBorder(12, 16, 12, 18)
        );

        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        JLabel text = new JLabel();

        text.setFont(font(Font.PLAIN, 14));

        text.setForeground(TEXT);

        row.add(radio, BorderLayout.WEST);

        row.add(text, BorderLayout.CENTER);

        // Entire row is clickable.

        MouseAdapter rowClick = new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent event) {

                if (!radio.isSelected()) {

                    radio.doClick();
                }
            }

            @Override
            public void mouseEntered(MouseEvent event) {

                if (!radio.isSelected()) {

                    row.setBorderColor(
                            new Color(178, 197, 231)
                    );
                }
            }

            @Override
            public void mouseExited(MouseEvent event) {

                updateOptionStyles();
            }
        };

        row.addMouseListener(rowClick);

        text.addMouseListener(rowClick);

        radio.addActionListener(
                event -> {

                    updateOptionStyles();

                    saveCurrentAnswer();
                }
        );

        optionTextLabels[index] = text;

        return row;
    }

    private void updateOptionStyles() {

        if (optionRows == null) {

            return;
        }

        JRadioButton[] radios = {
                optionA,
                optionB,
                optionC,
                optionD
        };

        for (int i = 0; i < radios.length; i++) {

            boolean selected = radios[i].isSelected();

            optionRows[i].setFillColor(
                    selected ? SOFT_BLUE : CARD
            );

            optionRows[i].setBorderColor(
                    selected ? NAVY : BORDER
            );

            optionRows[i].setBorderWidth(
                    selected ? 2f : 1f
            );

            optionTextLabels[i].setForeground(
                    selected ? NAVY : TEXT
            );
        }
    }

    // =========================================================
    // BOTTOM NAVIGATION
    // =========================================================

    private JPanel createNavigationBar() {

        JPanel bar = new JPanel(
                new BorderLayout(12, 0)
        );

        bar.setOpaque(false);

        bar.setBorder(
                new EmptyBorder(4, 0, 0, 0)
        );

        previousButton = createSecondaryButton(
                "←  Previous"
        );

        nextButton = createPrimaryButton(
                "Next  →"
        );

        submitButton = createSubmitButton(
                "Submit Exam"
        );

        previousButton.addActionListener(
                event -> showPreviousQuestion()
        );

        nextButton.addActionListener(
                event -> showNextQuestion()
        );

        submitButton.addActionListener(
                event -> submitExam()
        );

        JPanel left = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 0, 0)
        );

        left.setOpaque(false);

        left.add(previousButton);

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        right.setOpaque(false);

        right.add(nextButton);

        right.add(submitButton);

        bar.add(left, BorderLayout.WEST);

        bar.add(right, BorderLayout.EAST);

        return bar;
    }

    // =========================================================
    // QUESTION PALETTE
    // =========================================================

    private void buildPaletteButtons() {

        paletteButtons.clear();

        paletteGrid.removeAll();

        for (int i = 0; i < questions.size(); i++) {

            final int questionIndex = i;

            PaletteButton button = new PaletteButton(
                    String.valueOf(i + 1)
            );

            button.setFont(font(Font.BOLD, 12));

            button.setPreferredSize(
                    new Dimension(46, 42)
            );

            button.setCursor(
                    Cursor.getPredefinedCursor(
                            Cursor.HAND_CURSOR
                    )
            );

            button.addActionListener(
                    event -> {

                        saveCurrentAnswer();

                        currentQuestionIndex = questionIndex;

                        loadCurrentQuestion();
                    }
            );

            paletteButtons.add(button);

            paletteGrid.add(button);
        }

        paletteGrid.revalidate();

        paletteGrid.repaint();
    }

    private void updatePalette() {

        if (paletteButtons.isEmpty()) {

            return;
        }

        for (int i = 0; i < paletteButtons.size(); i++) {

            ExamQuestion question = questions.get(i);

            String answer =
                    selectedAnswers.get(
                            question.getQuestionId()
                    );

            boolean marked =
                    Boolean.TRUE.equals(
                            reviewStates.get(
                                    question.getQuestionId()
                            )
                    );

            paletteButtons.get(i).applyState(
                    i == currentQuestionIndex,
                    answer != null,
                    marked
            );
        }
    }

    // =========================================================
    // STATUS COUNTS
    // =========================================================

    private void updateStatusCounts() {

        if (attemptedCountLabel == null) {

            return;
        }

        int attempted = 0;
        int skipped = 0;
        int markedForReview = 0;

        for (ExamQuestion question : questions) {

            String answer =
                    selectedAnswers.get(
                            question.getQuestionId()
                    );

            if (answer != null) {

                attempted++;

            } else {

                skipped++;
            }

            if (
                    Boolean.TRUE.equals(
                            reviewStates.get(
                                    question.getQuestionId()
                            )
                    )
            ) {

                markedForReview++;
            }
        }

        attemptedCountLabel.setText(
                "Attempted: " + attempted
        );

        skippedCountLabel.setText(
                "Skipped: " + skipped
        );

        reviewCountLabel.setText(
                "Marked for Review: " + markedForReview
        );

        if (legendAttemptedLabel != null) {

            legendAttemptedLabel.setText(
                    "Attempted (" + attempted + ")"
            );

            legendSkippedLabel.setText(
                    "Not Attempted (" + skipped + ")"
            );

            legendReviewLabel.setText(
                    "Marked for Review (" + markedForReview + ")"
            );
        }
    }

    // =========================================================
    // LOAD CURRENT QUESTION
    // =========================================================

    private void loadCurrentQuestion() {

        if (questions == null || questions.isEmpty()) {

            return;
        }

        ExamQuestion question =
                questions.get(currentQuestionIndex);

        questionCounterLabel.setText(
                "Question "
                        + (currentQuestionIndex + 1)
                        + " of "
                        + questions.size()
        );

        renderQuestionContent();

        // Restore the saved answer without firing save events.

        optionGroup.clearSelection();

        String savedAnswer =
                selectedAnswers.get(
                        question.getQuestionId()
                );

        if (savedAnswer != null) {

            switch (savedAnswer) {

                case "A" -> optionA.setSelected(true);

                case "B" -> optionB.setSelected(true);

                case "C" -> optionC.setSelected(true);

                case "D" -> optionD.setSelected(true);

                default -> {
                    // Ignore unexpected values.
                }
            }
        }

        updateOptionStyles();

        updateReviewButton();

        previousButton.setEnabled(
                currentQuestionIndex > 0
        );

        boolean isLastQuestion =
                currentQuestionIndex
                        == questions.size() - 1;

        nextButton.setEnabled(!isLastQuestion);

        submitButton.setVisible(isLastQuestion);

        updateStatusCounts();

        updatePalette();

        if (questionScrollPane != null) {

            questionScrollPane
                    .getVerticalScrollBar()
                    .setValue(0);
        }

        revalidate();
        repaint();
    }

    // =========================================================
    // RENDER QUESTION CONTENT
    // =========================================================

    private void renderQuestionContent() {

        if (
                questions == null
                        ||
                        questions.isEmpty()
                        ||
                        questionTextLabel == null
        ) {

            return;
        }

        ExamQuestion question =
                questions.get(currentQuestionIndex);

        int width = resolveQuestionTextWidth();

        questionTextLabel.setText(
                "<html><div style='width:"
                        + toHtmlWidth(width)
                        + "px;'>"
                        + (currentQuestionIndex + 1)
                        + ". "
                        + escapeHtml(question.getQuestionText())
                        + "</div></html>"
        );

        int optionWidth = Math.max(180, width - 40);

        optionTextLabels[0].setText(
                wrapHtml(question.getOptionA(), optionWidth)
        );

        optionTextLabels[1].setText(
                wrapHtml(question.getOptionB(), optionWidth)
        );

        optionTextLabels[2].setText(
                wrapHtml(question.getOptionC(), optionWidth)
        );

        optionTextLabels[3].setText(
                wrapHtml(question.getOptionD(), optionWidth)
        );

        questionCard.revalidate();

        questionCard.repaint();
    }

    private int resolveQuestionTextWidth() {

        int viewportWidth = 0;

        if (questionScrollPane != null) {

            viewportWidth =
                    questionScrollPane
                            .getViewport()
                            .getWidth();
        }

        if (viewportWidth <= 0) {

            Rectangle screen =
                    GraphicsEnvironment
                            .getLocalGraphicsEnvironment()
                            .getMaximumWindowBounds();

            viewportWidth = Math.max(
                    520,
                    screen.width - 292 - 32 - 16
            );
        }

        return Math.max(280, viewportWidth - 80);
    }

    private void handleViewportResize() {

        if (questionScrollPane == null) {

            return;
        }

        int width =
                questionScrollPane
                        .getViewport()
                        .getWidth();

        if (width <= 0) {

            return;
        }

        if (
                Math.abs(
                        width - lastRenderedViewportWidth
                ) < 8
        ) {

            return;
        }

        lastRenderedViewportWidth = width;

        renderQuestionContent();
    }

    private void refreshQuestionWrapping() {

        if (questionScrollPane == null) {

            return;
        }

        lastRenderedViewportWidth = -1;

        handleViewportResize();
    }

    private String wrapHtml(String text, int width) {

        return "<html><div style='width:"
                + toHtmlWidth(width)
                + "px;'>"
                + escapeHtml(text)
                + "</div></html>";
    }

    private int toHtmlWidth(int physicalWidth) {

        if (htmlWidthScale <= 0) {

            JLabel probe = new JLabel(
                    "<html><div style='width:100px;'>x</div></html>"
            );

            probe.setFont(font(Font.PLAIN, 12));

            double measured =
                    probe.getPreferredSize().width / 100.0;

            htmlWidthScale = measured > 0 ? measured : 1.0;
        }

        return Math.max(
                1,
                (int) Math.round(physicalWidth / htmlWidthScale)
        );
    }

    // =========================================================
    // SAVE CURRENT ANSWER
    // =========================================================

    private void saveCurrentAnswer() {

        if (
                submitting
                        ||
                        questions == null
                        ||
                        questions.isEmpty()
        ) {

            return;
        }

        ExamQuestion question =
                questions.get(currentQuestionIndex);

        String selectedOption = getSelectedOption();

        boolean markedForReview =
                Boolean.TRUE.equals(
                        reviewStates.get(
                                question.getQuestionId()
                        )
                );

        if (selectedOption == null) {

            selectedAnswers.remove(
                    question.getQuestionId()
            );

        } else {

            selectedAnswers.put(
                    question.getQuestionId(),
                    selectedOption
            );
        }

        boolean saved =
                attemptDAO.saveAnswer(
                        attemptId,
                        question.getQuestionId(),
                        selectedOption,
                        markedForReview
                );

        if (!saved) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to save your answer.\n\n"
                            + "Please check your connection and try again.",
                    "Save Error",
                    JOptionPane.WARNING_MESSAGE
            );
        }

        updateStatusCounts();

        updatePalette();
    }

    // =========================================================
    // MARK FOR REVIEW
    // =========================================================

    private void toggleMarkForReview() {

        if (
                submitting
                        ||
                        questions == null
                        ||
                        questions.isEmpty()
        ) {

            return;
        }

        ExamQuestion question =
                questions.get(currentQuestionIndex);

        int questionId = question.getQuestionId();

        boolean currentlyMarked =
                Boolean.TRUE.equals(
                        reviewStates.get(questionId)
                );

        boolean newState = !currentlyMarked;

        reviewStates.put(questionId, newState);

        String selectedOption = getSelectedOption();

        if (selectedOption == null) {

            selectedOption =
                    selectedAnswers.get(questionId);
        }

        boolean saved =
                attemptDAO.saveAnswer(
                        attemptId,
                        questionId,
                        selectedOption,
                        newState
                );

        if (!saved) {

            reviewStates.put(questionId, currentlyMarked);

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update the review status.",
                    "Save Error",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        updateReviewButton();

        updateStatusCounts();

        updatePalette();
    }

    private void updateReviewButton() {

        if (
                reviewButton == null
                        ||
                        questions == null
                        ||
                        questions.isEmpty()
        ) {

            return;
        }

        ExamQuestion question =
                questions.get(currentQuestionIndex);

        boolean marked =
                Boolean.TRUE.equals(
                        reviewStates.get(
                                question.getQuestionId()
                        )
                );

        if (marked) {

            reviewButton.setText("Remove Review Mark");

            reviewButton.setIcon(
                    new BookmarkIcon(14, REVIEW, true)
            );

            reviewButton.setForeground(REVIEW);

            reviewButton.setBackground(SOFT_PURPLE);

            reviewButton.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(REVIEW),
                            new EmptyBorder(8, 16, 8, 16)
                    )
            );

        } else {

            reviewButton.setText("Mark for Review");

            reviewButton.setIcon(
                    new BookmarkIcon(14, NAVY, false)
            );

            reviewButton.setForeground(NAVY);

            reviewButton.setBackground(CARD);

            reviewButton.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(BORDER),
                            new EmptyBorder(8, 16, 8, 16)
                    )
            );
        }
    }

    private String getSelectedOption() {

        if (optionA.isSelected()) {
            return "A";
        }

        if (optionB.isSelected()) {
            return "B";
        }

        if (optionC.isSelected()) {
            return "C";
        }

        if (optionD.isSelected()) {
            return "D";
        }

        return null;
    }

    // =========================================================
    // NAVIGATION
    // =========================================================

    private void showNextQuestion() {

        saveCurrentAnswer();

        if (
                currentQuestionIndex
                        < questions.size() - 1
        ) {

            currentQuestionIndex++;

            loadCurrentQuestion();
        }
    }

    private void showPreviousQuestion() {

        saveCurrentAnswer();

        if (currentQuestionIndex > 0) {

            currentQuestionIndex--;

            loadCurrentQuestion();
        }
    }

    // =========================================================
    // SUBMIT EXAM
    // =========================================================

    private void submitExam() {

        if (submitting) {

            return;
        }

        saveCurrentAnswer();

        int answeredQuestions = getAttemptedCount();

        int totalQuestions = questions.size();

        int markedForReview = getMarkedForReviewCount();

        String message;

        if (answeredQuestions < totalQuestions) {

            int unanswered =
                    totalQuestions - answeredQuestions;

            message =
                    "You have "
                            + unanswered
                            + " unanswered question(s).\n";

            if (markedForReview > 0) {

                message +=
                        "\n"
                                + markedForReview
                                + " question(s) are marked for review.\n";
            }

            message +=
                    "\nUnanswered questions will receive 0 marks.\n\n"
                            + "Are you sure you want to submit?";

        } else {

            message = "You have answered all questions.\n";

            if (markedForReview > 0) {

                message +=
                        "\n"
                                + markedForReview
                                + " question(s) are marked for review.\n";
            }

            message += "\nAre you sure you want to submit?";
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                message,
                "Confirm Submission",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {

            return;
        }

        submitting = true;

        setControlsEnabled(false);

        int score = attemptDAO.submitAttempt(attemptId);

        if (score == -2) {

            JOptionPane.showMessageDialog(
                    this,
                    "This examination has already been submitted.",
                    "Already Submitted",
                    JOptionPane.INFORMATION_MESSAGE
            );

            goBackToDashboard();

            return;
        }

        if (score < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "The examination could not be submitted.\n\n"
                            + "Please try again.",
                    "Submission Error",
                    JOptionPane.ERROR_MESSAGE
            );

            submitting = false;

            setControlsEnabled(true);

            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "Examination submitted successfully!\n\n"
                        + "Score: "
                        + score
                        + " / "
                        + exam.getTotalMarks(),
                "Exam Submitted",
                JOptionPane.INFORMATION_MESSAGE
        );

        goBackToDashboard();
    }

    private void setControlsEnabled(boolean enabled) {

        previousButton.setEnabled(
                enabled && currentQuestionIndex > 0
        );

        nextButton.setEnabled(
                enabled
                        && currentQuestionIndex
                        < questions.size() - 1
        );

        submitButton.setEnabled(enabled);

        reviewButton.setEnabled(enabled);

        optionA.setEnabled(enabled);

        optionB.setEnabled(enabled);

        optionC.setEnabled(enabled);

        optionD.setEnabled(enabled);

        for (PaletteButton button : paletteButtons) {

            button.setEnabled(enabled);
        }
    }

    private int getAttemptedCount() {

        int count = 0;

        for (ExamQuestion question : questions) {

            if (
                    selectedAnswers.get(
                            question.getQuestionId()
                    ) != null
            ) {

                count++;
            }
        }

        return count;
    }

    private int getMarkedForReviewCount() {

        int count = 0;

        for (ExamQuestion question : questions) {

            if (
                    Boolean.TRUE.equals(
                            reviewStates.get(
                                    question.getQuestionId()
                            )
                    )
            ) {

                count++;
            }
        }

        return count;
    }

    // =========================================================
    // BUTTON FACTORIES
    // =========================================================

    private JButton createReviewButton() {

        JButton button = new JButton("Mark for Review");

        button.setFont(font(Font.BOLD, 12));

        button.setForeground(NAVY);

        button.setBackground(CARD);

        button.setIcon(new BookmarkIcon(14, NAVY, false));

        button.setIconTextGap(8);

        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(8, 16, 8, 16)
                )
        );

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.addActionListener(
                event -> toggleMarkForReview()
        );

        return button;
    }

    private JButton createPrimaryButton(String text) {

        JButton button = new JButton(text);

        button.setFont(font(Font.BOLD, 12));

        button.setForeground(Color.WHITE);

        button.setBackground(NAVY);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.setPreferredSize(
                new Dimension(130, 40)
        );

        return button;
    }

    private JButton createSecondaryButton(String text) {

        JButton button = new JButton(text);

        button.setFont(font(Font.BOLD, 12));

        button.setForeground(TEXT);

        button.setBackground(CARD);

        button.setFocusPainted(false);

        button.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(8, 16, 8, 16)
                )
        );

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.setPreferredSize(
                new Dimension(130, 40)
        );

        return button;
    }

    private JButton createSubmitButton(String text) {

        JButton button = new JButton(text);

        button.setFont(font(Font.BOLD, 12));

        button.setForeground(Color.WHITE);

        button.setBackground(SUCCESS);

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        button.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        button.setPreferredSize(
                new Dimension(140, 40)
        );

        return button;
    }

    // =========================================================
    // INNER COMPONENTS
    // =========================================================

    private static class ScrollablePanel extends JPanel
            implements Scrollable {

        ScrollablePanel() {

            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {

            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(
                Rectangle visibleRect,
                int orientation,
                int direction
        ) {

            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(
                Rectangle visibleRect,
                int orientation,
                int direction
        ) {

            return Math.max(
                    18,
                    visibleRect.height - 40
            );
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {

            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {

            Container parent = getParent();

            return parent instanceof JViewport viewport
                    && viewport.getHeight()
                    > getPreferredSize().height;
        }
    }

    private static class PaletteButton extends JButton {

        private Color fillColor = CARD;
        private Color borderColor = BORDER;
        private boolean current;
        private boolean attempted;
        private boolean marked;

        PaletteButton(String text) {

            super(text);

            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(MUTED);
        }

        void applyState(
                boolean current,
                boolean attempted,
                boolean marked
        ) {

            this.current = current;
            this.attempted = attempted;
            this.marked = marked;

            if (current) {

                fillColor = NAVY;
                borderColor = NAVY;
                setForeground(Color.WHITE);

            } else if (marked) {

                fillColor = SOFT_PURPLE;
                borderColor = REVIEW;
                setForeground(REVIEW);

            } else if (attempted) {

                fillColor = SOFT_GREEN;
                borderColor = SUCCESS;
                setForeground(SUCCESS);

            } else {

                fillColor = CARD;
                borderColor = BORDER;
                setForeground(MUTED);
            }

            repaint();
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

            g2.setColor(fillColor);

            g2.fillRoundRect(
                    1, 1, width - 2, height - 2, 10, 10
            );

            g2.setColor(borderColor);

            g2.setStroke(
                    new BasicStroke(current ? 2f : 1f)
            );

            g2.drawRoundRect(
                    1, 1, width - 3, height - 3, 10, 10
            );

            // Answered AND marked for review: purple with a green dot.

            if (marked && attempted) {

                g2.setColor(SUCCESS);

                g2.fillOval(width - 11, 5, 6, 6);
            }

            g2.dispose();

            super.paintComponent(graphics);
        }
    }

    private static class RoundedPanel extends JPanel {

        private final int radius;

        private Color fillColor;

        private Color borderColor;

        private float borderWidth = 1f;

        RoundedPanel(
                int radius,
                Color fillColor,
                Color borderColor
        ) {

            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;

            setOpaque(false);
        }

        void setFillColor(Color color) {

            fillColor = color;

            repaint();
        }

        void setBorderColor(Color color) {

            borderColor = color;

            repaint();
        }

        void setBorderWidth(float width) {

            borderWidth = width;

            repaint();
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

            if (width <= 0 || height <= 0) {

                g2.dispose();

                return;
            }

            g2.setColor(fillColor);

            g2.fillRoundRect(
                    0, 0, width - 1, height - 1,
                    radius, radius
            );

            if (borderColor != null) {

                g2.setColor(borderColor);

                g2.setStroke(new BasicStroke(borderWidth));

                g2.drawRoundRect(
                        0, 0, width - 1, height - 1,
                        radius, radius
                );
            }

            g2.dispose();

            super.paintComponent(graphics);
        }
    }

    private static class OptionRow extends RoundedPanel {

        OptionRow() {

            super(12, CARD, BORDER);
        }

        @Override
        public Dimension getMaximumSize() {

            return new Dimension(
                    Integer.MAX_VALUE,
                    getPreferredSize().height
            );
        }
    }

    private static class ShieldIcon implements Icon {

        private final int size;
        private final Color shieldColor;
        private final Color checkColor;

        ShieldIcon(
                int size,
                Color shieldColor,
                Color checkColor
        ) {

            this.size = size;
            this.shieldColor = shieldColor;
            this.checkColor = checkColor;
        }

        @Override
        public void paintIcon(
                Component component,
                Graphics graphics,
                int x,
                int y
        ) {

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            double width = size;
            double height = size;

            Path2D shield = new Path2D.Double();

            shield.moveTo(x + width / 2, y);

            shield.lineTo(x + width, y + height * 0.22);

            shield.lineTo(x + width, y + height * 0.55);

            shield.quadTo(
                    x + width,
                    y + height * 0.85,
                    x + width / 2,
                    y + height
            );

            shield.quadTo(
                    x,
                    y + height * 0.85,
                    x,
                    y + height * 0.55
            );

            shield.lineTo(x, y + height * 0.22);

            shield.closePath();

            g2.setColor(shieldColor);

            g2.fill(shield);

            g2.setColor(checkColor);

            g2.setStroke(
                    new BasicStroke(
                            Math.max(1.4f, size / 9f),
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                    )
            );

            g2.drawLine(
                    (int) (x + width * 0.30),
                    (int) (y + height * 0.52),
                    (int) (x + width * 0.45),
                    (int) (y + height * 0.66)
            );

            g2.drawLine(
                    (int) (x + width * 0.45),
                    (int) (y + height * 0.66),
                    (int) (x + width * 0.72),
                    (int) (y + height * 0.38)
            );

            g2.dispose();
        }

        @Override
        public int getIconWidth() {

            return size;
        }

        @Override
        public int getIconHeight() {

            return size;
        }
    }

    private static class ClipboardIcon implements Icon {

        private final int size;
        private final Color color;

        ClipboardIcon(int size, Color color) {

            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(
                Component component,
                Graphics graphics,
                int x,
                int y
        ) {

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);

            g2.setStroke(
                    new BasicStroke(
                            1.8f,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                    )
            );

            int boardX = (int) (x + size * 0.18);
            int boardY = (int) (y + size * 0.12);
            int boardW = (int) (size * 0.64);
            int boardH = (int) (size * 0.78);

            g2.drawRoundRect(
                    boardX, boardY, boardW, boardH,
                    (int) (size * 0.16),
                    (int) (size * 0.16)
            );

            g2.fillRoundRect(
                    (int) (x + size * 0.36),
                    (int) (y + size * 0.03),
                    (int) (size * 0.28),
                    (int) (size * 0.18),
                    (int) (size * 0.10),
                    (int) (size * 0.10)
            );

            g2.drawLine(
                    (int) (x + size * 0.32),
                    (int) (y + size * 0.42),
                    (int) (x + size * 0.68),
                    (int) (y + size * 0.42)
            );

            g2.drawLine(
                    (int) (x + size * 0.32),
                    (int) (y + size * 0.56),
                    (int) (x + size * 0.68),
                    (int) (y + size * 0.56)
            );

            g2.drawLine(
                    (int) (x + size * 0.32),
                    (int) (y + size * 0.70),
                    (int) (x + size * 0.56),
                    (int) (y + size * 0.70)
            );

            g2.dispose();
        }

        @Override
        public int getIconWidth() {

            return size;
        }

        @Override
        public int getIconHeight() {

            return size;
        }
    }

    private static class MetaIcon implements Icon {

        private final int size;
        private final Color color;
        private final int type;

        MetaIcon(int size, Color color, int type) {

            this.size = size;
            this.color = color;
            this.type = type;
        }

        @Override
        public void paintIcon(
                Component component,
                Graphics graphics,
                int x,
                int y
        ) {

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);

            g2.setStroke(
                    new BasicStroke(
                            1.5f,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                    )
            );

            if (type == 0) {

                int cell = size / 2 - 2;

                g2.drawRoundRect(x + 1, y + 1, cell, cell, 2, 2);

                g2.drawRoundRect(
                        x + size - cell - 1, y + 1, cell, cell, 2, 2
                );

                g2.drawRoundRect(
                        x + 1, y + size - cell - 1, cell, cell, 2, 2
                );

                g2.drawRoundRect(
                        x + size - cell - 1,
                        y + size - cell - 1,
                        cell,
                        cell,
                        2,
                        2
                );

            } else {

                int diameter = (int) (size * 0.62);

                g2.drawOval(
                        x + (size - diameter) / 2,
                        y + 1,
                        diameter,
                        diameter
                );

                g2.drawLine(
                        x + size / 2,
                        y + diameter,
                        x + (int) (size * 0.30),
                        y + size - 1
                );

                g2.drawLine(
                        x + size / 2,
                        y + diameter,
                        x + (int) (size * 0.70),
                        y + size - 1
                );
            }

            g2.dispose();
        }

        @Override
        public int getIconWidth() {

            return size;
        }

        @Override
        public int getIconHeight() {

            return size;
        }
    }

    private static class BookmarkIcon implements Icon {

        private final int size;
        private final Color color;
        private final boolean filled;

        BookmarkIcon(int size, Color color, boolean filled) {

            this.size = size;
            this.color = color;
            this.filled = filled;
        }

        @Override
        public void paintIcon(
                Component component,
                Graphics graphics,
                int x,
                int y
        ) {

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            Path2D bookmark = new Path2D.Double();

            bookmark.moveTo(x + size * 0.22, y + 1);

            bookmark.lineTo(x + size * 0.78, y + 1);

            bookmark.lineTo(x + size * 0.78, y + size - 1);

            bookmark.lineTo(x + size * 0.50, y + size * 0.70);

            bookmark.lineTo(x + size * 0.22, y + size - 1);

            bookmark.closePath();

            g2.setColor(color);

            if (filled) {

                g2.fill(bookmark);

            } else {

                g2.setStroke(
                        new BasicStroke(
                                1.6f,
                                BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND
                        )
                );

                g2.draw(bookmark);
            }

            g2.dispose();
        }

        @Override
        public int getIconWidth() {

            return size;
        }

        @Override
        public int getIconHeight() {

            return size;
        }
    }

    // =========================================================
    // COPY PROTECTION
    // =========================================================

    private void installCopyProtection() {

        copyBlocker = event -> {

            if (event.getID() != KeyEvent.KEY_PRESSED) {

                return false;
            }

            Window activeWindow =
                    KeyboardFocusManager
                            .getCurrentKeyboardFocusManager()
                            .getActiveWindow();

            // Only intercept shortcuts while this examination window
            // is the focused application window.

            if (activeWindow != this) {

                return false;
            }

            if (!event.isControlDown()) {

                return false;
            }

            int keyCode = event.getKeyCode();

            boolean copyShortcut =
                    keyCode == KeyEvent.VK_C
                            || keyCode == KeyEvent.VK_X
                            || keyCode == KeyEvent.VK_A
                            || keyCode == KeyEvent.VK_INSERT;

            if (copyShortcut) {

                event.consume();

                return true;
            }

            return false;
        };

        KeyboardFocusManager
                .getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(copyBlocker);
    }

    private void disablePopupMenus(Component component) {

        if (component instanceof JComponent jComponent) {

            jComponent.setComponentPopupMenu(null);
        }

        if (component instanceof Container container) {

            for (Component child : container.getComponents()) {

                disablePopupMenus(child);
            }
        }
    }

    // =========================================================
    // WINDOW RESTRICTIONS
    // =========================================================

    private void handleWindowClosing() {

        JOptionPane.showMessageDialog(
                this,
                "This examination is running in secure mode.\n\n"
                        + "The window cannot be closed until you submit "
                        + "your examination.\n"
                        + "Use the Submit Exam button on the final question "
                        + "to finish.",
                "Exam Mode – Secure",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void restoreExaminationWindow() {

        SwingUtilities.invokeLater(() -> {

            setExtendedState(JFrame.NORMAL);

            setBounds(
                    GraphicsEnvironment
                            .getLocalGraphicsEnvironment()
                            .getMaximumWindowBounds()
            );

            toFront();
        });
    }

    // =========================================================
    // NAVIGATION OUT
    // =========================================================

    private void goBackToDashboard() {

        dispose();

        new StudentDashboard(username).setVisible(true);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    @Override
    public void setVisible(boolean visible) {

        // Startup validation may have failed before the caller asks
        // the window to open. In that case return to the dashboard
        // instead of showing an empty examination frame.

        if (visible && startupFailed) {

            super.setVisible(false);

            goBackToDashboard();

            return;
        }

        super.setVisible(visible);
    }

    @Override
    public void dispose() {

        if (copyBlocker != null) {

            KeyboardFocusManager
                    .getCurrentKeyboardFocusManager()
                    .removeKeyEventDispatcher(copyBlocker);

            copyBlocker = null;
        }

        super.dispose();
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private String escapeHtml(String text) {

        if (text == null) {

            return "";
        }

        return text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;")
                .replace("\n", "<br>");
    }

    private String safeText(String text, String fallback) {

        if (text == null || text.isBlank()) {

            return fallback;
        }

        return text;
    }

    private Font font(int style, int size) {

        return new Font("Segoe UI", style, size);
    }
}
