import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class MarksEntryFrame extends JFrame {

    private static final double[] WEIGHTS = {0.15, 0.50, 0.12, 0.10, 0.13};
    private static final Color PASS_COLOR = new Color(0x2E7D32);
    private static final Color FAIL_COLOR = new Color(0xC62828);

    private final Student student;
    private List<Subject> subjects = new ArrayList<>();
    private Map<Integer, Integer> savedMarks = new HashMap<>();
    private final List<JTextField> fields = new ArrayList<>();

    private final JLabel totalLabel = new JLabel();
    private final JLabel percentageLabel = new JLabel();
    private final JLabel gradeLabel = new JLabel();
    private final JLabel resultLabel = new JLabel();

    public MarksEntryFrame(Student student) {
        super("Marks Entry");
        this.student = student;
        loadData();

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.PAGE_BG);
        root.add(Theme.header(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        resetResults();
        setIconImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 880);
        setMinimumSize(new Dimension(900, 740));
        setLocationRelativeTo(null);
    }

    private void loadData() {
        try {
            subjects = new SubjectDAO().findAll();
            savedMarks = new ResultDAO().findMarks(student.getRollNo());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not load subjects or saved marks.\n\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Theme.PAGE_BG);
        body.setBorder(new EmptyBorder(18, 32, 18, 32));
        body.add(buildStudentCard(), BorderLayout.NORTH);
        body.add(buildMarksTable(), BorderLayout.CENTER);
        body.add(buildFooter(), BorderLayout.SOUTH);
        return body;
    }

    private JPanel buildStudentCard() {
        Theme.RoundedPanel card = new Theme.RoundedPanel(Color.WHITE, Theme.MID, 20);
        card.setLayout(new GridLayout(1, 3, 20, 0));
        card.setBorder(new EmptyBorder(14, 24, 14, 24));
        card.add(Theme.info("Roll Number", student.getRollNo()));
        card.add(Theme.info("Name", student.getName()));
        card.add(Theme.info("Date of Birth", student.getBirthDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))));
        return card;
    }

    private JScrollPane buildMarksTable() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setBorder(new EmptyBorder(8, 18, 8, 18));

        String[] heads = {"Code", "Subject", "Type", "Max", "Marks"};
        for (int col = 0; col < heads.length; col++) {
            addCell(grid, cell(heads[col], true), col, 0);
        }

        for (int i = 0; i < subjects.size(); i++) {
            Subject subject = subjects.get(i);
            JTextField field = new JTextField(savedMarks.containsKey(subject.id)
                    ? String.valueOf(savedMarks.get(subject.id)) : "");
            Theme.styleField(field);
            field.setHorizontalAlignment(SwingConstants.CENTER);
            field.setPreferredSize(new Dimension(80, 30));
            fields.add(field);

            addCell(grid, cell(subject.code, false), 0, i + 1);
            addCell(grid, cell(subject.name, false), 1, i + 1);
            addCell(grid, cell(subject.type, false), 2, i + 1);
            addCell(grid, cell(String.valueOf(subject.maxMarks), false), 3, i + 1);
            addCell(grid, field, 4, i + 1);
        }

        for (int i = 0; i < fields.size() - 1; i++) {
            JTextField next = fields.get(i + 1);
            fields.get(i).addActionListener(e -> next.requestFocusInWindow());
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(grid, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(new LineBorder(Theme.MID, 1));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JLabel cell(String text, boolean head) {
        JLabel label = new JLabel(text);
        label.setFont(head ? Theme.LABEL : Theme.FIELD.deriveFont(15f));
        label.setForeground(head ? Theme.DEEP : Theme.TEXT_DARK);
        return label;
    }

    private void addCell(JPanel grid, Component component, int col, int row) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = col;
        gc.gridy = row;
        gc.weightx = WEIGHTS[col];
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(3, 6, 3, 6);
        grid.add(component, gc);
    }

    private JPanel buildFooter() {
        Theme.RoundedPanel stats = new Theme.RoundedPanel(Theme.LIGHTEST, Theme.MID, 20);
        stats.setLayout(new GridLayout(1, 4, 12, 0));
        stats.setBorder(new EmptyBorder(14, 20, 14, 20));
        for (JLabel label : new JLabel[]{totalLabel, percentageLabel, gradeLabel, resultLabel}) {
            label.setFont(Theme.LABEL.deriveFont(16f));
            stats.add(label);
        }

        JPanel calculate = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        calculate.setOpaque(false);
        calculate.add(Theme.button("Calculate Total", 160, e -> withMarks(this::showTotal)));
        calculate.add(Theme.button("Calculate Percentage", 200, e -> withMarks(this::showPercentage)));
        calculate.add(Theme.button("Grade & Result", 150, e -> withMarks(this::showResult)));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actions.setOpaque(false);
        actions.add(Theme.button("Save", 100, e -> save()));
        actions.add(Theme.button("View Marksheet", 170, e -> viewMarkSheet()));
        actions.add(Theme.button("Clear", 100, e -> clear()));
        actions.add(Theme.button("Back", 100, e -> back()));

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 10));
        buttons.setOpaque(false);
        buttons.add(calculate);
        buttons.add(actions);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setOpaque(false);
        footer.add(stats);
        footer.add(Box.createVerticalStrut(14));
        footer.add(buttons);
        return footer;
    }

    private int[] readMarks() {
        int[] marks = new int[subjects.size()];
        for (int i = 0; i < marks.length; i++) {
            Subject subject = subjects.get(i);
            try {
                marks[i] = Integer.parseInt(fields.get(i).getText().trim());
                if (marks[i] < 0 || marks[i] > subject.maxMarks) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Enter marks from 0 to " + subject.maxMarks + " for " + subject.name + ".",
                        "Invalid Marks", JOptionPane.WARNING_MESSAGE);
                fields.get(i).requestFocusInWindow();
                return null;
            }
        }
        return marks;
    }

    private void withMarks(Consumer<int[]> action) {
        int[] marks = readMarks();
        if (marks != null) {
            action.accept(marks);
        }
    }

    private void showTotal(int[] marks) {
        int max = 0;
        for (Subject subject : subjects) {
            max += subject.maxMarks;
        }
        totalLabel.setText("Total: " + ResultCalculator.calculateTotal(marks) + " / " + max);
    }

    private void showPercentage(int[] marks) {
        percentageLabel.setText(String.format("Percentage: %.2f%%", ResultCalculator.calculatePercentage(marks)));
    }

    private void showResult(int[] marks) {
        String result = ResultCalculator.calculateResult(marks);
        gradeLabel.setText("Grade: " + ResultCalculator.calculateGrade(ResultCalculator.calculatePercentage(marks)));
        resultLabel.setText("Result: " + result);
        resultLabel.setForeground(result.equals("PASS") ? PASS_COLOR : FAIL_COLOR);
    }

    private void resetResults() {
        totalLabel.setText("Total: -");
        percentageLabel.setText("Percentage: -");
        gradeLabel.setText("Grade: -");
        resultLabel.setText("Result: -");
        for (JLabel label : new JLabel[]{totalLabel, percentageLabel, gradeLabel, resultLabel}) {
            label.setForeground(Theme.DEEP);
        }
    }

    private boolean persist(int[] marks) {
        Map<Integer, Integer> toSave = new LinkedHashMap<>();
        for (int i = 0; i < marks.length; i++) {
            toSave.put(subjects.get(i).id, marks[i]);
        }

        try {
            new ResultDAO().saveMarks(student.getRollNo(), toSave);
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Could not save the marks.\n\n" + e.getMessage(),
                    "Save Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void save() {
        int[] marks = readMarks();
        if (marks == null || !persist(marks)) {
            return;
        }

        showTotal(marks);
        showPercentage(marks);
        showResult(marks);
        JOptionPane.showMessageDialog(this, "Marks saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
    }

    private void viewMarkSheet() {
        int[] marks = readMarks();
        if (marks != null && persist(marks) && MarkSheetFrame.open(this, student)) {
            dispose();
        }
    }

    private void clear() {
        for (JTextField field : fields) {
            field.setText("");
        }
        resetResults();
        if (!fields.isEmpty()) {
            fields.get(0).requestFocusInWindow();
        }
    }

    private void back() {
        new StudentDetailsFrame().setVisible(true);
        dispose();
    }
}