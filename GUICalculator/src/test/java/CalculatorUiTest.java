import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/** Exercises real Swing components without opening a window. */
public final class CalculatorUiTest {
    private static JButton find(Container c, String name) {
        for (Component child : c.getComponents()) {
            if (child instanceof JButton b && name.equals(b.getAccessibleContext().getAccessibleName())) return b;
            if (child instanceof Container nested) {
                JButton b = find(nested, name);
                if (b != null) return b;
            }
        }
        return null;
    }
    private static void click(Container c, String name) {
        JButton b = find(c, name);
        if (b == null) throw new AssertionError("Missing button: " + name);
        b.doClick(0);
    }
    private static boolean hasLabel(Container c, String text) {
        for (Component child : c.getComponents()) {
            if (child instanceof JLabel label && label.getText().equals(text)) return true;
            if (child instanceof Container nested && hasLabel(nested, text)) return true;
        }
        return false;
    }
    private static void assertLabel(Container c, String text) {
        if (!hasLabel(c, text)) throw new AssertionError("Missing display: " + text);
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Calculator.Workspace ui = new Calculator.Workspace();
            click(ui, "7"); click(ui, "Multiply"); click(ui, "8"); click(ui, "Equals");
            assertLabel(ui, "56");
            click(ui, "All clear"); assertLabel(ui, "0");
            click(ui, "3"); click(ui, "0"); click(ui, "Sine"); click(ui, "Equals");
            assertLabel(ui, "0.5");
            click(ui, "Toggle degrees or radians"); if (!find(ui, "Toggle degrees or radians").getText().equals("RAD")) throw new AssertionError("Angle mode did not change");
            click(ui, "Alternate scientific functions"); click(ui, "Memory store");
            click(ui, "All clear"); click(ui, "Memory recall"); assertLabel(ui, "0.5");
            click(ui, "Switch calculator mode");
            if (find(ui, "Sine") != null || find(ui, "Memory store") != null) throw new AssertionError("Scientific keys visible in standard mode");
            click(ui, "All clear");
            ui.getActionMap().get("4").actionPerformed(new ActionEvent(ui, 0, "4"));
            ui.getActionMap().get("+").actionPerformed(new ActionEvent(ui, 0, "+"));
            ui.getActionMap().get("6").actionPerformed(new ActionEvent(ui, 0, "6"));
            ui.getActionMap().get("=").actionPerformed(new ActionEvent(ui, 0, "="));
            assertLabel(ui, "10");
            click(ui, "Divide"); click(ui, "0"); click(ui, "Equals"); assertLabel(ui, "Error");
            click(ui, "9"); assertLabel(ui, "9");
            System.out.println("Swing integration checks passed.");
        });
    }
}


