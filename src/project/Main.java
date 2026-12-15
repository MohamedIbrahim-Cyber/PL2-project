package src.project;

import java.awt.GraphicsEnvironment;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point of the program: prepares the data files and opens the login screen.
 *
 * This is the only class with a main method. Run it from the repository root with
 *
 *     java -cp build src.project.Main
 *
 * "java -cp build src.project.Main --demo" runs the old console demo
 * (Mavenproject1.runDemo) instead of the GUI.
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            Mavenproject1.runDemo();
            return;
        }

        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("This program opens a window, and no screen is available here.");
            System.out.println("Run it on a desktop, or run: java -cp build src.project.Main --demo");
            return;
        }

        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }

        // Creates the data folder and its five files, and writes the demo data
        // (the default admin, an employee, two customers, products, categories, orders)
        // when a file is still empty.
        FileManager.initFiles();
        System.out.println("Data folder: " + FileManager.getDataDir().getAbsolutePath());

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
