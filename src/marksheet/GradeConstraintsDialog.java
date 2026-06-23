package marksheet;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GradeConstraintsDialog extends JDialog {
    private final DefaultTableModel model;
    private boolean saved = false;

    public GradeConstraintsDialog(Frame owner, List<GradeRule> rules) {
        super(owner, "Edit Grade Constraints", true);
        setSize(520, 360);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        model = new DefaultTableModel(new Object[]{"Minimum %", "Maximum %", "Grade"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return true;
            }
        };
        for (GradeRule rule : rules) {
            model.addRow(new Object[]{rule.getMinPercentage(), rule.getMaxPercentage(), rule.getGrade()});
        }

        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("Add Rule");
        JButton remove = new JButton("Remove Selected");
        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");

        add.addActionListener(e -> model.addRow(new Object[]{0, 0, ""}));
        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) model.removeRow(row);
        });
        save.addActionListener(e -> {
            if (validateRules()) {
                saved = true;
                dispose();
            }
        });
        cancel.addActionListener(e -> dispose());

        buttonPanel.add(add);
        buttonPanel.add(remove);
        buttonPanel.add(save);
        buttonPanel.add(cancel);
        add(buttonPanel, BorderLayout.SOUTH);

        JLabel help = new JLabel("Example: 90-100 A+, 80-89 A. Values are editable.");
        help.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        add(help, BorderLayout.NORTH);
    }

    public boolean isSaved() {
        return saved;
    }

    public void applyTo(List<GradeRule> rules) {
        rules.clear();
        for (int i = 0; i < model.getRowCount(); i++) {
            double min = Double.parseDouble(String.valueOf(model.getValueAt(i, 0)).trim());
            double max = Double.parseDouble(String.valueOf(model.getValueAt(i, 1)).trim());
            String grade = String.valueOf(model.getValueAt(i, 2)).trim();
            rules.add(new GradeRule(min, max, grade));
        }
    }

    private boolean validateRules() {
        try {
            for (int i = 0; i < model.getRowCount(); i++) {
                double min = Double.parseDouble(String.valueOf(model.getValueAt(i, 0)).trim());
                double max = Double.parseDouble(String.valueOf(model.getValueAt(i, 1)).trim());
                String grade = String.valueOf(model.getValueAt(i, 2)).trim();
                if (min < 0 || max > 100 || min > max || grade.isEmpty()) {
                    throw new IllegalArgumentException("Invalid rule at row " + (i + 1));
                }
            }
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Grade Rule", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
