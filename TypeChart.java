package creaturebattle;

/** Stores type effectiveness in a table rather than a long chain of if statements. */
public class TypeChart {

    private static final String[] TYPES = {"Fire", "Water", "Grass"};

    // Rows = move type. Columns = target creature type.
    private static final double[][] MULTIPLIERS = {
            {1.0, 0.5, 2.0},
            {2.0, 1.0, 0.5},
            {0.5, 2.0, 1.0}
    };

    public static double getMultiplier(String moveType, String targetType) {
        int row = findType(moveType);
        int column = findType(targetType);
        if (row == -1 || column == -1) return 1.0;
        return MULTIPLIERS[row][column];
    }

    public static String[] getTypes() {
        return TYPES.clone();
    }

    public static boolean isValidType(String type) {
        return findType(type) != -1;
    }

    private static int findType(String type) {
        if (type == null) return -1;
        for (int i = 0; i < TYPES.length; i++) {
            if (TYPES[i].equalsIgnoreCase(type)) return i;
        }
        return -1;
    }
}
