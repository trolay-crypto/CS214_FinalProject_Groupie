package gui;

import exceptions.DuplicateIdException;
import exceptions.ItemUnavailableException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import model.MenuItem;
import model.Order;
import storage.MenuStore;
import storage.OrderStore;

/** Screen 2: build and place a customer order. */
public class OrderPanel extends JPanel {

    private static final double STUDENT_DISCOUNT = 10.0;

    private final MenuStore menuStore;
    private final OrderStore orderStore;
    private Order currentOrder;

    private final JTextField customerField = new JTextField(16);
    private final DefaultTableModel itemModel = GuiUtil.readOnlyModel("ID", "Name", "Type", "Price");
    private final JTable itemTable = new JTable(itemModel);
    private final JSpinner quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 50, 1));
    private final DefaultListModel<String> cartModel = new DefaultListModel<>();
    private final JCheckBox discountBox = new JCheckBox("Student discount (10%)");
    private final JLabel totalLabel = new JLabel("Total: 0.00");

    /**
     * Builds the screen.
     * @param menuStore where menu items are kept
     * @param orderStore where placed orders are kept
     */
    public OrderPanel(MenuStore menuStore, OrderStore orderStore) {
        this.menuStore = menuStore;
        this.orderStore = orderStore;
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Customer name:"));
        top.add(customerField);
        add(top, BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(4, 4));
        left.add(new JLabel("Available items (select one):"), BorderLayout.NORTH);
        itemTable.setAutoCreateRowSorter(true);
        left.add(new JScrollPane(itemTable), BorderLayout.CENTER);
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add to Order");
        addRow.add(new JLabel("Quantity:"));
        addRow.add(quantitySpinner);
        addRow.add(addButton);
        left.add(addRow, BorderLayout.SOUTH);

        JPanel right = new JPanel(new BorderLayout(4, 4));
        right.add(new JLabel("Current order:"), BorderLayout.NORTH);
        right.add(new JScrollPane(new JList<>(cartModel)), BorderLayout.CENTER);
        JPanel summary = new JPanel(new GridLayout(0, 1, 4, 4));
        JButton placeButton = new JButton("Place Order");
        JButton clearButton = new JButton("Clear Order");
        summary.add(discountBox);
        summary.add(totalLabel);
        summary.add(placeButton);
        summary.add(clearButton);
        right.add(summary, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 8, 8));
        center.add(left);
        center.add(right);
        add(center, BorderLayout.CENTER);

        addButton.addActionListener(e -> addToOrder());
        discountBox.addActionListener(e -> updateCart());
        placeButton.addActionListener(e -> placeOrder());
        clearButton.addActionListener(e -> { currentOrder = null; updateCart(); });
        refresh();
    }

    /** Reloads the list of available items from the menu. */
    public void refresh() {
        itemModel.setRowCount(0);
        for (MenuItem item : menuStore.findAll()) {
            if (item.isAvailable()) {
                itemModel.addRow(new Object[]{item.getId(), item.getName(), item.getType(),
                        String.format("%.2f", item.computePrice())});
            }
        }
    }

    private void addToOrder() {
        String id = GuiUtil.selectedId(itemTable, itemModel);
        if (id == null) {
            GuiUtil.error(this, "Please select an item in the table first.");
            return;
        }
        try {
            if (currentOrder == null) {
                currentOrder = new Order(orderStore.nextOrderId(), customerField.getText());
            }
            currentOrder.addItem(menuStore.find(id), (Integer) quantitySpinner.getValue());
            updateCart();
        } catch (ItemUnavailableException | IllegalArgumentException ex) {
            GuiUtil.error(this, ex.getMessage());
        }
    }

    private void updateCart() {
        cartModel.clear();
        if (currentOrder == null) {
            totalLabel.setText("Total: 0.00");
            return;
        }
        currentOrder.setDiscountPercent(discountBox.isSelected() ? STUDENT_DISCOUNT : 0);
        for (String line : currentOrder.getLineSummaries()) {
            cartModel.addElement(line);
        }
        totalLabel.setText(String.format("Total: %.2f", currentOrder.getTotal()));
    }

    private void placeOrder() {
        if (currentOrder == null || currentOrder.isEmpty()) {
            GuiUtil.error(this, "Please add at least one item to the order first.");
            return;
        }
        try {
            currentOrder.setCustomerName(customerField.getText());
            orderStore.add(currentOrder);
            orderStore.save();
            GuiUtil.info(this, String.format("Order %s placed for %s.%nTotal: %.2f",
                    currentOrder.getOrderId(), currentOrder.getCustomerName(), currentOrder.getTotal()));
            currentOrder = null;
            customerField.setText("");
            discountBox.setSelected(false);
            updateCart();
        } catch (DuplicateIdException | IllegalArgumentException ex) {
            GuiUtil.error(this, ex.getMessage());
        } catch (IOException ex) {
            GuiUtil.error(this, "The order could not be saved to the file. Please check the data folder.");
        }
    }
}
