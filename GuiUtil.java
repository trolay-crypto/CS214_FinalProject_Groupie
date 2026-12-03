package gui;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Small helpers shared by the windows, so the same code is not copied many times. */
public class GuiUtil {

    private GuiUtil() { }

    /**
     * Shows a friendly error message (never a stack trace).
     * @param parent the window that owns the message
     * @param message the text to show
     */
    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Shows an information message.
     * @param parent the window that owns the message
     * @param message the text to show
     */
    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Canteen Ordering System", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Asks a yes/no question.
     * @param parent the window that owns the question
     * @param question the question text
     * @return true if the user chose Yes
     */
    public static boolean confirm(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * Gets the ID in the first column of the selected table row.
     * @param table the table
     * @param model the table's data model
     * @return the ID text, or null if no row is selected
     */
    public static String selectedId(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    /**
     * Creates a table model whose cells cannot be edited by typing.
     * @param columns the column titles
     * @return the new model
     */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }
}
