// Main.java
// The program STARTS here. Its only job is to open the AgriSync window.

package agrisync;

import agrisync.ui.MainWindow;        // our window class
import javax.swing.SwingUtilities;    // to create the window safely

public class Main {

    // Java always starts running from the main() method
    public static void main(String[] args) {
        // Swing windows must be created on the special GUI thread
        // (Event Dispatch Thread). invokeLater() does that for us.
        // new MainWindow()   -> builds the window
        // setVisible(true)   -> shows it on the screen
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}
