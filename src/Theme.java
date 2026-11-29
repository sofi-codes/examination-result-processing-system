import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

public class Theme {

    public static final Color LIGHTEST = new Color(0xD3F3FF);
    public static final Color LIGHT = new Color(0xBAE3EA);
    public static final Color MID = new Color(0x9DC8DB);
    public static final Color SOFT = new Color(0x83A8D4);
    public static final Color DEEP = new Color(0x2874A6);
    public static final Color PAGE_BG = new Color(0xF5FBFE);
    public static final Color TEXT_DARK = new Color(0x1F3B4D);

    public static final String CONTEXT = "CSE | Year 2 | Semester 1";

    private static String[] installed;

    public static final Font HEADING;
    public static final Font SECTION;
    public static final Font LABEL;
    public static final Font FIELD;
    public static final Font SMALL;

    static {
        File[] files = new File("fonts").listFiles((dir, name) -> {
            String n = name.toLowerCase();
            return n.endsWith(".ttf") || n.endsWith(".otf");
        });
        if (files != null) {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            for (File file : files) {
                try {
                    ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, file));
                } catch (Exception ignored) {
                }
            }
        }
        HEADING = pick("Majors", "Georgia", Font.BOLD, 30);
        SECTION = pick("Morissa", "Georgia", Font.BOLD, 26);
        LABEL = pick("Smoothline", "Segoe UI", Font.BOLD, 15);
        FIELD = new Font("Segoe UI", Font.PLAIN, 16);
        SMALL = new Font("Segoe UI", Font.ITALIC, 12);
    }

    private static Font pick(String wanted, String fallback, int style, int size) {
        if (installed == null) {
            installed = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        }
        for (String family : installed) {
            if (family.toLowerCase().contains(wanted.toLowerCase())) {
                return new Font(family, style, size);
            }
        }
        return new Font(fallback, style, size);
    }

    public static JPanel header() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(LIGHTEST);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, MID),
                new EmptyBorder(24, 20, 20, 20)));

        JLabel title = new JLabel("EXAMINATION & RESULT PROCESSING SYSTEM", SwingConstants.CENTER);
        title.setFont(HEADING);
        title.setForeground(DEEP);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        shrinkToFit(title, 900);

        JLabel context = new JLabel(CONTEXT);
        context.setFont(LABEL.deriveFont(16f));
        context.setForeground(Color.WHITE);

        RoundedPanel pill = new RoundedPanel(DEEP, DEEP, 30);
        pill.setLayout(new FlowLayout(FlowLayout.CENTER, 24, 7));
        pill.add(context);
        pill.setAlignmentX(Component.CENTER_ALIGNMENT);
        pill.setMaximumSize(pill.getPreferredSize());

        header.add(title);
        header.add(Box.createVerticalStrut(12));
        header.add(pill);
        return header;
    }

    private static void shrinkToFit(JLabel label, int maxWidth) {
        Font font = label.getFont();
        FontMetrics metrics = label.getFontMetrics(font);
        while (metrics.stringWidth(label.getText()) > maxWidth && font.getSize() > 14) {
            font = font.deriveFont((float) (font.getSize() - 1));
            metrics = label.getFontMetrics(font);
        }
        label.setFont(font);
    }

    public static void styleField(JTextField field) {
        field.setFont(FIELD);
        field.setForeground(TEXT_DARK);
        field.setCaretColor(DEEP);
        field.setBackground(Color.WHITE);
        field.setBorder(fieldBorder(SOFT, 1));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(DEEP, 2));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(SOFT, 1));
            }
        });
    }

    private static Border fieldBorder(Color color, int thickness) {
        int padV = 6 - thickness;
        int padH = 10 - thickness;
        return BorderFactory.createCompoundBorder(
                new LineBorder(color, thickness),
                new EmptyBorder(padV, padH, padV, padH));
    }

    public static RoundedButton button(String text, int width, ActionListener action) {
        RoundedButton button = new RoundedButton(text);
        button.setFont(LABEL.deriveFont(14f));
        button.setPreferredSize(new Dimension(width, 44));
        button.addActionListener(action);
        return button;
    }

    public static JLabel info(String title, String value) {
        JLabel label = new JLabel("<html><span style='color:#83A8D4;font-size:10px'>"
                + title.toUpperCase() + "</span><br>" + value + "</html>");
        label.setFont(LABEL.deriveFont(17f));
        label.setForeground(TEXT_DARK);
        return label;
    }

    public static class RoundedPanel extends JPanel {

        private final Color borderColor;
        private final int arc;

        public RoundedPanel(Color fill, Color borderColor, int arc) {
            this.borderColor = borderColor;
            this.arc = arc;
            setBackground(fill);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedButton extends JButton {

        private boolean hover;
        private boolean pressed;

        public RoundedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(pressed ? DEEP.darker().darker() : hover ? DEEP.darker() : DEEP);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}