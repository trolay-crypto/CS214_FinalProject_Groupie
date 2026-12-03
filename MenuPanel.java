package gui;

import exceptions.DuplicateIdException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.MenuItem;
import model.Order;
import storage.MenuStore;
import storage.OrderStore;

/** Screen 1: manage the menu (add, view, search, edit, delete). */
public class MenuPanel extends JPanel {

    private final MenuStore menuStore;
    private final OrderStore orderStore;
    private final JTextField searchField = new JTextField(14);
    private final DefaultTableModel tableModel =
            GuiUtil.readOnlyModel("ID", "Type", "Name", "Price", "Available", "Detail");
    private final JTable menuTable = new JTable(tableModel);

    /**
     * Builds the screen.
     * @param menuStore where menu items are kept
     * @param orderStore where orders are kept (used to protect items that were ordered)
     */
    public MenuPanel(MenuStore menuStore, OrderStore orderStore) {
        this.menuStore = menuStore;
        this.orderStore = orderStore;
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Show All");
        top.add(new JLabel("Search by ID, type, or name:"));
        top.add(searchField);
        top.add(searchButton);
        top.add(clearButton);
        add(top, BorderLayout.NORTH);

        menuTable.setAutoCreateRowSorter(true);
        add(new JScrollPane(menuTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Item");
        JButton editButton = new JButton("Edit Selected");
        JButton toggleButton = new JButton("Toggle Available");
        JButton deleteButton = new JButton("Delete Selected");
        bottom.add(addButton);
        bottom.add(editButton);
        bottom.add(toggleButton);
        bottom.add(deleteButton);
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        clearButton.addActionListener(e -> { searchField.setText(""); refresh(); });
        addButton.addActionListener(e -> addItem());
        editButton.addActionListener(e -> editItem());
        toggleButton.addActionListener(e -> toggleItem());
        deleteButton.addActionListener(e -> deleteItem());
        refresh();
    }

    /** Reloads the table from the store, applying the search text. */
    public void refresh() {
        tableModel.setRowCount(0);
        String key = searchField.getText().trim().toLowerCase();
        for (MenuItem item : menuStore.findAll()) {
            String text = (item.getId() + " " + item.getType() + " " + item.getName()).toLowerCase();
            if (key.isEmpty() || text.contains(key)) {
                tableModel.addRow(new Object[]{item.getId(), item.getType(), item.getName(),
                        String.format("%.2f", item.computePrice()), item.isAvailable() ? "Yes" : "No",
                        item.getExtraHint() + ": " + item.getExtra()});
            }
        }
    }

    private void addItem() {
        MenuItem item = ItemDialog.show(this, null);
        if (item == null) return;
        try {
            menuStore.add(item);
            save();
        } catch (DuplicateIdException ex) {
            GuiUtil.error(this, ex.getMessage());
        }
        refresh();
    }

    private MenuItem selectedItem() {
        String id = GuiUtil.selectedId(menuTable, tableModel);
        if (id == null) {
            GuiUtil.error(this, "Please select an item in the table first.");
            return null;
        }
        return menuStore.find(id);
    }

    private void editItem() {
        MenuItem item = selectedItem();
        if (item == null) return;
        if (ItemDialog.show(this, item) != null) {
            save();
            refresh();
        }
    }

    private void toggleItem() {
        MenuItem item = selectedItem();
        if (item == null) return;
        item.setAvailable(!item.isAvailable());
        save();
        refresh();
    }

    private void deleteItem() {
        MenuItem item = selectedItem();
        if (item == null) return;
        for (Order order : orderStore.findAll()) {
            if (order.containsItem(item.getId())) {
                GuiUtil.error(this, "\"" + item.getName() + "\" is used in order " + order.getOrderId()
                        + " and cannot be deleted. Use Toggle Available instead.");
                return;
            }
        }
        if (GuiUtil.confirm(this, "Delete \"" + item.getName() + "\"?")) {
            menuStore.remove(item.getId());
            save();
            refresh();
        }
    }

    private void save() {
        try {
            menuStore.save();
        } catch (IOException ex) {
            GuiUtil.error(this, "The menu could not be saved to the file. Please check the data folder.");
        }
    }
}
