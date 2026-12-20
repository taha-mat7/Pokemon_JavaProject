package creaturebattle;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.ImageIcon;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Main application window. It owns the creature collection and opens the game's screens. */
public class GameWindow {

    private final JFrame frame;
    private final List<Creature> creatures;

    public GameWindow() {
        frame = new JFrame("NovaMan - Creature Battle");
        frame.setSize(820, 700);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        creatures = loadCreatures();
    }

    /** Load saved creatures. On the first run, create and save the six demo creatures. */
    private List<Creature> loadCreatures() {
        try {
            List<Creature> savedCreatures = SaveManager.load();
            if (!savedCreatures.isEmpty()) return new ArrayList<>(savedCreatures);

            List<Creature> startingCreatures = DemoCreatures.createAll();
            SaveManager.save(startingCreatures);
            return startingCreatures;

        } catch (IOException exception) {
            JOptionPane.showMessageDialog(null,
                    "The save file could not be read. The game will start with the default creatures.\n"
                            + exception.getMessage(),
                    "Save file problem", JOptionPane.WARNING_MESSAGE);

            List<Creature> startingCreatures = DemoCreatures.createAll();
            try {
                SaveManager.save(startingCreatures);
            } catch (IOException saveException) {
                JOptionPane.showMessageDialog(null,
                        "The default creatures could not be saved. " + saveException.getMessage());
            }
            return startingCreatures;
        }
    }

    /** Displays the main menu. */
    public void showMenu() {
        GradientPanel panel = new GradientPanel(Theme.BG_TOP, Theme.BG_BOTTOM);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(30, 60, 24, 60));

        JLabel title = new JLabel("NOVAMAN", JLabel.CENTER);
        title.setFont(Theme.TITLE_FONT);
        title.setForeground(Theme.ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Creature Battle Arena", JLabel.CENTER);
        subtitle.setFont(Theme.HEADING_FONT);
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton randomBattle = createMenuButton("Random Battle", Theme.PRIMARY);
        randomBattle.addActionListener(event -> startRandomBattle());

        JButton customBattle = createMenuButton("Custom Battle", Theme.PRIMARY);
        customBattle.addActionListener(event -> startCustomBattle());

        JButton newCreature = createMenuButton("Create a Creature", Theme.SUCCESS);
        newCreature.addActionListener(event -> showNewCreatureScreen());

        JButton credits = createMenuButton("Credits", Theme.NEUTRAL);
        credits.addActionListener(event -> JOptionPane.showMessageDialog(frame,
                "Creature Battle Game\nNOVA IMS - Computation III"));

        JLabel footer = new JLabel("NOVA IMS - Computation III", JLabel.CENTER);
        footer.setFont(Theme.BODY_FONT);
        footer.setForeground(Theme.TEXT_MUTED);
        footer.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Glue = flexible empty space (keeps the content vertically centred).
        // Strut = fixed empty space.
        panel.add(Box.createVerticalGlue());
        panel.add(title);
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(26));
        panel.add(createShowcase());
        panel.add(Box.createVerticalStrut(30));
        panel.add(randomBattle);
        panel.add(Box.createVerticalStrut(12));
        panel.add(customBattle);
        panel.add(Box.createVerticalStrut(12));
        panel.add(newCreature);
        panel.add(Box.createVerticalStrut(12));
        panel.add(credits);
        panel.add(Box.createVerticalGlue());
        panel.add(footer);

        frame.setContentPane(panel);
        frame.setVisible(true);
        frame.revalidate();
        frame.repaint();
    }

    /** Creates one menu button with the same size and look as the others. */
    private JButton createMenuButton(String text, java.awt.Color color) {
        JButton button = new JButton(text);
        Theme.styleButton(button, color);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setPreferredSize(new Dimension(320, 50));
        button.setMaximumSize(new Dimension(320, 50));
        return button;
    }

    /** A row with the sprites of the first six creatures, each in a card outlined in its type colour. */
    private JPanel createShowcase() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);

        int shown = Math.min(creatures.size(), 6);
        for (int i = 0; i < shown; i++) {
            Creature creature = creatures.get(i);
            ImageIcon icon = Theme.loadSprite(creature.getSpritePath(), 72);
            if (icon == null) continue;   // no image: skip this creature

            JLabel picture = new JLabel(icon);
            picture.setToolTipText(creature.getName() + " (" + creature.getType() + ")");

            CardPanel card = new CardPanel(new BorderLayout(), Theme.CARD, Theme.typeColor(creature.getType()));
            card.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
            card.add(picture, BorderLayout.CENTER);
            row.add(card);
        }
        // Without this, BoxLayout would stretch the row vertically and push the buttons down.
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private void startRandomBattle() {
        if (creatures.size() < 2) {
            JOptionPane.showMessageDialog(frame, "You need at least two creatures to battle.");
            return;
        }

        Random random = new Random();
        Creature player = creatures.get(random.nextInt(creatures.size()));
        Creature enemy = creatures.get(random.nextInt(creatures.size() - 1));
        if (enemy == player) enemy = creatures.get(creatures.size() - 1);
        showBattle(player, enemy);
    }

    private void startCustomBattle() {
        if (creatures.size() < 2) {
            JOptionPane.showMessageDialog(frame, "You need at least two creatures to battle.");
            return;
        }

        String[] names = new String[creatures.size()];
        for (int i = 0; i < creatures.size(); i++) {
            names[i] = creatures.get(i).getName();
        }

        String playerName = (String) JOptionPane.showInputDialog(frame,
                "Choose your creature:", "Custom Battle", JOptionPane.QUESTION_MESSAGE,
                null, names, names[0]);
        if (playerName == null) return;

        String enemyName = (String) JOptionPane.showInputDialog(frame,
                "Choose the enemy:", "Custom Battle", JOptionPane.QUESTION_MESSAGE,
                null, names, names[1]);
        if (enemyName == null) return;

        if (playerName.equals(enemyName)) {
            JOptionPane.showMessageDialog(frame, "Choose two different creatures.");
            return;
        }

        showBattle(findCreature(playerName), findCreature(enemyName));
    }

    private void showNewCreatureScreen() {
        frame.setContentPane(new NewCreaturePanel(creatures, this::showMenu));
        frame.revalidate();
        frame.repaint();
    }

    private Creature findCreature(String name) {
        for (Creature creature : creatures) {
            if (creature.getName().equals(name)) return creature;
        }
        return null;
    }

    private void showBattle(Creature player, Creature enemy) {
        Battle battle = new SingleBattle(player, enemy);
        frame.setContentPane(new BattlePanel(battle, this::saveAndShowMenu));
        frame.revalidate();
        frame.repaint();
    }

    /** Save levels after a battle, then return to the menu. */
    private void saveAndShowMenu() {
        try {
            SaveManager.save(creatures);
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(frame,
                    "Could not save the creatures: " + exception.getMessage(),
                    "Save error", JOptionPane.ERROR_MESSAGE);
        }
        showMenu();
    }
}
