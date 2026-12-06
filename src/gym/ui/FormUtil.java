package gym.ui;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridBagConstraints;
import java.awt.Insets;

/** Shared helper for building "label + field" pairs, so forms are laid out the same way everywhere. */
final class FormUtil {

    private FormUtil() {
    }

    /** Places a label and its field in the given grid row; each column holds one label+field pair. */
    static void addField(JPanel panel, int row, int column, String labelText, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = column * 2;
        panel.add(new JLabel(labelText), c);

        c.gridx = column * 2 + 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        panel.add(field, c);
    }

    /** Single-column shortcut (used by the login form). */
    static void addRow(JPanel panel, int row, String labelText, JComponent field) {
        addField(panel, row, 0, labelText, field);
    }
}
