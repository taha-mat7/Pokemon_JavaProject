package creaturebattle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

/** The battle screen: both creature cards, the battle log and the move buttons. */
public class BattlePanel extends GradientPanel {

    private static final long serialVersionUID = 1L;

    private final Battle battle;
    private final Runnable returnToMenu;

    private final CreatureCard enemyCard;
    private final CreatureCard playerCard;
    private final JTextArea messages = new JTextArea(6, 35);
    private final JPanel moveButtons = new JPanel();

    public BattlePanel(Battle battle, Runnable returnToMenu) {
        super(Theme.BG_TOP, Theme.BG_BOTTOM);   // GradientPanel draws the background
        this.battle = battle;
        this.returnToMenu = returnToMenu;

        setLayout(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 22, 18, 22));

        // ----- Top: title -----
        JLabel header = new JLabel("BATTLE ARENA", JLabel.CENTER);
        header.setFont(Theme.HEADING_FONT);
        header.setForeground(Theme.ACCENT);
        add(header, BorderLayout.NORTH);

        // ----- Middle: enemy card, player card, then the battle log -----
        enemyCard = new CreatureCard(battle.getEnemy(), "ENEMY");
        playerCard = new CreatureCard(battle.getPlayer(), "YOU");
        JPanel cards = new JPanel(new GridLayout(2, 1, 0, 12));
        cards.setOpaque(false);
        cards.add(enemyCard);
        cards.add(playerCard);

        messages.setEditable(false);
        messages.setLineWrap(true);
        messages.setWrapStyleWord(true);
        messages.setFont(Theme.LOG_FONT);
        messages.setBackground(Theme.INPUT_BG);
        messages.setForeground(Theme.TEXT);
        messages.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        messages.setText("Choose a move to start the battle!");

        JScrollPane scroll = new JScrollPane(messages);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));

        JLabel logTitle = new JLabel("BATTLE LOG");
        logTitle.setFont(Theme.SMALL_FONT);
        logTitle.setForeground(Theme.TEXT_MUTED);

        CardPanel logCard = new CardPanel(new BorderLayout(0, 8));
        logCard.add(logTitle, BorderLayout.NORTH);
        logCard.add(scroll, BorderLayout.CENTER);

        JPanel middle = new JPanel(new BorderLayout(0, 12));
        middle.setOpaque(false);
        middle.add(cards, BorderLayout.NORTH);
        middle.add(logCard, BorderLayout.CENTER);
        add(middle, BorderLayout.CENTER);

        // ----- Bottom: move buttons -----
        moveButtons.setOpaque(false);
        add(moveButtons, BorderLayout.SOUTH);

        updateScreen();
    }

    private void updateScreen() {
        enemyCard.update();
        playerCard.update();

        moveButtons.removeAll();
        Move[] moves = battle.getPlayer().getMoves();
        boolean hasUsableMove = false;

        for (Move move : moves) {
            if (move.hasPP()) hasUsableMove = true;
        }

        if (hasUsableMove) {
            moveButtons.setLayout(new GridLayout(2, 2, 10, 10));
            for (Move move : moves) {
                JButton button = new JButton(moveButtonText(move));
                Theme.styleButton(button, Theme.PRIMARY);
                button.setFont(Theme.BODY_FONT.deriveFont(Font.PLAIN, 14f));

                boolean usable = !battle.isOver() && move.hasPP();
                button.setEnabled(usable);
                if (!usable) Theme.styleDisabledButton(button);

                button.addActionListener(event -> play(move));
                moveButtons.add(button);
            }
        } else {
            // One wide button instead of a 2x2 grid with a single small button.
            moveButtons.setLayout(new GridLayout(1, 1));
            JButton fallback = new JButton("Fallback Attack (unlimited)");
            Theme.styleButton(fallback, Theme.ACCENT);
            fallback.setForeground(new Color(50, 36, 0));   // dark text on the gold button
            fallback.setEnabled(!battle.isOver());
            if (battle.isOver()) Theme.styleDisabledButton(fallback);
            fallback.addActionListener(event -> play(battle.getFallbackMove()));
            moveButtons.add(fallback);
        }

        revalidate();
        repaint();
    }

    /** Two centred lines: the move name in bold, and "PP 12 / 15" below it. */
    private String moveButtonText(Move move) {
        return "<html><center><b>" + move.getName() + "</b><br>"
                + "PP " + move.getCurrentPP() + " / " + move.getMaxPP()
                + "</center></html>";
    }

    /** One click plays one complete turn. */
    private void play(Move move) {
        battle.playTurn(move);
        messages.setText(String.join("\n", battle.getLastMessages()));
        updateScreen();

        if (battle.isOver()) {
            JOptionPane.showMessageDialog(this,
                    battle.getWinner().getName() + " won the battle!");
            returnToMenu.run();
        }
    }
}
