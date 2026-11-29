import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Pattern;

public class StudentDetailsFrame extends JFrame {

    private static final DateTimeFormatter DOB_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Pattern ROLL_PATTERN = Pattern.compile("^[A-Za-z0-9]{10}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}][\\p{L} .'-]*$");

    private final StudentDAO studentDAO = new StudentDAO();
    private final JTextField rollField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField dobField = new JTextField();
    private final JLabel statusLabel = new JLabel(" ");
    private final Theme.RoundedButton continueButton = Theme.button("Continue", 100, e -> onContinue());

    private String lastLookedUpRoll = "";
    private boolean existingStudent = false;

    public StudentDetailsFrame() {
        super("Examination & Result Processing System");

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.PAGE_BG);
        root.add(Theme.header(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);

        wireBehaviour();
        getRootPane().setDefaultButton(continueButton);
        setIconImage(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 720);
        setMinimumSize(new Dimension(900, 680));
        setLocationRelativeTo(null);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Theme.PAGE_BG);
        body.add(buildCard());
        return body;
    }

    private JPanel buildCard() {
        Theme.RoundedPanel card = new Theme.RoundedPanel(Color.WHITE, Theme.MID, 24);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(26, 44, 32, 44));

        JLabel section = new JLabel("Student Details");
        section.setFont(Theme.SECTION);
        section.setForeground(Theme.DEEP);

        JPanel line = new JPanel();
        line.setBackground(Theme.MID);
        line.setPreferredSize(new Dimension(1, 2));

        for (JTextField field : new JTextField[]{rollField, nameField, dobField}) {
            Theme.styleField(field);
            field.setPreferredSize(new Dimension(400, 46));
        }

        statusLabel.setFont(Theme.SMALL);
        statusLabel.setForeground(Theme.DEEP);

        JLabel dobHint = new JLabel("Format: DD-MM-YYYY  (for example 15-08-2006)");
        dobHint.setFont(Theme.SMALL);
        dobHint.setForeground(Theme.SOFT.darker());

        int row = 0;
        place(card, section, row++, 0);
        place(card, line, row++, 8);
        place(card, caption("Roll Number"), row++, 22);
        place(card, rollField, row++, 6);
        place(card, statusLabel, row++, 4);
        place(card, caption("Full Name"), row++, 12);
        place(card, nameField, row++, 6);
        place(card, caption("Date of Birth"), row++, 18);
        place(card, dobField, row++, 6);
        place(card, dobHint, row++, 4);
        place(card, continueButton, row, 28);
        return card;
    }

    private JLabel caption(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.LABEL);
        label.setForeground(Theme.DEEP);
        return label;
    }

    private void place(JPanel panel, Component component, int row, int topGap) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = row;
        gc.weightx = 1;
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(topGap, 0, 0, 0);
        panel.add(component, gc);
    }

    private void wireBehaviour() {
        rollField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                onRollEdited();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                onRollEdited();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                onRollEdited();
            }
        });

        rollField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (!e.isTemporary()) {
                    lookupStudent();
                }
            }
        });

        rollField.addActionListener(e -> {
            lookupStudent();
            (existingStudent ? continueButton : nameField).requestFocusInWindow();
        });
        nameField.addActionListener(e -> dobField.requestFocusInWindow());
        dobField.addActionListener(e -> onContinue());
    }

    private void onRollEdited() {
        lastLookedUpRoll = "";
        if (existingStudent) {
            existingStudent = false;
            nameField.setText("");
            dobField.setText("");
            lockDetailFields(false);
        }
        statusLabel.setText(" ");
    }

    private void lookupStudent() {
        String roll = rollField.getText().trim();
        if (roll.length() != 10 || roll.equals(lastLookedUpRoll)) {
            return;
        }

        lastLookedUpRoll = roll;
        Student found = studentDAO.findStudent(roll);
        if (found != null) {
            existingStudent = true;
            nameField.setText(found.getName());
            dobField.setText(found.getBirthDate().format(DOB_FORMAT));
            lockDetailFields(true);
            statusLabel.setText("Existing student found. Saved details loaded.");
        } else {
            existingStudent = false;
            lockDetailFields(false);
            statusLabel.setText("New student. Please enter your details.");
        }
    }

    private void lockDetailFields(boolean locked) {
        nameField.setEditable(!locked);
        dobField.setEditable(!locked);
        nameField.setBackground(locked ? Theme.LIGHT : Color.WHITE);
        dobField.setBackground(locked ? Theme.LIGHT : Color.WHITE);
    }

    private void onContinue() {
        String roll = rollField.getText().trim();
        if (invalid(roll.isEmpty(), "Please enter the Roll Number.", rollField)
                || invalid(!ROLL_PATTERN.matcher(roll).matches(),
                "The Roll Number must be exactly 10 letters or digits.", rollField)) {
            return;
        }

        Student existing = studentDAO.findStudent(roll);
        if (existing != null) {
            openMarksEntry(existing);
            return;
        }

        String name = nameField.getText().trim().replaceAll("\\s+", " ");
        String dobText = dobField.getText().trim();
        LocalDate dob = parseDob(dobText);

        if (invalid(name.isEmpty(), "Please enter the Full Name.", nameField)
                || invalid(!NAME_PATTERN.matcher(name).matches(),
                "The name may contain only letters, spaces, dots, hyphens and apostrophes.", nameField)
                || invalid(dobText.isEmpty(), "Please enter the Date of Birth (DD-MM-YYYY).", dobField)
                || invalid(dob == null,
                "The Date of Birth is not valid.\nUse the format DD-MM-YYYY, for example 15-08-2006.", dobField)
                || invalid(dob.isAfter(LocalDate.now()), "The Date of Birth cannot be in the future.", dobField)
                || invalid(dob.isBefore(LocalDate.of(1950, 1, 1)),
                "Please check the Date of Birth. The year looks too early.", dobField)) {
            return;
        }

        Student student = new Student(roll, name, dob);
        if (!studentDAO.saveStudent(student)) {
            JOptionPane.showMessageDialog(this,
                    "The student could not be saved to the database.\nCheck the console for the error.",
                    "Save Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        openMarksEntry(student);
    }

    private LocalDate parseDob(String text) {
        try {
            return LocalDate.parse(text, DOB_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private boolean invalid(boolean condition, String message, JTextField field) {
        if (condition) {
            JOptionPane.showMessageDialog(this, message, "Please Check", JOptionPane.WARNING_MESSAGE);
            field.requestFocusInWindow();
        }
        return condition;
    }

    private void openMarksEntry(Student student) {
        new MarksEntryFrame(student).setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new StudentDetailsFrame().setVisible(true));
    }
}