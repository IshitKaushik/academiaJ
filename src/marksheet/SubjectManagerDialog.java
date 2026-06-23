package marksheet;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
public class SubjectManagerDialog extends JDialog
{
    private final DefaultTableModel model;
    private boolean saved = false;

    public SubjectManagerDialog(Frame owner, List<Subject> subjects)
    {
        super(owner, "Edit Columns / Subjects", true);
        setSize(560, 380);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));

        model = new DefaultTableModel(new Object[]{"Subject / Column Name", "Maximum Marks"}, 0);
        for (Subject subject : subjects) {
            model.addRow(new Object[]{subject.getName(), subject.getMaxMarks()});
        }

        JTable table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton add = new JButton("Add Column");
        JButton remove = new JButton("Remove Selected");
        JButton save = new JButton("Save");
        JButton cancel = new JButton("Cancel");

        add.addActionListener(e -> model.addRow(new Object[]{"New Subject", 100}));
        /*remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) model.removeRow(row);
        });*/
        remove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if(row < 0)
            {
                JOptionPane.showMessageDialog(this, "Please select a subject first.");
                return;
            }
            int result = JOptionPane.showConfirmDialog(this, "Delete selected subject?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if(result == JOptionPane.YES_OPTION)
            {
                model.removeRow(row);
            }
        });
        save.addActionListener(e -> {
            if (validateSubjects()) {
                saved = true;
                dispose();
            }
        });
        cancel.addActionListener(e -> dispose());

        buttons.add(add);
        buttons.add(remove);
        buttons.add(save);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        JLabel help = new JLabel("These columns are editable. Changing maximum marks changes total, percentage, and grade.");
        help.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        add(help, BorderLayout.NORTH);
    }

    public boolean isSaved() {
        return saved;
    }

    public List<Subject> getSubjects() {
        List<Subject> subjects = new ArrayList<>();
        for (int i = 0; i < model.getRowCount(); i++) {
            String name = String.valueOf(model.getValueAt(i, 0)).trim();
            double maxMarks = Double.parseDouble(String.valueOf(model.getValueAt(i, 1)).trim());
            subjects.add(new Subject(name, maxMarks));
        }
        return subjects;
    }

    private boolean validateSubjects() {
        try {
            for (int i = 0; i < model.getRowCount(); i++) {
                String name = String.valueOf(model.getValueAt(i, 0)).trim();
                double maxMarks = Double.parseDouble(String.valueOf(model.getValueAt(i, 1)).trim());
                if (name.isEmpty() || maxMarks <= 0) {
                    throw new IllegalArgumentException("Invalid subject at row " + (i + 1));
                }
            }
            return true;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Subject", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
