package creaturebattle;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;

/** Saves and loads the creature collection using a simple text file. */
public class SaveManager {

    private static final Path SAVE_FILE = Paths.get("data", "creatures.txt");
    private static final String SAVE_HEADER = "NOVAMAN_SAVE_V1";

    /** Returns an empty list when the game has not been saved before. */
    public static List<Creature> load() throws IOException {
        List<Creature> creatures = new ArrayList<>();
        if (!Files.exists(SAVE_FILE)) return creatures;

        List<String> lines = Files.readAllLines(SAVE_FILE, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.trim().isEmpty() || line.equals(SAVE_HEADER)) continue;
            try {
                creatures.add(readCreature(line));
            } catch (RuntimeException exception) {
                throw new IOException("The save file contains invalid creature data.", exception);
            }
        }
        return creatures;
    }

    /** Saves all creatures, including their levels and move definitions. */
    public static void save(List<Creature> creatures) throws IOException {
        Files.createDirectories(SAVE_FILE.getParent());

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(SAVE_FILE, StandardCharsets.UTF_8))) {
            writer.println(SAVE_HEADER);
            for (Creature creature : creatures) {
                writer.println(writeCreature(creature));
            }
            if (writer.checkError()) {
                throw new IOException("The save file could not be written.");
            }
        }

        if (Files.exists(SAVE_FILE) && Files.size(SAVE_FILE) == 0) {
            throw new IOException("The save file could not be written.");
        }
    }

    /** Copies an image into the game's sprites folder and returns its relative path. */
    public static String copySprite(Path source, String creatureName) throws IOException {
        if (source == null || !Files.exists(source)) {
            throw new IOException("The selected image could not be found.");
        }

        Path spriteFolder = Paths.get("sprites");
        Files.createDirectories(spriteFolder);

        String originalName = source.getFileName().toString();
        int dot = originalName.lastIndexOf('.');
        String extension = dot >= 0 ? originalName.substring(dot).toLowerCase(Locale.ROOT) : ".png";
        if (!extension.matches("\\.[a-z0-9]{1,5}")) extension = ".png";

        String safeName = creatureName.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        if (safeName.isEmpty()) safeName = "creature";

        Path destination = spriteFolder.resolve(safeName + extension);
        int copyNumber = 2;
        while (Files.exists(destination)) {
            destination = spriteFolder.resolve(safeName + "-" + copyNumber + extension);
            copyNumber++;
        }

        Files.copy(source, destination);
        return "sprites/" + destination.getFileName();
    }

    private static String writeCreature(Creature creature) {
        List<String> fields = new ArrayList<>();

        fields.add(encode(creature.getName()));
        fields.add(encode(creature.getType()));
        fields.add(String.valueOf(creature.getBaseHp()));
        fields.add(String.valueOf(creature.getHpGrowth()));
        fields.add(String.valueOf(creature.getBaseAttack()));
        fields.add(String.valueOf(creature.getAttackGrowth()));
        fields.add(String.valueOf(creature.getBaseDefense()));
        fields.add(String.valueOf(creature.getDefenseGrowth()));
        fields.add(String.valueOf(creature.getBaseSpeed()));
        fields.add(String.valueOf(creature.getSpeedGrowth()));
        fields.add(String.valueOf(creature.getLevel()));
        fields.add(encode(creature.getSpritePath()));

        for (Move move : creature.getMoves()) {
            fields.add(encode(writeMove(move)));
        }

        return String.join("|", fields);
    }

    private static Creature readCreature(String line) {
        String[] fields = line.split("\\|", -1);
        if (fields.length != 16) {
            throw new IllegalArgumentException("A creature record must contain 16 fields.");
        }

        Move[] moves = new Move[4];
        for (int i = 0; i < 4; i++) {
            moves[i] = readMove(decode(fields[12 + i]));
        }

        return new Creature(
                decode(fields[0]), decode(fields[1]),
                Integer.parseInt(fields[2]), Integer.parseInt(fields[3]),
                Integer.parseInt(fields[4]), Integer.parseInt(fields[5]),
                Integer.parseInt(fields[6]), Integer.parseInt(fields[7]),
                Integer.parseInt(fields[8]), Integer.parseInt(fields[9]),
                Integer.parseInt(fields[10]), moves, decode(fields[11]));
    }

    private static String writeMove(Move move) {
        if (move instanceof DamageMove) {
            DamageMove damageMove = (DamageMove) move;
            return "D;" + encode(damageMove.getName()) + ";" + damageMove.getMaxPP()
                    + ";" + encode(damageMove.getType()) + ";" + damageMove.getPower();
        }

        if (move instanceof HealingMove) {
            HealingMove healingMove = (HealingMove) move;
            return "H;" + encode(healingMove.getName()) + ";" + healingMove.getMaxPP()
                    + ";" + healingMove.getHealingAmount();
        }

        if (move instanceof StatusMove) {
            StatusMove statusMove = (StatusMove) move;
            return "S;" + encode(statusMove.getName()) + ";" + statusMove.getMaxPP()
                    + ";" + statusMove.getEffect().getKind().name();
        }

        throw new IllegalArgumentException("Unknown move type: " + move.getClass().getSimpleName());
    }

    private static Move readMove(String moveText) {
        String[] parts = moveText.split(";", -1);
        String moveKind = parts[0];
        String name = decode(parts[1]);
        int pp = Integer.parseInt(parts[2]);

        if (moveKind.equals("D") && parts.length == 5) {
            return new DamageMove(name, decode(parts[3]), Integer.parseInt(parts[4]), pp);
        }
        if (moveKind.equals("H") && parts.length == 4) {
            return new HealingMove(name, Integer.parseInt(parts[3]), pp);
        }
        if (moveKind.equals("S") && parts.length == 4) {
            StatusEffect.Kind kind = StatusEffect.Kind.valueOf(parts[3]);
            return new StatusMove(name, StatusEffect.fromKind(kind), pp);
        }

        throw new IllegalArgumentException("Unknown saved move format.");
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
