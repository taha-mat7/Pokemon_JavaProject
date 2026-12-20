// FILE 14 of 14 - the entry point, but the FIRST file the program runs.
// ROLE: starts the program. The guidelines REQUIRE this exact class name.
// CONCEPTS: static main method, creating an object, lambda.

package creaturebattle;

import javax.swing.SwingUtilities;

public class ArenaLauncher {

    // "main" is where Java starts. public static void main(String[] args) is always written exactly like this.
    public static void main(String[] args) {
        // Swing windows must be created on Swing's own thread (the "event dispatch thread").
        // invokeLater schedules our code there. "() -> {...}" is a LAMBDA: a block of code with no parameters.
        SwingUtilities.invokeLater(() -> {
            Theme.install();                        // apply the game's look (colours, dialogs) before any window exists
            GameWindow window = new GameWindow();   // object creation: builds frame + the 6 creatures
            window.showMenu();                      // shows the menu
        });
    }
}
