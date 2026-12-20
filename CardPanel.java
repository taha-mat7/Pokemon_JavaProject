package creaturebattle;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/** A panel drawn as a rounded "card": a filled rounded rectangle with a thin outline. */
public class CardPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int CORNER = 22;   // how round the corners are, in pixels

    private final Color fillColor;
    private final Color outlineColor;

    public CardPanel(LayoutManager layout) {
        this(layout, Theme.CARD, Theme.CARD_BORDER);
    }

    public CardPanel(LayoutManager layout, Color fillColor, Color outlineColor) {
        super(layout);
        this.fillColor = fillColor;
        this.outlineColor = outlineColor;
        setOpaque(false);   // we paint the rounded shape ourselves; the corners stay transparent
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));   // inner padding
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // smooth edges
        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CORNER, CORNER);
        g2.setColor(outlineColor);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CORNER, CORNER);
        g2.dispose();
        super.paintComponent(g);
    }
}
