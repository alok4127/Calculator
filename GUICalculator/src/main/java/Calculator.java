import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/** Compact, dependency-free Swing calculator. */
public final class Calculator extends JFrame {
    public Calculator() {
        super("Forma Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(new Workspace());
        setMinimumSize(new Dimension(620, 535));
        pack();
        setLocationRelativeTo(null);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator().setVisible(true));
    }

    static final class Workspace extends JPanel {
        private static final Color BG = new Color(24, 24, 27), SCREEN = new Color(10, 10, 12),
            KEY = new Color(43, 43, 47), SCI = new Color(34, 34, 38), UTILITY = new Color(112, 112, 117),
            OPERATOR = new Color(255, 151, 47), ACCENT = new Color(255, 173, 64),
            TEXT = new Color(249, 246, 242), MUTED = new Color(171, 171, 178);
        private final CalculatorEngine standard = new CalculatorEngine();
        private final ScientificEngine scientific = new ScientificEngine();
        private boolean science = true, second = false;
        private final JLabel expression = label("Ready to calculate", 15, Font.PLAIN, MUTED);
        private final JLabel result = label("0", 49, Font.BOLD, TEXT);
        private final JLabel memory = label("M", 11, Font.BOLD, ACCENT);
        private final JButton mode = button("SCIENTIFIC", "Switch calculator mode", SCI, ACCENT);
        private final JButton angle = button("DEG", "Toggle degrees or radians", SCI, ACCENT);
        private final JButton layer = button("2nd", "Alternate scientific functions", SCI, TEXT);
        private final JButton copy = button("Copy", "Copy result to clipboard", SCI, TEXT);
        private final JPanel screen = rounded(new BorderLayout(0, 7), SCREEN, 22);
        private final JPanel keys = transparent(new GridLayout(1, 2, 12, 0));
        private final JPanel basic = keypad();
        private final JPanel advanced = transparent(new GridLayout(6, 4, 7, 7));

        Workspace() {
            super(new BorderLayout(0, 14));
            setBackground(BG);
            setBorder(new EmptyBorder(16, 16, 16, 16));
            setPreferredSize(new Dimension(650, 555));
            screen.setBorder(new EmptyBorder(13, 15, 12, 15));
            screen.setPreferredSize(new Dimension(600, 150));
            JPanel controls = transparent(new FlowLayout(FlowLayout.LEFT, 5, 0));
            mode.setFont(font(11, Font.BOLD)); mode.setToolTipText("Switch between scientific and standard mode (F2)");
            mode.addActionListener(e -> switchMode());
            angle.addActionListener(e -> { scientific.toggleAngle(); refresh(); });
            layer.addActionListener(e -> { second = !second; refreshAdvanced(); refresh(); });
            controls.add(mode); controls.add(angle); controls.add(layer); controls.add(memory);
            copy.addActionListener(e -> copyResult());
            JPanel top = transparent(new BorderLayout());
            top.add(controls, BorderLayout.WEST); top.add(copy, BorderLayout.EAST);
            expression.setHorizontalAlignment(SwingConstants.RIGHT);
            result.setHorizontalAlignment(SwingConstants.RIGHT);
            JPanel values = transparent(new BorderLayout(0, 4));
            values.add(expression, BorderLayout.NORTH); values.add(result, BorderLayout.CENTER);
            screen.add(top, BorderLayout.NORTH); screen.add(values, BorderLayout.CENTER);
            add(screen, BorderLayout.NORTH); add(keys, BorderLayout.CENTER);
            keys.add(advanced); keys.add(basic);
            refreshAdvanced(); refresh(); bindKeyboard();
            screen.addComponentListener(new ComponentAdapter() { @Override public void componentResized(ComponentEvent e) { refresh(); } });
        }

        @Override public void paint(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            super.paint(g); g.dispose();
        }

        private void switchMode() {
            String value = display(); boolean valid = !isError();
            if (science) { standard.reset(); if (valid) try { standard.recall(value); } catch (NumberFormatException ignored) { } }
            else { scientific.press("AC"); if (valid) scientific.load(value); }
            science = !science;
            keys.removeAll();
            keys.setLayout(new GridLayout(1, science ? 2 : 1, 12, 0));
            if (science) keys.add(advanced);
            keys.add(basic); keys.revalidate(); keys.repaint(); refresh();
        }
        private JPanel keypad() {
            JPanel grid = transparent(new GridLayout(5, 4, 9, 9));
            String[][] defs = {
                {"AC", "AC", "All clear"}, {"DEL", "DEL", "Delete"}, {"%", "%", "Percentage"}, {"÷", "/", "Divide"},
                {"7", "7", "7"}, {"8", "8", "8"}, {"9", "9", "9"}, {"×", "*", "Multiply"},
                {"4", "4", "4"}, {"5", "5", "5"}, {"6", "6", "6"}, {"−", "-", "Subtract"},
                {"1", "1", "1"}, {"2", "2", "2"}, {"3", "3", "3"}, {"+", "+", "Add"},
                {"±", "+/-", "Change sign"}, {"0", "0", "0"}, {".", ".", "Decimal point"}, {"=", "=", "Equals"}
            };
            for (String[] def : defs) {
                String key = def[1]; boolean operator = key.matches("[+*/=-]");
                Color fill = key.equals("=") ? ACCENT : operator ? OPERATOR : key.matches("[0-9.]") ? KEY : UTILITY;
                JButton b = button(def[0], def[2], fill, operator ? SCREEN : TEXT);
                b.setFont(font(key.equals("AC") || key.equals("DEL") ? 16 : 24, Font.BOLD));
                b.addActionListener(e -> press(key)); grid.add(b);
            }
            return grid;
        }
        private void refreshAdvanced() {
            advanced.removeAll();
            String[][] first = {
                {"(","(","Open parenthesis"}, {")",")","Close parenthesis"}, {"π","pi","Pi"}, {"e","e","Euler's number"},
                {"sin","sin","Sine"}, {"cos","cos","Cosine"}, {"tan","tan","Tangent"}, {"xʸ","^","Power"},
                {"sin⁻¹","asin","Inverse sine"}, {"cos⁻¹","acos","Inverse cosine"}, {"tan⁻¹","atan","Inverse tangent"}, {"√x","sqrt","Square root"},
                {"ln","ln","Natural logarithm"}, {"log","log","Base-ten logarithm"}, {"x²","square","Square"}, {"1/x","recip","Reciprocal"},
                {"x!","fact","Factorial"}, {"|x|","abs","Absolute value"}, {"mod","mod","Remainder"}, {"EE","EE","Enter scientific exponent"},
                {"eˣ","exp","Natural exponential"}, {"10ˣ","pow10","Power of ten"}, {"³√x","cbrt","Cube root"}, {"ʸ√x","root","Nth root"}
            };
            String[][] alternate = {
                {"MC","MC","Memory clear"}, {"MR","MR","Memory recall"}, {"M+","M+","Memory add"}, {"M−","M-","Memory subtract"},
                {"sinh","sinh","Hyperbolic sine"}, {"cosh","cosh","Hyperbolic cosine"}, {"tanh","tanh","Hyperbolic tangent"}, {"MS","MS","Memory store"},
                {"sinh⁻¹","asinh","Inverse hyperbolic sine"}, {"cosh⁻¹","acosh","Inverse hyperbolic cosine"}, {"tanh⁻¹","atanh","Inverse hyperbolic tangent"}, {"x³","cube","Cube"},
                {"floor","floor","Round down"}, {"ceil","ceil","Round up"}, {"round","round","Round to nearest integer"}, {"logᵧx","logbase","Logarithm with custom base"},
                {"(","(","Open parenthesis"}, {")",")","Close parenthesis"}, {"π","pi","Pi"}, {"e","e","Euler's number"},
                {"x!","fact","Factorial"}, {"|x|","abs","Absolute value"}, {"mod","mod","Remainder"}, {"EE","EE","Enter scientific exponent"}
            };
            for (String[] def : second ? alternate : first) {
                JButton b = button(def[0], def[2], SCI, TEXT);
                b.setFont(font(def[0].length() > 5 ? 12 : 16, Font.PLAIN));
                String hint = def[2];
                if (def[1].equals("root")) hint += " — enter x, press this key, then y";
                if (def[1].equals("logbase")) hint += " — enter x, press this key, then the base";
                b.setToolTipText(hint); b.addActionListener(e -> press(def[1])); advanced.add(b);
            }
            advanced.revalidate(); advanced.repaint();
        }
        private String display() { return science ? scientific.display() : standard.display(); }
        private boolean isError() { return science ? scientific.isError() : standard.isError(); }
        private void press(String key) { if (science) scientific.press(key); else standard.press(key); refresh(); }
        private void refresh() {
            String value = display(), exp = science ? scientific.expression() : standard.expression();
            result.setText(value); result.setForeground(isError() ? new Color(255, 161, 150) : TEXT);
            expression.setText(exp.isEmpty() ? "Ready to calculate" : exp);
            expression.setToolTipText(expression.getText());
            mode.setText(science ? "SCIENTIFIC" : "STANDARD");
            angle.setVisible(science); angle.setText(scientific.isDegrees() ? "DEG" : "RAD");
            layer.setVisible(science); layer.setForeground(second ? ACCENT : TEXT);
            memory.setVisible(science && scientific.hasMemory());
            int width = Math.max(300, screen.getWidth()-30);
            int size = 49;
            while (size > 18 && result.getFontMetrics(font(size, Font.BOLD)).stringWidth(value) > width) size--;
            result.setFont(font(size, Font.BOLD));
        }
        private void copyResult() {
            if (isError()) return;
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(display()), null);
                copy.setText("Copied");
            } catch (IllegalStateException | HeadlessException ex) { copy.setText("Retry"); }
            Timer t = new Timer(1100, e -> copy.setText("Copy")); t.setRepeats(false); t.start();
        }
        private void bindKeyboard() {
            InputMap map = getInputMap(WHEN_IN_FOCUSED_WINDOW); ActionMap actions = getActionMap();
            for (char c : "0123456789.+-*/%=()^".toCharArray()) {
                String key = String.valueOf(c); map.put(KeyStroke.getKeyStroke(c), key);
                actions.put(key, new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { press(key); } });
            }
            bind(map, actions, KeyEvent.VK_ENTER, "=", () -> press("="));
            bind(map, actions, KeyEvent.VK_ESCAPE, "AC", () -> press("AC"));
            bind(map, actions, KeyEvent.VK_BACK_SPACE, "DEL", () -> press("DEL"));
            bind(map, actions, KeyEvent.VK_DELETE, "DEL", () -> press("DEL"));
            bind(map, actions, KeyEvent.VK_F2, "mode", this::switchMode);
            int mask = GraphicsEnvironment.isHeadless() ? InputEvent.CTRL_DOWN_MASK : Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
            map.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, mask), "copy");
            actions.put("copy", new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { copyResult(); } });
        }
        private void bind(InputMap map, ActionMap actions, int code, String key, Runnable run) {
            map.put(KeyStroke.getKeyStroke(code, 0), key);
            actions.put(key, new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { run.run(); } });
        }
        private static Font font(int size, int style) { return new Font("Segoe UI", style, size); }
        private static JLabel label(String text, int size, int style, Color color) {
            JLabel label = new JLabel(text); label.setFont(font(size, style)); label.setForeground(color); return label;
        }
        private static JPanel transparent(LayoutManager layout) { JPanel panel = new JPanel(layout); panel.setOpaque(false); return panel; }
        private static JPanel rounded(LayoutManager layout, Color color, int radius) {
            JPanel panel = new JPanel(layout) {
                @Override protected void paintComponent(Graphics graphics) {
                    Graphics2D g = (Graphics2D) graphics.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g.setColor(color); g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius); g.dispose(); super.paintComponent(graphics);
                }
            }; panel.setOpaque(false); return panel;
        }
        private static JButton button(String text, String description, Color fill, Color ink) {
            JButton b = new JButton(text) {
                @Override protected void paintComponent(Graphics graphics) {
                    Graphics2D g = (Graphics2D) graphics.create(); g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    ButtonModel m = getModel(); Color color = m.isPressed() ? fill.darker() : m.isRollover() ? fill.brighter() : fill;
                    double radius = Math.min(23, getHeight());
                    g.setColor(color); g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), radius, radius));
                    if (isFocusOwner()) { g.setColor(ACCENT); g.setStroke(new BasicStroke(2)); g.draw(new RoundRectangle2D.Double(2, 2, getWidth()-4, getHeight()-4, radius, radius)); }
                    g.dispose(); super.paintComponent(graphics);
                }
            };
            b.setFont(font(12, Font.BOLD)); b.setForeground(ink); b.setBorder(new EmptyBorder(5, 7, 5, 7));
            b.setContentAreaFilled(false); b.setFocusPainted(false); b.setOpaque(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.getAccessibleContext().setAccessibleName(description); return b;
        }
    }
}

