package creaturebattle;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

/**
 * The card that shows ONE creature during a battle: sprite, name, type, level, HP bar,
 * stats and active statuses. BattlePanel creates two of them (enemy and player), so the
 * drawing code is written once. It only READS the creature; it never changes it.
 */
public class CreatureCard extends CardPanel {

    private static final long serialVersionUID = 1L;

    private final Creature creature;
    private final JLabel levelLabel = Theme.label("");
    private final JProgressBar hpBar = new JProgressBar();
    private final JLabel hpText = new JLabel("", JLabel.LEFT);
    private final JLabel statsLabel = new JLabel();
    private final JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

    public CreatureCard(Creature creature, String sideLabel) {
        super(new BorderLayout(16, 0));
        this.creature = creature;

        // ----- Left: the sprite -----
        JLabel sprite = new JLabel("", JLabel.CENTER);
        sprite.setPreferredSize(new Dimension(104, 104));
        ImageIcon icon = Theme.loadSprite(creature.getSpritePath(), 96);
        if (icon != null) {
            sprite.setIcon(icon);
        } else {
            sprite.setText("No sprite");
            sprite.setForeground(Theme.TEXT_MUTED);
        }
        add(sprite, BorderLayout.WEST);

        // ----- Right: the information, stacked vertically -----
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        // Row 1: YOU/ENEMY, name, type badge, level
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));   // 0 gap: spacing comes from struts
        titleRow.setOpaque(false);
        JLabel side = new JLabel(sideLabel);
        side.setFont(Theme.SMALL_FONT);
        side.setForeground(Theme.ACCENT);
        JLabel name = new JLabel(creature.getName());
        name.setFont(Theme.HEADING_FONT);
        name.setForeground(Theme.TEXT);
        levelLabel.setForeground(Theme.TEXT_MUTED);
        titleRow.add(side);
        titleRow.add(Box.createHorizontalStrut(8));   // strut = fixed empty gap
        titleRow.add(name);
        titleRow.add(Box.createHorizontalStrut(8));
        titleRow.add(Theme.typeBadge(creature.getType()));
        titleRow.add(Box.createHorizontalStrut(8));
        titleRow.add(levelLabel);

        // Row 2: "HP", the bar, and "35 / 40"
        JPanel hpRow = new JPanel(new BorderLayout(8, 0));
        hpRow.setOpaque(false);
        JLabel hpTitle = new JLabel("HP");
        hpTitle.setFont(Theme.SMALL_FONT);
        hpTitle.setForeground(Theme.TEXT_MUTED);
        hpBar.setBorderPainted(false);
        hpBar.setBackground(Theme.INPUT_BG);
        hpBar.setPreferredSize(new Dimension(100, 16));
        hpText.setFont(Theme.BOLD_FONT);
        hpText.setForeground(Theme.TEXT);
        hpText.setPreferredSize(new Dimension(84, 18));   // fixed width so the bar does not jump
        hpRow.add(hpTitle, BorderLayout.WEST);
        hpRow.add(hpBar, BorderLayout.CENTER);
        hpRow.add(hpText, BorderLayout.EAST);

        // Row 3: stats. Row 4: status chips.
        statsLabel.setFont(Theme.BODY_FONT);
        statsLabel.setForeground(Theme.TEXT_MUTED);
        statusRow.setOpaque(false);

        // BoxLayout aligns by "alignmentX": make every row left-aligned.
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        hpRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        info.add(titleRow);
        info.add(Box.createVerticalStrut(8));
        info.add(hpRow);
        info.add(Box.createVerticalStrut(8));
        info.add(statsLabel);
        info.add(Box.createVerticalStrut(6));
        info.add(statusRow);
        add(info, BorderLayout.CENTER);

        update();
    }

    /** Redraws everything that changes during a battle. BattlePanel calls it after every turn. */
    public void update() {
        levelLabel.setText("Lv. " + creature.getLevel());

        int maxHp = creature.getMaxHp();
        int hp = creature.getCurrentHp();
        hpBar.setMaximum(maxHp);
        hpBar.setValue(hp);
        hpBar.setForeground(Theme.hpColor(hp, maxHp));
        hpText.setText(creature.isFainted() ? "FAINTED" : hp + " / " + maxHp);

        statsLabel.setText("ATK " + creature.getAttack()
                + "      DEF " + creature.getDefense()
                + "      SPD " + creature.getSpeed());

        // Rebuild the status chips from scratch each time.
        statusRow.removeAll();
        List<ActiveStatus> statuses = creature.getStatuses();
        if (statuses.isEmpty()) {
            statusRow.add(createChip("No status effects", null));
        } else {
            for (ActiveStatus status : statuses) {
                String text = status.getEffect().getName() + "  " + status.getActionsLeft();
                statusRow.add(createChip(text, Theme.statusColor(status.getEffect().getKind())));
                statusRow.add(Box.createHorizontalStrut(6));
            }
        }
        statusRow.revalidate();
        statusRow.repaint();
    }

    /** A small label. With a colour it looks like a chip; with null it is plain muted text. */
    private JLabel createChip(String text, Color background) {
        JLabel chip = new JLabel(text);
        chip.setFont(Theme.SMALL_FONT);
        if (background == null) {
            chip.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 10));    // plain text: no left padding
            chip.setForeground(Theme.TEXT_MUTED);
        } else {
            chip.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));   // same height as the plain one
            chip.setForeground(Color.WHITE);
            chip.setBackground(background);
            chip.setOpaque(true);
        }
        return chip;
    }
}
