import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class MarkSheetFrame extends JFrame {

    private static final Color PASS_COLOR = new Color(0x2E7D32);
    private static final Color FAIL_COLOR = new Color(0xC62828);

    private final Student student;
    private final List<Subject> subjects;
    private final int[] marks;

    public static boolean open(Component parent, Student student) {
        try {
            List<Subject> subjects = new SubjectDAO().findAll();
            if (subjects.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "No subjects were found in the database.",
                        "Mark Sheet", JOptionPane.WARNING_MESSAGE);
                return false;
            }

            Map<Integer, Integer> saved = new ResultDAO().findMarks(student.getRollNo());
            int[] marks = new int[subjects.size()];
            for (int i = 0; i < marks.length; i++) {
                Subject subject = subjects.get(i);
                Integer mark = saved.get(subject.id);
                if (mark == null || mark < 0 || mark > subject.maxMarks) {
                    JOptionPane.showMessageDialog(parent,
                            "Marks are missing or invalid for " + subject.name + ".\nEnter and save all marks first.",
                            "Mark Sheet", JOptionPane.WARNING_MESSAGE);
                    return false;
                }
                marks[i] = mark;
            }

            new MarkSheetFrame(student, subjects, marks).setVisible(true);
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Could not load the marks.\n\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private MarkSheetFrame(Student student, List<Subject> subjects, int[] marks) {
        super("Mark Sheet");
        this.student = student;
        this.subjects = subjects;
        this.marks = marks;

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.PAGE_BG);
        root.add(Theme.header(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        setIconImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 860);
        setMinimumSize(new Dimension(900, 720));
        setLocationRelativeTo(null);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setBackground(Theme.PAGE_BG);
        body.setBorder(new EmptyBorder(16, 32, 16, 32));
        body.add(buildSheet(), BorderLayout.CENTER);
        body.add(buildButtons(), BorderLayout.SOUTH);
        return body;
    }

    private JPanel buildSheet() {
        Theme.RoundedPanel sheet = new Theme.RoundedPanel(Color.WHITE, Theme.MID, 24);
        sheet.setLayout(new BorderLayout(0, 14));
        sheet.setBorder(new EmptyBorder(16, 24, 18, 24));
        sheet.add(buildTop(), BorderLayout.NORTH);
        sheet.add(buildTable(), BorderLayout.CENTER);
        sheet.add(buildSummary(), BorderLayout.SOUTH);
        return sheet;
    }

    private JPanel buildTop() {
        JLabel title = new JLabel("MARK SHEET", SwingConstants.CENTER);
        title.setFont(Theme.HEADING.deriveFont(24f));
        title.setForeground(Theme.DEEP);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel details = new JPanel(new GridLayout(2, 2, 20, 8));
        details.setOpaque(false);
        details.setAlignmentX(Component.CENTER_ALIGNMENT);
        details.add(Theme.info("Roll Number", student.getRollNo()));
        details.add(Theme.info("Name", student.getName()));
        details.add(Theme.info("Date of Birth", student.getBirthDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))));
        details.add(Theme.info("Class", Theme.CONTEXT));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.add(title);
        top.add(Box.createVerticalStrut(12));
        top.add(details);
        return top;
    }

    private JScrollPane buildTable() {
        String[] columns = {"S.No", "Code", "Subject", "Type", "Max", "Marks", "Grade", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (int i = 0; i < subjects.size(); i++) {
            Subject subject = subjects.get(i);
            model.addRow(new Object[]{i + 1, subject.code, subject.name, subject.type,
                    subject.maxMarks, marks[i],
                    ResultCalculator.calculateGrade(marks[i] * 100.0 / subject.maxMarks),
                    ResultCalculator.calculateResult(new int[]{marks[i]})});
        }

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setGridColor(Theme.LIGHT);
        table.setShowVerticalLines(false);
        table.setRowSelectionAllowed(false);
        table.setFocusable(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setHorizontalAlignment(column == 2 ? LEFT : CENTER);
                setBackground(row % 2 == 0 ? Color.WHITE : Theme.PAGE_BG);
                setForeground(column == 7 ? ("PASS".equals(value) ? PASS_COLOR : FAIL_COLOR) : Theme.TEXT_DARK);
                setFont(Theme.FIELD.deriveFont(column >= 6 ? Font.BOLD : Font.PLAIN, 15f));
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setHorizontalAlignment(column == 2 ? LEFT : CENTER);
                setBackground(Theme.LIGHTEST);
                setForeground(Theme.DEEP);
                setFont(Theme.LABEL);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.MID),
                        new EmptyBorder(0, 8, 0, 8)));
                return this;
            }
        };

        int[] widths = {50, 110, 330, 90, 70, 80, 70, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(Theme.MID, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private JPanel buildSummary() {
        int max = 0;
        for (Subject subject : subjects) {
            max += subject.maxMarks;
        }
        int total = ResultCalculator.calculateTotal(marks);
        double percentage = ResultCalculator.calculatePercentage(marks);
        String result = ResultCalculator.calculateResult(marks);

        Theme.RoundedPanel summary = new Theme.RoundedPanel(Theme.LIGHTEST, Theme.MID, 20);
        summary.setLayout(new GridLayout(1, 4, 12, 0));
        summary.setBorder(new EmptyBorder(14, 20, 14, 20));
        summary.add(stat("TOTAL", total + " / " + max, Theme.TEXT_DARK));
        summary.add(stat("PERCENTAGE", String.format("%.2f%%", percentage), Theme.TEXT_DARK));
        summary.add(stat("GRADE", ResultCalculator.calculateGrade(percentage), Theme.TEXT_DARK));
        summary.add(stat("RESULT", result, result.equals("PASS") ? PASS_COLOR : FAIL_COLOR));
        return summary;
    }

    private JLabel stat(String caption, String value, Color color) {
        String hex = String.format("#%06X", color.getRGB() & 0xFFFFFF);
        JLabel label = new JLabel("<html><div style='text-align:center'><span style='color:#83A8D4;font-size:10px'>"
                + caption + "</span><br><span style='color:" + hex + ";font-size:17px'>" + value
                + "</span></div></html>", SwingConstants.CENTER);
        label.setFont(Theme.LABEL);
        return label;
    }

    private JPanel buildButtons() {
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttons.setOpaque(false);
        buttons.add(Theme.button("Back to Marks", 170, e -> {
            new MarksEntryFrame(student).setVisible(true);
            dispose();
        }));
        buttons.add(Theme.button("New Student", 150, e -> {
            new StudentDetailsFrame().setVisible(true);
            dispose();
        }));
        return buttons;
    }
}