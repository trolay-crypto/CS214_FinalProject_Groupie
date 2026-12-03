package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Order;
import storage.OrderStore;

/** Screen 3: view, search, update, and delete placed orders. */
public class HistoryPanel extends JPanel {

    private final OrderStore orderStore;
    private final JTextField searchField = new JTextField(14);
    private final DefaultTableModel tableModel =
            GuiUtil.readOnlyModel("Order ID", "Customer", "Status", "Items", "Total");
    private final JTable orderTable = new JTable(tableModel);
    private final JTextArea detailArea = new JTextArea(6, 30);

    /**
     * Builds the screen.
     * @param orderStore where orders are kept
     */
    public HistoryPanel(OrderStore orderStore) {
        this.orderStore = orderStore;
        setLayout(new BorderLayout(8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Show All");
        top.add(new JLabel("Search by order ID or customer:"));
        top.add(searchField);
        top.add(searchButton);
        top.add(clearButton);
        add(top, BorderLayout.NORTH);

        orderTable.setAutoCreateRowSorter(true);
        detailArea.setEditable(false);
        add(new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(orderTable), new JScrollPane(detailArea)),
                BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton servedButton = new JButton("Mark Served");
        JButton cancelButton = new JButton("Cancel Order");
        JButton deleteButton = new JButton("Delete Order");
        bottom.add(servedButton);
        bottom.add(cancelButton);
        bottom.add(deleteButton);
        add(bottom, BorderLayout.SOUTH);

        searchButton.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());
        clearButton.addActionListener(e -> { searchField.setText(""); refresh(); });
        orderTable.getSelectionModel().addListSelectionListener(e -> showDetails());
        servedButton.addActionListener(e -> changeStatus(Order.Status.SERVED));
        cancelButton.addActionListener(e -> changeStatus(Order.Status.CANCELLED));
        deleteButton.addActionListener(e -> deleteOrder());
        refresh();
    }

    /** Reloads the table from the store, applying the search text. */
    public void refresh() {
        tableModel.setRowCount(0);
        detailArea.setText("");
        String key = searchField.getText().trim().toLowerCase();
        for (Order order : orderStore.findAll()) {
            String text = (order.getOrderId() + " " + order.getCustomerName()).toLowerCase();
            if (key.isEmpty() || text.contains(key)) {
                tableModel.addRow(new Object[]{order.getOrderId(), order.getCustomerName(), order.getStatus(),
                        order.getItemCount(), String.format("%.2f", order.getTotal())});
            }
        }
    }

    private void showDetails() {
        String id = GuiUtil.selectedId(orderTable, tableModel);
        Order order = id == null ? null : orderStore.find(id);
        if (order == null) {
            detailArea.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String line : order.getLineSummaries()) {
            sb.append(line).append('\n');
        }
        sb.append(String.format("%nSubtotal: %.2f%nDiscount: %.0f%%%nTotal: %.2f",
                order.getSubtotal(), order.getDiscountPercent(), order.getTotal()));
        detailArea.setText(sb.toString());
    }

    private Order selectedOrder() {
        String id = GuiUtil.selectedId(orderTable, tableModel);
        if (id == null) {
            GuiUtil.error(this, "Please select an order in the table first.");
            return null;
        }
        return orderStore.find(id);
    }

    private void changeStatus(Order.Status newStatus) {
        Order order = selectedOrder();
        if (order == null) return;
        if (order.getStatus() != Order.Status.PENDING) {
            GuiUtil.error(this, "Only pending orders can be changed. This order is " + order.getStatus() + ".");
            return;
        }
        order.setStatus(newStatus);
        save();
        refresh();
    }

    private void deleteOrder() {
        Order order = selectedOrder();
        if (order == null) return;
        if (GuiUtil.confirm(this, "Delete order " + order.getOrderId() + "?")) {
            orderStore.remove(order.getOrderId());
            save();
            refresh();
        }
    }

    private void save() {
        try {
            orderStore.save();
        } catch (IOException ex) {
            GuiUtil.error(this, "The orders could not be saved to the file. Please check the data folder.");
        }
    }
}
