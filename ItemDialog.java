package gui;

import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import model.MenuItem;
import model.MenuItemFactory;

/** A small dialog window for adding a new menu item or editing an existing one. */
public class ItemDialog {

    private ItemDialog() { }

    /**
     * Shows the dialog and keeps asking until the input is valid or the user cancels.
     * @param parent the window that owns the dialog
     * @param existing the item to edit, or null to add a new item
     * @return the new item (for add), the edited item (for edit), or null if cancelled
     */
    public static MenuItem show(Component parent, MenuItem existing) {
        boolean editing = existing != null;
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Meal", "Drink", "Snack"});
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField extraField = new JTextField();
        JLabel extraLabel = new JLabel(MenuItemFactory.hintFor("Meal"));

        if (editing) {
            typeBox.setSelectedItem(existing.getType());
            typeBox.setEnabled(false);
            idField.setText(existing.getId());
            idField.setEnabled(false);
            nameField.setText(existing.getName());
            priceField.setText(String.valueOf(existing.getBasePrice()));
            extraField.setText(existing.getExtra());
            extraLabel.setText(existing.getExtraHint());
        } else {
            extraField.setText("no");
            typeBox.addActionListener(e -> extraLabel.setText(MenuItemFactory.hintFor((String) typeBox.getSelectedItem())));
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("ID (e.g. M-004):"));
        form.add(idField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Base price:"));
        form.add(priceField);
        form.add(extraLabel);
        form.add(extraField);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(parent, form, editing ? "Edit Menu Item" : "Add Menu Item",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return null;
            try {
                if (editing) {
                    existing.setName(nameField.getText());
                    existing.setBasePrice(parsePrice(priceField.getText()));
                    existing.setExtra(extraField.getText());
                    return existing;
                }
                return MenuItemFactory.create((String) typeBox.getSelectedItem(), idField.getText(),
                        nameField.getText(), priceField.getText(), extraField.getText());
            } catch (IllegalArgumentException ex) {
                GuiUtil.error(parent, ex.getMessage());
            }
        }
    }

    private static double parsePrice(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Price must be a number, for example 85.50.");
        }
    }
}
