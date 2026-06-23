/*
package marksheet;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.File;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import org.jfree.chart.ChartUtils;
import javax.swing.RowFilter;
public class MainFrame extends JFrame
{
    private final MarksheetTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel;
    private TableRowSorter<MarksheetTableModel> sorter;
    private PerformanceChartPanel chartPanel;
    private boolean modified = false;
    public MainFrame()
    {
        super("Student Marksheet Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1300, 750);
        setLocationRelativeTo(null);

        List<Subject> subjects;
        List<StudentRecord> students;
        List<GradeRule> rules;

        try
        {
            DatabaseStore.DataBundle bundle = DatabaseStore.load();
            if(bundle.subjects.isEmpty())
            {
                subjects = new ArrayList<>();
                students = new ArrayList<>();
                rules = defaultGradeRules();
            }
            else
            {
                subjects = bundle.subjects;
                students = bundle.students;
                rules = bundle.gradeRules;
            }
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
            subjects = defaultSubjects();
            students = defaultStudents(subjects.size());
            rules = defaultGradeRules();
        }

        tableModel = new MarksheetTableModel(subjects, students, rules);
        tableModel.addTableModelListener(e ->
        {
            modified = true;
        });
        table = new JTable(tableModel);
        JComboBox<String> sectionBox = new JComboBox<>(new String[]{"", "A", "B", "C", "D"});
        sectionBox.setEditable(true);
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(sectionBox));
        sorter = new TableRowSorter<>(tableModel);

        KeyStroke undoKey = KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK);
        table.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(undoKey, "undoDelete");

        table.getActionMap().put("undoDelete", new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e)
                    {
                        tableModel.undoDelete();

                        autoSave();

                        tableModel.fireTableDataChanged();
                    }
                }
        );
        sorter.setSortsOnUpdates(false);
        table.setRowSorter(sorter);
        sorter.setSortKeys(List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING)));

        table.setFont(new Font("Roboto", Font.PLAIN, 10));
        table.getTableHeader().setFont(new Font("Roboto", Font.BOLD, 11));
        table.setRowHeight(26);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new MarksheetRenderer());
        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(createToolbar(), BorderLayout.NORTH);
        topPanel.add(createSearchPanel(), BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
        chartPanel = new PerformanceChartPanel(tableModel);
        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, chartPanel);
        splitPane.setResizeWeight(0.75);
        splitPane.setDividerSize(4);
        add(splitPane, BorderLayout.CENTER);
        statusLabel = new JLabel("Ready. Edit marks directly in the table; total, percentage, and grade update automatically.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add(statusLabel, BorderLayout.SOUTH);

        createMenuBar();
        addWindowListener(new java.awt.event.WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                int confirm = JOptionPane.showConfirmDialog(
                        MainFrame.this,
                        "Are you sure you want to close the window?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if(confirm != JOptionPane.YES_OPTION)
                {
                    return;
                }
                if(modified)
                {
                    int result = JOptionPane.showConfirmDialog(
                            MainFrame.this,
                            "There are unsaved changes.\nExit anyway?",
                            "Unsaved Changes",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if(result != JOptionPane.YES_OPTION)
                    {
                        return;
                    }
                }
                dispose();
                System.exit(0);
            }
        });
    }
    private void autoSave()
    {
        try
        {
            DatabaseStore.save(tableModel.getSubjects(), tableModel.getStudents(), tableModel.getGradeRules());
        }
        catch(Exception ignored)
        {
        }
    }
    private JToolBar createToolbar() {
        JToolBar toolbar = new JToolBar();
        toolbar.setRollover(true);
        toolbar.setFloatable(false);
        JButton addStudent = new JButton("Add Student");
        JButton removeStudent = new JButton("Remove Student");
        JButton editColumns = new JButton("Subjects");
        JButton editGrades = new JButton("Grade Rules");
        JButton save = new JButton("Export CSV");
        JButton load = new JButton("Import CSV");
        JButton exportChart = new JButton("Export Graph");
        JButton refresh = new JButton("Refresh");

        Font toolbarFont = new Font("Roboto", Font.PLAIN, 11);

        addStudent.setFont(toolbarFont);
        removeStudent.setFont(toolbarFont);
        editColumns.setFont(toolbarFont);
        editGrades.setFont(toolbarFont);
        save.setFont(toolbarFont);
        load.setFont(toolbarFont);
        refresh.setFont(toolbarFont);
        exportChart.setFont(toolbarFont);

        addStudent.addActionListener(e ->
        {
            tableModel.addStudent();
            int row = tableModel.getRowCount() - 1;
            table.setRowSelectionInterval(row, row);
            autoSave();
            modified = false;
        });
        removeStudent.addActionListener((ActionEvent e) -> {
            int viewRow = table.getSelectedRow();
            if(viewRow < 0)
            {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a student first."
                );
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete the selected student?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if(choice == JOptionPane.YES_OPTION)
            {
                tableModel.removeStudent(modelRow);
                autoSave();
                //sorter.sort();
                modified = false;
            }
        });
        editColumns.addActionListener(e -> editColumns());
        editGrades.addActionListener(e -> editGradeRules());
        save.addActionListener(e -> saveCsv());
        load.addActionListener(e -> loadCsv());
        refresh.addActionListener(e -> {
            tableModel.fireTableDataChanged();
            status("Recalculated.");
        });
        exportChart.addActionListener(e -> exportChartAsImage());
        toolbar.add(addStudent);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(removeStudent);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(editColumns);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(editGrades);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(save);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(load);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(exportChart);
        //toolbar.add(Box.createHorizontalGlue());
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(refresh);
        return toolbar;

    }
    private JPanel createSearchPanel()
    {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel label = new JLabel("Search:");
        JTextField searchField = new JTextField(20);
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {
                    private void filter() {
                        String text = searchField.getText().trim();
                        if (text.isEmpty()) {
                            sorter.setRowFilter(null);
                        } else {
                            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
                        }
                    }
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filter();
                    }
                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filter();
                    }
                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filter();
                    }
                }
        );
        panel.add(label);
        panel.add(searchField);
        return panel;
    }
    private void createMenuBar()
    {
        JMenuBar menuBar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenu edit = new JMenu("Edit");

        JMenuItem save = new JMenuItem("Export CSV");
        JMenuItem load = new JMenuItem("Import CSV");
        JMenuItem exit = new JMenuItem("Exit");
        JMenuItem columns = new JMenuItem("Columns / Subjects");
        JMenuItem grades = new JMenuItem("Grade Rules");

        save.addActionListener(e -> saveCsv());
        load.addActionListener(e -> loadCsv());
        exit.addActionListener(e -> dispose());
        columns.addActionListener(e -> editColumns());
        grades.addActionListener(e -> editGradeRules());

        file.add(save);
        file.add(load);
        file.addSeparator();
        file.add(exit);
        edit.add(columns);
        edit.add(grades);
        menuBar.add(file);
        menuBar.add(edit);
        setJMenuBar(menuBar);
    }

    private void removeSelectedStudent()
    {
        int row = table.getSelectedRow();
        if(row < 0)
        {
            showError("Select a student row first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete the selected student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if(confirm != JOptionPane.YES_OPTION)
        {
            return;
        }
        tableModel.removeStudent(modelRow);
        status("Selected student removed.");
    }

    private void editColumns()
    {
        SubjectManagerDialog dialog = new SubjectManagerDialog(this, tableModel.getSubjects());
        dialog.setVisible(true);
        if (dialog.isSaved())
        {
            List<Subject> newSubjects = dialog.getSubjects();
            tableModel.getSubjects().clear();
            tableModel.getSubjects().addAll(newSubjects);
            for (StudentRecord student : tableModel.getStudents())
            {
                student.ensureSubjectCount(newSubjects.size());
            }
            tableModel.fireTableStructureChanged();
            modified = true;
            try
            {
                DatabaseStore.save(tableModel.getSubjects(), tableModel.getStudents(), tableModel.getGradeRules());
            }
            catch (Exception ex)
            {
                showError("Failed to save subject changes:\n" + ex.getMessage());
            }
            status("Columns updated. Existing student rows were adjusted to match the new column count.");
        }
    }

    private void editGradeRules()
    {
        GradeConstraintsDialog dialog = new GradeConstraintsDialog(this, tableModel.getGradeRules());
        dialog.setVisible(true);
        if (dialog.isSaved())
        {
            dialog.applyTo(tableModel.getGradeRules());
            tableModel.fireTableDataChanged();
            status("Grade constraints updated.");
            modified = true;
        }
    }

    private void saveCsv()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export CSV");
        chooser.setSelectedFile(new File("marksheet_data.csv")
        );
        int result = chooser.showSaveDialog(this);
        if(result != JFileChooser.APPROVE_OPTION)
        {
            return;
        }
        try
        {
            CsvStore.save(chooser.getSelectedFile(), tableModel.getSubjects(), tableModel.getStudents(), tableModel.getGradeRules());
            modified = false;
            status("CSV exported successfully.");
            JOptionPane.showMessageDialog(
                    this,
                    "CSV exported successfully.",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch(Exception ex)
        {
            showError("Export failed: " + ex.getMessage());
        }
    }
    private void loadCsv()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import CSV");
        int result = chooser.showOpenDialog(this);
        if(result != JFileChooser.APPROVE_OPTION)
        {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Importing a CSV will replace the current data.\nContinue?",
                "Confirm Import",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if(confirm != JOptionPane.YES_OPTION)
        {
            return;
        }
        try
        {
            CsvStore.DataBundle bundle = CsvStore.load(chooser.getSelectedFile());
            tableModel.reload(bundle.subjects, bundle.students, bundle.gradeRules);
            refreshEverything();
            //sorter.sort();
            modified = false;
            DatabaseStore.save(bundle.subjects, bundle.students, bundle.gradeRules);
            status("CSV imported successfully.");
            JOptionPane.showMessageDialog(
                    this,
                    "CSV imported successfully.",
                    "Import Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch(Exception ex)
        {
            showError("Import failed: " + ex.getMessage());
        }
    }
    private void exportChartAsImage()
    {
        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Save Graph");

        chooser.setSelectedFile(
                new File("student_performance_graph.png")
        );

        int result = chooser.showSaveDialog(this);

        if(result != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        try
        {
            org.jfree.chart.ChartUtils.saveChartAsPNG(chooser.getSelectedFile(), chartPanel.getChart(), 1200, 800);

            JOptionPane.showMessageDialog(this, "Graph exported successfully.");
        }
        catch(Exception ex)
        {
            showError("Export failed: " + ex.getMessage());
        }
    }

    private void refreshEverything()
    {
        tableModel.fireTableDataChanged();
        table.repaint();
        chartPanel.refreshChart();
    }
    private void status(String message)
    {
        statusLabel.setText(message);
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        status(message);
    }

    private static List<Subject> defaultSubjects()
    {
        List<Subject> subjects = new ArrayList<>();
        subjects.add(new Subject("Mathematics", 100));
        subjects.add(new Subject("Science", 100));
        subjects.add(new Subject("English", 100));
        subjects.add(new Subject("Computer", 100));
        return subjects;
    }

    private static List<StudentRecord> defaultStudents(int subjectCount)
    {
        List<StudentRecord> students = new ArrayList<>();
        StudentRecord s1 = new StudentRecord("101", "Asha", "A", subjectCount);
        s1.setMark(0, 88); s1.setMark(1, 76); s1.setMark(2, 91); s1.setMark(3, 94);
        StudentRecord s2 = new StudentRecord("102", "Ravi", "A", subjectCount);
        s2.setMark(0, 65); s2.setMark(1, 72); s2.setMark(2, 69); s2.setMark(3, 81);
        students.add(s1);
        students.add(s2);
        return students;
    }

    private static List<GradeRule> defaultGradeRules()
    {
        List<GradeRule> rules = new ArrayList<>();
        rules.add(new GradeRule(90, 100, "A+"));
        rules.add(new GradeRule(80, 89.99, "A"));
        rules.add(new GradeRule(70, 79.99, "B+"));
        rules.add(new GradeRule(60, 69.99, "B"));
        rules.add(new GradeRule(50, 59.99, "C"));
        rules.add(new GradeRule(40, 49.99, "D"));
        rules.add(new GradeRule(0, 39.99, "F"));
        return rules;
    }

    private class MarksheetRenderer extends DefaultTableCellRenderer
    {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int modelColumn = table.convertColumnIndexToModel(column);
            int gradeColumn = 6 + tableModel.getSubjects().size();
            int percentColumn = 5 + tableModel.getSubjects().size();
            if (!isSelected)
            {
                component.setBackground(Color.WHITE);
                if (modelColumn >= 4 + tableModel.getSubjects().size())
                {
                    component.setBackground(new Color(240, 247, 255));
                }
                if (modelColumn == gradeColumn)
                {
                    String grade = String.valueOf(value);
                    if ("F".equalsIgnoreCase(grade))
                    {
                        component.setBackground(new Color(255, 230, 230));
                    } else
                    {
                        component.setBackground(new Color(230, 255, 235));
                    }
                }
                if (modelColumn == percentColumn) {
                    component.setBackground(new Color(248, 248, 248));
                }
            }
            if(modelColumn == 2)
            {
                setHorizontalAlignment(LEFT);
            }
            else
            {
                setHorizontalAlignment(CENTER);
            }
            return component;
        }
    }
}
*/
package marksheet;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import javax.swing.JFileChooser;
import org.jfree.chart.ChartUtils;
import javax.swing.RowFilter;
public class MainFrame extends JFrame
{
    private final MarksheetTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel;
    private TableRowSorter<MarksheetTableModel> sorter;
    private PerformanceChartPanel chartPanel;
    private boolean modified = false;
    public MainFrame()
    {
        super("Student Marksheet Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1300, 750);
        setLocationRelativeTo(null);

        List<Subject> subjects;
        List<StudentRecord> students;
        List<GradeRule> rules;

        try
        {
            DatabaseStore.DataBundle bundle = DatabaseStore.load();
            if(bundle.subjects.isEmpty())
            {
                subjects = new ArrayList<>();
                students = new ArrayList<>();
                rules = defaultGradeRules();
            }
            else
            {
                subjects = bundle.subjects;
                students = bundle.students;
                rules = bundle.gradeRules;
            }
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
            subjects = defaultSubjects();
            students = defaultStudents(subjects.size());
            rules = defaultGradeRules();
        }

        tableModel = new MarksheetTableModel(subjects, students, rules);
        table = new JTable(tableModel);
        JComboBox<String> sectionBox = new JComboBox<>(new String[]{"", "A", "B", "C", "D"});
        sectionBox.setEditable(true);
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(sectionBox));
        sorter = new TableRowSorter<>(tableModel);

        KeyStroke undoKey = KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK);
        table.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(undoKey, "undoDelete");

        table.getActionMap().put("undoDelete", new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e)
                    {
                        tableModel.undoDelete();

                        autoSave();

                        tableModel.fireTableDataChanged();
                    }
                }
        );
        sorter.setSortsOnUpdates(false);
        table.setRowSorter(sorter);
        sorter.setSortKeys(List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING)));

        //sorter.sort();
        table.setFont(new Font("Roboto", Font.PLAIN, 10));
        table.getTableHeader().setFont(new Font("Roboto", Font.BOLD, 11));
        table.setRowHeight(26);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new MarksheetRenderer());
        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(createToolbar(), BorderLayout.NORTH);
        topPanel.add(createSearchPanel(), BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);
        chartPanel = new PerformanceChartPanel(tableModel);
        tableModel.addTableModelListener(e ->
        {
            modified = true;
            //autoSave();
            chartPanel.refreshChart();
        });
        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScrollPane, chartPanel);
        splitPane.setResizeWeight(0.75);
        splitPane.setDividerSize(4);
        add(splitPane, BorderLayout.CENTER);
        statusLabel = new JLabel("Ready. Edit marks directly in the table; total, percentage, and grade update automatically.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        add(statusLabel, BorderLayout.SOUTH);

        createMenuBar();
        addWindowListener(new java.awt.event.WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent e)
            {
                int confirm = JOptionPane.showConfirmDialog(
                        MainFrame.this,
                        "Are you sure you want to close the window?",
                        "Confirm Exit",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );
                if(confirm != JOptionPane.YES_OPTION)
                {
                    return;
                }
                if(modified)
                {
                    int result = JOptionPane.showConfirmDialog(
                            MainFrame.this,
                            "There are unsaved changes.\nExit anyway?",
                            "Unsaved Changes",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if(result != JOptionPane.YES_OPTION)
                    {
                        return;
                    }
                }
                dispose();
                System.exit(0);
            }
        });
    }
    private void autoSave()
    {
        try
        {
            DatabaseStore.save(tableModel.getSubjects(), tableModel.getStudents(), tableModel.getGradeRules());
        }
        catch(Exception ignored)
        {
        }
    }
    private JToolBar createToolbar() {
        JToolBar toolbar = new JToolBar();
        toolbar.setRollover(true);
        toolbar.setFloatable(false);
        JButton addStudent = new JButton("Add Student");
        JButton removeStudent = new JButton("Remove Student");
        JButton editColumns = new JButton("Subjects");
        JButton editGrades = new JButton("Grade Rules");
        JButton save = new JButton("Export CSV");
        JButton load = new JButton("Import CSV");
        JButton exportChart = new JButton("Export Graph");
        JButton refresh = new JButton("Refresh");

        Font toolbarFont = new Font("Roboto", Font.PLAIN, 11);

        addStudent.setFont(toolbarFont);
        removeStudent.setFont(toolbarFont);
        editColumns.setFont(toolbarFont);
        editGrades.setFont(toolbarFont);
        save.setFont(toolbarFont);
        load.setFont(toolbarFont);
        refresh.setFont(toolbarFont);
        exportChart.setFont(toolbarFont);
        addStudent.addActionListener(e ->
        {
            tableModel.addStudent();
            int row = tableModel.getRowCount() - 1;
            table.setRowSelectionInterval(row, row);
            autoSave();
            modified = false;
        });
        removeStudent.addActionListener((ActionEvent e) -> {
            int viewRow = table.getSelectedRow();
            if(viewRow < 0)
            {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a student first."
                );
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete the selected student?", "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if(choice == JOptionPane.YES_OPTION)
            {
                tableModel.removeStudent(modelRow);
                autoSave();
                //sorter.sort();
                modified = false;
            }
        });
        editColumns.addActionListener(e -> editColumns());
        editGrades.addActionListener(e -> editGradeRules());
        save.addActionListener(e -> saveCsv());
        load.addActionListener(e -> loadCsv());
        refresh.addActionListener(e -> {
            tableModel.fireTableDataChanged();
            chartPanel.refreshChart();
            status("Recalculated.");
        });
        exportChart.addActionListener(e -> exportChartAsImage());
        toolbar.add(addStudent);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(removeStudent);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(editColumns);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(editGrades);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(save);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(load);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(exportChart);
        toolbar.add(Box.createHorizontalStrut(15));
        toolbar.add(refresh);
        return toolbar;

    }
    private JPanel createSearchPanel()
    {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel label = new JLabel("Search:");
        JTextField searchField = new JTextField(20);
        searchField.getDocument().addDocumentListener(
                new DocumentListener()
                {
                    private void filter()
                    {
                        String text = searchField.getText().trim();
                        if(text.isEmpty())
                        {
                            sorter.setRowFilter(null);
                        }
                        else
                        {
                            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
                        }
                    }

                    @Override
                    public void insertUpdate(DocumentEvent e)
                    {
                        filter();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e)
                    {
                        filter();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e)
                    {
                        filter();
                    }
                }
        );
        panel.add(label);
        panel.add(searchField);
        return panel;
    }
    private void createMenuBar()
    {
        JMenuBar menuBar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenu edit = new JMenu("Edit");

        JMenuItem save = new JMenuItem("Export CSV");
        JMenuItem load = new JMenuItem("Import CSV");
        JMenuItem exit = new JMenuItem("Exit");
        JMenuItem columns = new JMenuItem("Columns / Subjects");
        JMenuItem grades = new JMenuItem("Grade Rules");

        save.addActionListener(e -> saveCsv());
        load.addActionListener(e -> loadCsv());
        exit.addActionListener(e -> dispose());
        columns.addActionListener(e -> editColumns());
        grades.addActionListener(e -> editGradeRules());

        file.add(save);
        file.add(load);
        file.addSeparator();
        file.add(exit);
        edit.add(columns);
        edit.add(grades);
        menuBar.add(file);
        menuBar.add(edit);
        setJMenuBar(menuBar);
    }

    private void removeSelectedStudent()
    {
        int row = table.getSelectedRow();
        if(row < 0)
        {
            showError("Select a student row first.");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete the selected student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if(confirm != JOptionPane.YES_OPTION)
        {
            return;
        }
        tableModel.removeStudent(modelRow);
        status("Selected student removed.");
    }

    private void editColumns()
    {
        SubjectManagerDialog dialog = new SubjectManagerDialog(this, tableModel.getSubjects());
        dialog.setVisible(true);
        if (dialog.isSaved())
        {
            List<Subject> newSubjects = dialog.getSubjects();
            tableModel.getSubjects().clear();
            tableModel.getSubjects().addAll(newSubjects);
            for (StudentRecord student : tableModel.getStudents())
            {
                student.ensureSubjectCount(newSubjects.size());
            }
            tableModel.fireTableStructureChanged();
            JComboBox<String> sectionBox = new JComboBox<>(new String[]{"","A","B","C","D"});
            sectionBox.setEditable(true);
            table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(sectionBox));
            modified = true;
            try
            {
                DatabaseStore.save(tableModel.getSubjects(), tableModel.getStudents(), tableModel.getGradeRules());
            }
            catch (Exception ex)
            {
                showError("Failed to save subject changes:\n" + ex.getMessage());
            }
            status("Columns updated. Existing student rows were adjusted to match the new column count.");
        }
    }

    private void editGradeRules()
    {
        GradeConstraintsDialog dialog = new GradeConstraintsDialog(this, tableModel.getGradeRules());
        dialog.setVisible(true);
        if (dialog.isSaved())
        {
            dialog.applyTo(tableModel.getGradeRules());
            tableModel.fireTableDataChanged();
            status("Grade constraints updated.");
            modified = true;
        }
    }
    private void saveCsv()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export CSV");
        chooser.setSelectedFile(new File("marksheet_data.csv")
        );
        int result = chooser.showSaveDialog(this);
        if(result != JFileChooser.APPROVE_OPTION)
        {
            return;
        }
        try
        {
            CsvStore.save(chooser.getSelectedFile(), tableModel.getSubjects(), tableModel.getStudents(), tableModel.getGradeRules());
            modified = false;
            status("CSV exported successfully.");
            JOptionPane.showMessageDialog(
                    this,
                    "CSV exported successfully.",
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch(Exception ex)
        {
            showError("Export failed: " + ex.getMessage());
        }
    }
    private void loadCsv()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import CSV");
        int result = chooser.showOpenDialog(this);
        if(result != JFileChooser.APPROVE_OPTION)
        {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Importing a CSV will replace the current data.\nContinue?",
                "Confirm Import",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if(confirm != JOptionPane.YES_OPTION)
        {
            return;
        }
        try
        {
            CsvStore.DataBundle bundle = CsvStore.load(chooser.getSelectedFile());
            tableModel.reload(bundle.subjects, bundle.students, bundle.gradeRules);
            chartPanel.refreshChart();
            //sorter.sort();
            modified = false;
            DatabaseStore.save(bundle.subjects, bundle.students, bundle.gradeRules);
            status("CSV imported successfully.");
            JOptionPane.showMessageDialog(
                    this,
                    "CSV imported successfully.",
                    "Import Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        catch(Exception ex)
        {
            showError("Import failed: " + ex.getMessage());
        }
    }
    private void exportChartAsImage()
    {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Graph");
        chooser.setSelectedFile(
                new File("student_performance_graph.png")
        );

        int result = chooser.showSaveDialog(this);
        if(result != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        try
        {
            org.jfree.chart.ChartUtils.saveChartAsPNG(chooser.getSelectedFile(), chartPanel.getChart(), 1200, 800);
            JOptionPane.showMessageDialog(this, "Graph exported successfully.");
        }
        catch(Exception ex)
        {
            showError("Export failed: " + ex.getMessage());
        }
    }
    private void status(String message)
    {
        statusLabel.setText(message);
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
        status(message);
    }

    private static List<Subject> defaultSubjects()
    {
        List<Subject> subjects = new ArrayList<>();
        subjects.add(new Subject("Mathematics", 100));
        subjects.add(new Subject("Science", 100));
        subjects.add(new Subject("English", 100));
        subjects.add(new Subject("Computer", 100));
        return subjects;
    }

    private static List<StudentRecord> defaultStudents(int subjectCount)
    {
        List<StudentRecord> students = new ArrayList<>();
        StudentRecord s1 = new StudentRecord("101", "Asha", "A", subjectCount);
        s1.setMark(0, 88); s1.setMark(1, 76); s1.setMark(2, 91); s1.setMark(3, 94);
        StudentRecord s2 = new StudentRecord("102", "Ravi", "A", subjectCount);
        s2.setMark(0, 65); s2.setMark(1, 72); s2.setMark(2, 69); s2.setMark(3, 81);
        students.add(s1);
        students.add(s2);
        return students;
    }

    private static List<GradeRule> defaultGradeRules()
    {
        List<GradeRule> rules = new ArrayList<>();
        rules.add(new GradeRule(90, 100, "A+"));
        rules.add(new GradeRule(80, 89.99, "A"));
        rules.add(new GradeRule(70, 79.99, "B+"));
        rules.add(new GradeRule(60, 69.99, "B"));
        rules.add(new GradeRule(50, 59.99, "C"));
        rules.add(new GradeRule(40, 49.99, "D"));
        rules.add(new GradeRule(0, 39.99, "F"));
        return rules;
    }

    private class MarksheetRenderer extends DefaultTableCellRenderer
    {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            int modelColumn = table.convertColumnIndexToModel(column);
            int gradeColumn = 6 + tableModel.getSubjects().size();
            int percentColumn = 5 + tableModel.getSubjects().size();
            if (!isSelected)
            {
                component.setBackground(Color.WHITE);
                if (modelColumn >= 4 + tableModel.getSubjects().size())
                {
                    component.setBackground(new Color(240, 247, 255));
                }
                if (modelColumn == gradeColumn)
                {
                    String grade = String.valueOf(value);
                    if ("F".equalsIgnoreCase(grade))
                    {
                        component.setBackground(new Color(255, 230, 230));
                    } else
                    {
                        component.setBackground(new Color(230, 255, 235));
                    }
                }
                if (modelColumn == percentColumn) {
                    component.setBackground(new Color(248, 248, 248));
                }
            }
            if(modelColumn == 2)
            {
                setHorizontalAlignment(LEFT);
            }
            else
            {
                setHorizontalAlignment(CENTER);
                setHorizontalAlignment(CENTER);
            }
            return component;
        }
    }
}