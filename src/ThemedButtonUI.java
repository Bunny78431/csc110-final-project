// Draws every button in the warm theme (D39): a soft rounded shape in the button's own background color,
// lighter while the mouse is over it, darker while pressed, faded when it can't be clicked.
// Buttons that set their own color (the paint palette, the Wordle keys) keep that color.
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;

public class ThemedButtonUI extends BasicButtonUI {
    private static final int ARC = 14;
    // A button with this property set to Boolean.TRUE is drawn as a pill (fully rounded ends), like the paint colors.
    public static final String PILL = "pill";

    // How round this button's corners are: a pill uses its whole height.
    private static int arcFor(JComponent c) {
        if (Boolean.TRUE.equals(c.getClientProperty(PILL))) {
            return c.getHeight();
        }
        return ARC;
    }

    // Swing calls this for every new button, because Theme registered this class as the "ButtonUI".
    public static ComponentUI createUI(JComponent c) {
        return new ThemedButtonUI();
    }

    @Override
    protected void installDefaults(AbstractButton button) {
        super.installDefaults(button);
        // The rounded corners are see-through, so the panel behind must show there.
        button.setOpaque(false);
    }

    @Override
    public void update(Graphics g, JComponent c) {
        AbstractButton button = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Some buttons call setOpaque(true) later; fill their corners with the panel's color.
        if (c.isOpaque() && c.getParent() != null) {
            g2.setColor(c.getParent().getBackground());
            g2.fillRect(0, 0, c.getWidth(), c.getHeight());
        }
        Color fill = fillColor(button);
        g2.setColor(fill);
        int arc = arcFor(c);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, arc, arc);
        g2.setColor(blend(fill, Color.BLACK, 0.22f));
        g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, arc, arc);
        g2.dispose();
        paint(g, c);
    }

    private Color fillColor(AbstractButton button) {
        ButtonModel model = button.getModel();
        Color base = button.getBackground();
        if (!button.isEnabled()) {
            return blend(base, Theme.CREAM, 0.6f);
        }
        if (model.isPressed() && model.isArmed()) {
            return blend(base, Color.BLACK, 0.15f);
        }
        if (model.isRollover()) {
            return blend(base, Color.WHITE, 0.3f);
        }
        return base;
    }

    // Plain text in the button's color (the normal Swing look embosses disabled text, which looked muddy).
    @Override
    protected void paintText(Graphics g, AbstractButton button, Rectangle textRect, String text) {
        FontMetrics metrics = button.getFontMetrics(button.getFont());
        if (button.isEnabled()) {
            g.setColor(button.getForeground());
        } else {
            g.setColor(Theme.MUTED);
        }
        BasicGraphicsUtils.drawStringUnderlineCharAt(button, (Graphics2D) g, text, -1,
                textRect.x, textRect.y + metrics.getAscent());
    }

    // A teal outline on the button the keyboard is on (Space or Enter clicks it).
    @Override
    protected void paintFocus(Graphics g, AbstractButton button, Rectangle viewRect, Rectangle textRect,
            Rectangle iconRect) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.TEAL);
        g2.setStroke(new BasicStroke(2));
        int arc = arcFor(button) - 2;
        g2.drawRoundRect(2, 2, button.getWidth() - 5, button.getHeight() - 5, arc, arc);
        g2.dispose();
    }

    // Mixes two colors: amount 0 = all "from", 1 = all "to".
    private static Color blend(Color from, Color to, float amount) {
        int red = (int) (from.getRed() + (to.getRed() - from.getRed()) * amount);
        int green = (int) (from.getGreen() + (to.getGreen() - from.getGreen()) * amount);
        int blue = (int) (from.getBlue() + (to.getBlue() - from.getBlue()) * amount);
        return new Color(red, green, blue);
    }
}
