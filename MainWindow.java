package gui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import storage.MenuStore;
import storage.OrderStore;

/** The main window. It only holds the three screens as tabs. */
public class MainWindow extends JFrame {

    /**
     * Builds the window with its three screens.
     * @param menuStore where menu items are kept
     * @param orderStore where orders are kept
     */
    public MainWindow(MenuStore menuStore, OrderStore orderStore) {
        super("Canteen Ordering System");
        MenuPanel menuPanel = new MenuPanel(menuStore, orderStore);
        OrderPanel orderPanel = new OrderPanel(menuStore, orderStore);
        HistoryPanel historyPanel = new HistoryPanel(orderStore);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Menu", menuPanel);
        tabs.addTab("New Order", orderPanel);
        tabs.addTab("Order History", historyPanel);
        tabs.addChangeListener(e -> {
            menuPanel.refresh();
            orderPanel.refresh();
            historyPanel.refresh();
        });

        add(tabs);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 520);
        setLocationRelativeTo(null);
    }
}
