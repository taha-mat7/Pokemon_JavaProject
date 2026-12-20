package creaturebattle;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;

/**
 * A JPanel whose background is a vertical colour gradient instead of one flat colour.
 * It inherits everything from JPanel and only replaces how the background is painted.
 */
public class GradientPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final Color topColor;
    private final Color bottomColor;

    public GradientPanel(Color topColor, Color bottomColor) {
        this.topColor = topColor;
        this.bottomColor = bottomColor;
    }

    /**
     * Swing calls this method whenever the panel must be drawn. Overriding it (polymorphism)
     * lets us draw the gradient first. Panels placed on top must be setOpaque(false)
     * or they would hide the gradient.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();   // a private copy, so we do not disturb Swing's settings
        g2.setPaint(new GradientPaint(0, 0, topColor, 0, getHeight(), bottomColor));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
