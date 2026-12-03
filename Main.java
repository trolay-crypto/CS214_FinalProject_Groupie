import gui.GuiUtil;
import gui.MainWindow;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;
import storage.FileMenuStore;
import storage.FileOrderStore;
import storage.MenuStore;
import storage.OrderStore;

/** Starts the Canteen Ordering System. Run it from the project folder so data/ is found. */
public class Main {

    /**
     * Loads the data files and opens the main window.
     * @param args not used
     */
    public static void main(String[] args) {
        MenuStore menuStore = new FileMenuStore(Path.of("data", "menu.csv"));
        OrderStore orderStore = new FileOrderStore(Path.of("data", "orders.csv"), menuStore);
        List<String> problems = new ArrayList<>();
        try {
            problems.addAll(menuStore.load());
            problems.addAll(orderStore.load());
        } catch (IOException e) {
            problems.add("A data file could not be read: " + e.getMessage());
        }
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow(menuStore, orderStore);
            window.setVisible(true);
            if (!problems.isEmpty()) {
                GuiUtil.info(window, "Some lines in the data files were damaged and were skipped:\n\n"
                        + String.join("\n", problems));
            }
        });
    }
}
