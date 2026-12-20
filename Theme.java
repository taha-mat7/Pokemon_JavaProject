package creaturebattle;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * One place for every colour, font and small styling helper used by the screens.
 * If you want to change the look of the whole game, you only change this file.
 * It only has static members, so it is never instantiated (private constructor).
 */
public class Theme {

    // ---------- Colours ----------
    public static final Color BG_TOP = new Color(30, 34, 74);        // top of the gradient background
    public static final Color BG_BOTTOM = new Color(12, 14, 32);     // bottom of the gradient background
    public static final Color CARD = new Color(38, 44, 92);          // fill of the rounded cards
    public static final Color CARD_BORDER = new Color(82, 94, 160);  // outline of the cards
    public static final Color INPUT_BG = new Color(20, 24, 54);      // text fields, combo boxes, log

    public static final Color TEXT = new Color(240, 242, 255);       // normal text
    public static final Color TEXT_MUTED = new Color(164, 172, 214); // secondary text
    public static final Color ACCENT = new Color(255, 200, 70);      // gold: titles and highlights

    public static final Color PRIMARY = new Color(92, 106, 235);     // main buttons
    public static final Color SUCCESS = new Color(40, 167, 105);     // "Create" button
    public static final Color NEUTRAL = new Color(70, 78, 130);      // secondary buttons
    public static final Color DISABLED = new Color(50, 54, 86);      // disabled button background
    public static final Color DISABLED_TEXT = new Color(125, 130, 165);

    public static final Color FIRE = new Color(235, 90, 50);
    public static final Color WATER = new Color(60, 140, 235);
    public static final Color GRASS = new Color(70, 175, 90);

    // ---------- Fonts ("SansSerif" and "Monospaced" exist on every computer) ----------
    public static final Font TITLE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 56);
    public static final Font HEADING_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font BUTTON_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    public static final Font BODY_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    public static final Font LOG_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    // Paths already reported in the console (so each picture is announced only once per run).
    private static final Set<String> reportedSprites = new HashSet<>();

    private Theme() {
        // Utility class: nobody should write "new Theme()".
    }

    /**
     * Called once at start-up. It switches to the cross-platform ("Metal") look so the colours
     * we set are really used (the native Windows/macOS look ignores button colours), and it
     * colours the pop-up dialogs (JOptionPane) to match the game.
     */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception exception) {
            // If it fails, the game still works with the default look.
        }
        // Dark panels with light text everywhere, so pop-up dialogs and the file chooser
        // (which are built from ordinary panels and labels) stay readable and match the game.
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Panel.background", CARD);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("ScrollBar.thumb", CARD_BORDER);
        UIManager.put("ScrollBar.thumbShadow", CARD_BORDER);
        UIManager.put("ScrollBar.thumbHighlight", CARD_BORDER);
        UIManager.put("ScrollBar.track", INPUT_BG);
    }

    // ---------- Small factories and helpers ----------

    /** A label already coloured for the dark background. */
    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BODY_FONT);
        label.setForeground(TEXT);
        return label;
    }

    /** Gives a button the flat coloured look used everywhere in the game. */
    public static void styleButton(JButton button, Color background) {
        button.setFont(BUTTON_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Grey look for a button that cannot be clicked (for example a move with 0 PP). */
    public static void styleDisabledButton(JButton button) {
        button.setBackground(DISABLED);
        button.setForeground(DISABLED_TEXT);
        button.setCursor(Cursor.getDefaultCursor());
    }

    /** The colour that represents a creature or move type. Unknown types are grey. */
    public static Color typeColor(String type) {
        if ("Fire".equalsIgnoreCase(type)) return FIRE;
        if ("Water".equalsIgnoreCase(type)) return WATER;
        if ("Grass".equalsIgnoreCase(type)) return GRASS;
        return NEUTRAL;
    }

    /** A small coloured tag such as [FIRE]. */
    public static JLabel typeBadge(String type) {
        JLabel badge = new JLabel(type.toUpperCase());
        badge.setFont(SMALL_FONT);
        badge.setForeground(Color.WHITE);
        badge.setBackground(typeColor(type));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        return badge;
    }

    /** The colour of a status chip. */
    public static Color statusColor(StatusEffect.Kind kind) {
        if (kind == StatusEffect.Kind.POISON) return new Color(150, 80, 200);
        if (kind == StatusEffect.Kind.PARALYSIS) return new Color(200, 140, 0);
        return new Color(200, 90, 90);   // WEAKEN
    }

    /** Green when healthy, yellow when hurt, red when almost fainted. */
    public static Color hpColor(int currentHp, int maxHp) {
        double fraction = (double) currentHp / maxHp;
        if (fraction > 0.5) return new Color(60, 200, 110);
        if (fraction > 0.2) return new Color(240, 190, 40);
        return new Color(230, 70, 70);
    }

    /**
     * Finds a project file such as "sprites/diego.png".
     * 1) first the normal way: relative to the folder the program was started from;
     * 2) if that fails, the same relative path is tried in the parent folders of the working
     *    directory and of the compiled classes, and in the folders directly inside them (so it
     *    still works if the IDE starts the program from a sub-folder or from the folder ABOVE the project).
     * Returns null when the file cannot be found anywhere.
     */
    public static File findFile(String path) {
        File direct = new File(path);
        if (direct.exists()) return direct;

        List<File> starts = new ArrayList<>();
        starts.add(new File(System.getProperty("user.dir")));   // where the program was started
        try {
            // where the compiled .class files live (inside the project, e.g. the "out" folder)
            starts.add(new File(Theme.class.getProtectionDomain().getCodeSource().getLocation().toURI()));
        } catch (Exception exception) {
            // not available: ignore and use only the working directory
        }

        for (File start : starts) {
            File folder = start.getAbsoluteFile();
            for (int level = 0; level < 5 && folder != null; level++) {   // walk up at most 5 folders
                File candidate = new File(folder, path);
                if (candidate.exists()) return candidate;

                // Also look one level DOWN: the project may sit inside a folder of the same
                // repository (for example repo/CreatureBattle_GUI/sprites/...).
                File[] children = folder.listFiles();
                if (children != null) {
                    for (File child : children) {
                        if (child.isDirectory()) {
                            File inside = new File(child, path);
                            if (inside.exists()) return inside;
                        }
                    }
                }
                folder = folder.getParentFile();
            }
        }
        return null;
    }

    /**
     * Loads an image file and shrinks it to fit in a size x size box, keeping its proportions.
     * Returns null when the path is empty, the file is missing or it is not a readable image.
     * When something goes wrong it prints the reason in the console, so a missing picture
     * is no longer a silent problem.
     */
    public static ImageIcon loadSprite(String path, int size) {
        if (path == null || path.isEmpty()) {
            System.err.println("[Sprite] This creature has no image path saved.");
            return null;
        }
        File file = findFile(path);
        if (file == null) {
            System.err.println("[Sprite] File not found: " + path
                    + "  (looked from working directory: " + System.getProperty("user.dir") + ")");
            return null;
        }

        // Tell the user EXACTLY which file is being used: this is the file to edit or replace.
        if (reportedSprites.add(file.getAbsolutePath())) {
            System.out.println("[Sprite] " + path + "  ->  " + file.getAbsolutePath());
        }

        ImageIcon original = new ImageIcon(file.getPath());
        int width = original.getIconWidth();
        int height = original.getIconHeight();
        if (width <= 0 || height <= 0) {
            System.err.println("[Sprite] Not a readable image: " + file.getAbsolutePath());
            return null;
        }

        double scale = (double) size / Math.max(width, height);
        int newWidth = (int) Math.round(width * scale);
        int newHeight = (int) Math.round(height * scale);
        Image scaled = original.getImage().getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
