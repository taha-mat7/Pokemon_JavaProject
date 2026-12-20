package creaturebattle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Screen where the user designs a new creature. */
public class NewCreaturePanel extends GradientPanel {

    private static final long serialVersionUID = 1L;

    private final List<Creature> creatures;
    private final Runnable returnToMenu;

    private final JTextField nameField = new JTextField(18);
    private final JComboBox<String> typeBox = new JComboBox<>(TypeChart.getTypes());

    private final JSpinner baseHp = numberSpinner(40, 1);
    private final JSpinner hpGrowth = numberSpinner(4, 0);
    private final JSpinner baseAttack = numberSpinner(12, 1);
    private final JSpinner attackGrowth = numberSpinner(2, 0);
    private final JSpinner baseDefense = numberSpinner(10, 1);
    private final JSpinner defenseGrowth = numberSpinner(2, 0);
    private final JSpinner baseSpeed = numberSpinner(12, 1);
    private final JSpinner speedGrowth = numberSpinner(2, 0);

    private final List<JComboBox<String>> moveBoxes = new ArrayList<>();
    private final JLabel spriteLabel = new JLabel("No image selected");
    private final JLabel spritePreview = new JLabel("", JLabel.CENTER);   // small picture of the chosen image
    private Path selectedSprite;

    public NewCreaturePanel(List<Creature> creatures, Runnable returnToMenu) {
        super(Theme.BG_TOP, Theme.BG_BOTTOM);   // GradientPanel draws the background
        this.creatures = creatures;
        this.returnToMenu = returnToMenu;

        setLayout(new BorderLayout(10, 12));
        setBorder(BorderFactory.createEmptyBorder(18, 26, 16, 26));

        // The form is a column of cards (sections), one under the other.
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Create a New Creature");
        title.setFont(Theme.HEADING_FONT.deriveFont(28f));
        title.setForeground(Theme.ACCENT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitle = new JLabel("A new creature always starts at Level 1.");
        subtitle.setFont(Theme.BODY_FONT);
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);
        form.add(subtitle);
        form.add(Box.createVerticalStrut(14));

        // ----- Basic information -----
        styleTextField(nameField);
        styleCombo(typeBox);
        JPanel basicInfo = new JPanel(new GridLayout(2, 2, 10, 10));
        basicInfo.add(Theme.label("Creature name"));
        basicInfo.add(nameField);
        basicInfo.add(Theme.label("Type"));
        basicInfo.add(typeBox);
        form.add(createSection("Basic Information", basicInfo));
        form.add(Box.createVerticalStrut(12));

        // ----- Statistics -----
        JPanel statsPanel = new JPanel(new GridLayout(5, 3, 10, 8));
        statsPanel.add(createHeaderLabel("STAT"));
        statsPanel.add(createHeaderLabel("BASE"));
        statsPanel.add(createHeaderLabel("GROWTH PER LEVEL"));
        addStatRow(statsPanel, "HP", baseHp, hpGrowth);
        addStatRow(statsPanel, "ATK", baseAttack, attackGrowth);
        addStatRow(statsPanel, "DEF", baseDefense, defenseGrowth);
        addStatRow(statsPanel, "SPD", baseSpeed, speedGrowth);
        form.add(createSection("Statistics", statsPanel));
        form.add(Box.createVerticalStrut(12));

        // ----- Moves -----
        JPanel movesPanel = new JPanel(new GridLayout(4, 2, 10, 8));
        String[] moveNames = MoveCatalog.getMoveNames();
        String[] suggestedMoves = {"Hot Shot", "Spicy Recovery", "Poison Pepper", "Water Splash"};
        for (int i = 0; i < 4; i++) {
            JComboBox<String> moveBox = new JComboBox<>(moveNames);
            styleCombo(moveBox);
            moveBox.setSelectedItem(suggestedMoves[i]);
            moveBoxes.add(moveBox);
            movesPanel.add(Theme.label("Move " + (i + 1)));
            movesPanel.add(moveBox);
        }
        form.add(createSection("Choose Exactly Four Moves", movesPanel));
        form.add(Box.createVerticalStrut(12));

        // ----- Sprite -----
        JPanel spritePanel = new JPanel(new BorderLayout(14, 0));
        JButton chooseSpriteButton = new JButton("Choose Image...");
        Theme.styleButton(chooseSpriteButton, Theme.PRIMARY);
        chooseSpriteButton.addActionListener(event -> chooseSprite());
        spriteLabel.setFont(Theme.BODY_FONT);
        spriteLabel.setForeground(Theme.TEXT_MUTED);
        spritePreview.setPreferredSize(new Dimension(84, 84));
        spritePreview.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));
        JPanel buttonHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));   // keeps the button at its normal size
        buttonHolder.setOpaque(false);
        buttonHolder.add(chooseSpriteButton);
        spritePanel.add(buttonHolder, BorderLayout.WEST);
        spritePanel.add(spriteLabel, BorderLayout.CENTER);
        spritePanel.add(spritePreview, BorderLayout.EAST);
        form.add(createSection("Creature Sprite", spritePanel));

        // Putting the form in the NORTH of a holder keeps every card at its natural height.
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.add(form, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(holder);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // ----- Buttons -----
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttons.setOpaque(false);
        JButton createButton = new JButton("Create Creature");
        Theme.styleButton(createButton, Theme.SUCCESS);
        createButton.addActionListener(event -> createCreature());
        JButton cancelButton = new JButton("Cancel");
        Theme.styleButton(cancelButton, Theme.NEUTRAL);
        cancelButton.addActionListener(event -> returnToMenu.run());
        buttons.add(createButton);
        buttons.add(cancelButton);
        add(buttons, BorderLayout.SOUTH);
    }

    /** Wraps some form controls in a rounded card with a small gold title. */
    private CardPanel createSection(String title, JPanel content) {
        CardPanel card = new CardPanel(new BorderLayout(0, 10));
        JLabel label = new JLabel(title.toUpperCase());
        label.setFont(Theme.SMALL_FONT);
        label.setForeground(Theme.ACCENT);
        content.setOpaque(false);   // let the card colour show through
        card.add(label, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private JLabel createHeaderLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.SMALL_FONT);
        label.setForeground(Theme.TEXT_MUTED);
        return label;
    }

    private void styleTextField(JTextField field) {
        field.setFont(Theme.BODY_FONT);
        field.setBackground(Theme.INPUT_BG);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.TEXT);   // the blinking cursor
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.CARD_BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    private void styleCombo(JComboBox<String> box) {
        box.setFont(Theme.BODY_FONT);
        box.setBackground(Theme.INPUT_BG);
        box.setForeground(Theme.TEXT);
    }

    private static void styleSpinner(JSpinner spinner) {
        // The number you type lives in a text field inside the spinner's "editor".
        JTextField field = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        field.setFont(Theme.BODY_FONT);
        field.setBackground(Theme.INPUT_BG);
        field.setForeground(Theme.TEXT);
        field.setCaretColor(Theme.TEXT);
        spinner.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER));
    }

    private static JSpinner numberSpinner(int initialValue, int minimum) {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(initialValue, minimum, 9999, 1));
        styleSpinner(spinner);
        return spinner;
    }

    private void addStatRow(JPanel panel, String label, JSpinner base, JSpinner growth) {
        panel.add(Theme.label(label));
        panel.add(base);
        panel.add(growth);
    }

    private void chooseSprite() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a creature image");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Image files (PNG, JPG, GIF)", "png", "jpg", "jpeg", "gif"));

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            selectedSprite = file.toPath();
            spriteLabel.setText(file.getName());
            spritePreview.setIcon(Theme.loadSprite(file.getPath(), 76));   // small preview (null clears it)
        }
    }

    private void createCreature() {
        String name = nameField.getText().trim();
        String type = (String) typeBox.getSelectedItem();

        if (name.isEmpty()) {
            showError("Please enter a creature name.");
            return;
        }

        for (Creature creature : creatures) {
            if (creature.getName().equalsIgnoreCase(name)) {
                showError("A creature with this name already exists.");
                return;
            }
        }

        if (selectedSprite == null) {
            showError("Please choose a sprite image.");
            return;
        }

        Move[] moves = new Move[4];
        try {
            for (int i = 0; i < 4; i++) {
                String moveName = (String) moveBoxes.get(i).getSelectedItem();
                moves[i] = MoveCatalog.createMove(moveName, type);
            }

            String spritePath = SaveManager.copySprite(selectedSprite, name);
            Creature newCreature = new Creature(
                    name, type,
                    value(baseHp), value(hpGrowth),
                    value(baseAttack), value(attackGrowth),
                    value(baseDefense), value(defenseGrowth),
                    value(baseSpeed), value(speedGrowth),
                    1, moves, spritePath);

            creatures.add(newCreature);
            try {
                SaveManager.save(creatures);
            } catch (IOException exception) {
                creatures.remove(newCreature);
                showError("The creature could not be saved. " + exception.getMessage());
                return;
            }

            JOptionPane.showMessageDialog(this,
                    name + " was created successfully!", "Creature Created",
                    JOptionPane.INFORMATION_MESSAGE);
            returnToMenu.run();

        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not create the creature: " + exception.getMessage());
        }
    }

    private int value(JSpinner spinner) {
        return ((Number) spinner.getValue()).intValue();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Check the form", JOptionPane.ERROR_MESSAGE);
    }
}
