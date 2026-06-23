/*
package marksheet;

import javax.swing.table.AbstractTableModel;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;

public class MarksheetTableModel extends AbstractTableModel
{
    private final List<Subject> subjects;
    private final List<StudentRecord> students;
    private final List<GradeRule> gradeRules;
    private StudentRecord lastDeletedStudent;
    private int lastDeletedIndex = -1;
    public MarksheetTableModel(List<Subject> subjects, List<StudentRecord> students, List<GradeRule> gradeRules)
    {
        this.subjects = subjects;
        this.students = students;
        this.gradeRules = gradeRules;
    }

    @Override
    public int getRowCount() {
        return students.size();
    }

    @Override
    public int getColumnCount() {
        return 7 + subjects.size();
    }

    @Override
    public String getColumnName(int column)
    {
        if(column == 0) return "Rank";
        if(column == 1) return "Roll No";
        if(column == 2) return "Name";
        if(column == 3) return "Section";
        if(column >= 4 && column < 4 + subjects.size())
        {
            Subject subject = subjects.get(column - 4);
            return subject.getName();
        }
        if(column == 4 + subjects.size()) return "Total";
        if(column == 5 + subjects.size()) return "%";
        if(column == 6 + subjects.size()) return "Grade";

        return "";
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex)
    {
        return columnIndex > 0 && columnIndex < 4 + subjects.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex)
    {
        StudentRecord student = students.get(rowIndex);
        if(columnIndex == 0)
        {
            List<StudentRecord> sorted = new ArrayList<>(students);
            sorted.sort((a,b) -> Double.compare(calculatePercentage(b), calculatePercentage(a)));
            return sorted.indexOf(student) + 1;
        }
        if(columnIndex == 1) return student.getRollNo();
        if(columnIndex == 2) return student.getName();
        if(columnIndex == 3) return student.getSection();
        if(columnIndex >= 4 && columnIndex < 4 + subjects.size())
        {
            return student.getMark(columnIndex - 4);
        }
        if(columnIndex == 4 + subjects.size())
            return round(calculateTotal(student));
        if(columnIndex == 5 + subjects.size())
            return round(calculatePercentage(student));
        if(columnIndex == 6 + subjects.size())
            return calculateGrade(student);
        return null;
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex)
    {
        StudentRecord student = students.get(rowIndex);
        try
        {
            if (columnIndex == 1)
            {
                String newRoll = String.valueOf(value).trim();
                if(!newRoll.matches("\\d+"))
                {
                    throw new IllegalArgumentException("Roll Number must contain only digits.");
                }
                for(int i = 0; i < students.size(); i++)
                {
                    if(i != rowIndex && students.get(i).getRollNo().equals(newRoll))
                    {
                        throw new IllegalArgumentException("Roll Number already exists");
                    }
                }
                student.setRollNo(newRoll);
            }
            else if (columnIndex == 2)
            {
                String newName = String.valueOf(value).trim();
                if(newName.isEmpty())
                {
                    throw new IllegalArgumentException("Name cannot be empty.");
                }

                if(!newName.matches("[A-Za-z ]+"))
                {
                    throw new IllegalArgumentException("Name must contain only alphabets.");
                }
                student.setName(newName);
            }
            else if(columnIndex == 3)
            {
                String section = String.valueOf(value).trim().toUpperCase();
                if(!section.matches("[ABCD]"))
                {
                    throw new IllegalArgumentException("Section must be A, B, C or D.");
                }
                student.setSection(section);
            }
            else if(columnIndex >= 4 && columnIndex < 4 + subjects.size())
            {
                int subjectIndex = columnIndex - 4;
                double mark = Double.parseDouble(String.valueOf(value).trim());
                double max = subjects.get(subjectIndex).getMaxMarks();
                if(mark < 0 || mark > max)
                {
                    throw new IllegalArgumentException("Marks must be between 0 and " + max);
                }
                student.setMark(subjectIndex, mark);
            }
            fireTableCellUpdated(rowIndex, columnIndex);
            fireTableRowsUpdated(rowIndex, rowIndex);
            try
            {
                CsvStore.save(new File("marksheet_data.csv"), subjects, students, gradeRules);
            }
            catch(Exception ex)
            {
                ex.printStackTrace();
            }

        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            //fireTableRowsUpdated(rowIndex, rowIndex);
            //fireTableDataChanged();
        }
    }

    public void addStudent()
    {
        */
/*students.add(new StudentRecord("", "", "", subjects.size()));
        fireTableDataChanged();*//*

        int row = students.size();
        students.add(new StudentRecord("", "", "", subjects.size()));
        fireTableRowsInserted(row, row);
        try
        {
            CsvStore.save(new File("marksheet_data.csv"), subjects, students, gradeRules);
        }
        catch(Exception ex)
        {
            ex.printStackTrace();
        }
    }

    public void removeStudent(int row)
    {

        if(row >= 0 && row < students.size())
        {
            lastDeletedStudent = students.get(row);
            lastDeletedIndex = row;
            lastDeletedStudent = students.get(row);
            lastDeletedIndex = row;
            students.remove(row);
            fireTableRowsDeleted(row, row);
            try
            {
                CsvStore.save(new File("marksheet_data.csv"), subjects, students, gradeRules);
            }
            catch(Exception ex)
            {
                ex.printStackTrace();
            }
        }
    }

    public void undoDelete()
    {
        if(lastDeletedStudent != null)
        {
            students.add(lastDeletedIndex, lastDeletedStudent);
            lastDeletedStudent = null;
            lastDeletedIndex = -1;
            fireTableDataChanged();
            try
            {
                CsvStore.save(new File("marksheet_data.csv"), subjects, students, gradeRules);
            }
            catch(Exception ex)
            {
                ex.printStackTrace();
            }
        }
    }
    public void addSubject(String name, double maxMarks)
    {
        subjects.add(new Subject(name, maxMarks));
        for (StudentRecord student : students)
        {
            student.ensureSubjectCount(subjects.size());
        }
        fireTableStructureChanged();
    }

    public void removeSubject(int index)
    {
        if (index >= 0 && index < subjects.size())
        {
            subjects.remove(index);
            for (StudentRecord student : students)
            {
                student.ensureSubjectCount(subjects.size());
            }
            fireTableStructureChanged();
        }
    }

    public double calculateTotal(StudentRecord student)
    {
        double total = 0;
        for (double mark : student.getMarks())
        {
            total += mark;
        }
        return total;
    }

    public double calculateMaxTotal()
    {
        double total = 0;
        for (Subject subject : subjects)
        {
            total += subject.getMaxMarks();
        }
        return total;
    }

    public double calculatePercentage(StudentRecord student)
    {
        double maxTotal = calculateMaxTotal();
        if (maxTotal <= 0) return 0;
        return (calculateTotal(student) / maxTotal) * 100.0;
    }

    public String calculateGrade(StudentRecord student)
    {
        double percentage = calculatePercentage(student);
        List<GradeRule> sorted = new ArrayList<>(gradeRules);
        sorted.sort(Comparator.comparingDouble(GradeRule::getMinPercentage).reversed());
        for (GradeRule rule : sorted)
        {
            if (rule.matches(percentage))
            {
                return rule.getGrade();
            }
        }
        return "N/A";
    }

    public boolean canUndoDelete()
    {
        return lastDeletedStudent != null;
    }
    @Override
    public Class<?> getColumnClass(int columnIndex)
    {
        if(columnIndex == 0)
            return Integer.class;
        if(columnIndex == 1)
            return String.class;
        if(columnIndex == 2)
            return String.class;
        if(columnIndex == 3)
            return String.class;
        if(columnIndex >= 4 && columnIndex < 4 + subjects.size())
        {
            return Double.class;
        }
        if(columnIndex == 4 + subjects.size())
            return Double.class;
        if(columnIndex == 5 + subjects.size())
            return Double.class;
        return String.class;
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    public List<StudentRecord> getStudents() {
        return students;
    }

    public List<GradeRule> getGradeRules() {
        return gradeRules;
    }

    public void reload(List<Subject> newSubjects, List<StudentRecord> newStudents, List<GradeRule> newGradeRules)
    {
        subjects.clear();
        subjects.addAll(newSubjects);
        students.clear();
        students.addAll(newStudents);
        gradeRules.clear();
        gradeRules.addAll(newGradeRules);
        for (StudentRecord student : students)
        {
            student.ensureSubjectCount(subjects.size());
        }
        fireTableStructureChanged();
        //fireTableDataChanged();
    }


    private static double round(double value)
    {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String format(double value)
    {
        if (value == Math.rint(value))
        {
            return String.valueOf((int) value);
        }
        return String.valueOf(value);
    }
}
*/
package marksheet;

import javax.swing.table.AbstractTableModel;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JOptionPane;

public class MarksheetTableModel extends AbstractTableModel
{
    private final List<Subject> subjects;
    private final List<StudentRecord> students;
    private final List<GradeRule> gradeRules;
    private StudentRecord lastDeletedStudent;
    private int lastDeletedIndex = -1;

    // ── Rank cache ────────────────────────────────────────────────────────────
    // Rebuilt only when data changes, not on every cell render.
    // Previously getValueAt() sorted the entire list on EVERY cell paint call —
    // with 50 students that was 50 sorts per repaint, O(n² log n) total.
    private int[] rankCache = new int[0];
    private boolean rankDirty = true;

    private void invalidateRank() { rankDirty = true; }

    private int getRank(int rowIndex)
    {
        if (rankDirty || rankCache.length != students.size())
        {
            int n = students.size();
            rankCache = new int[n];
            double[] pct = new double[n];
            for (int i = 0; i < n; i++)
                pct[i] = calculatePercentage(students.get(i));

            // rank = 1 + count of students with strictly higher percentage (handles ties)
            for (int i = 0; i < n; i++)
            {
                int rank = 1;
                for (int j = 0; j < n; j++)
                    if (pct[j] > pct[i]) rank++;
                rankCache[i] = rank;
            }
            rankDirty = false;
        }
        return rankCache[rowIndex];
    }
    // ─────────────────────────────────────────────────────────────────────────

    public MarksheetTableModel(List<Subject> subjects, List<StudentRecord> students, List<GradeRule> gradeRules)
    {
        this.subjects = subjects;
        this.students = students;
        this.gradeRules = gradeRules;
    }

    @Override
    public int getRowCount() { return students.size(); }

    @Override
    public int getColumnCount() { return 7 + subjects.size(); }

    @Override
    public String getColumnName(int column)
    {
        if (column == 0) return "Rank";
        if (column == 1) return "Roll No";
        if (column == 2) return "Name";
        if (column == 3) return "Section";
        if (column >= 4 && column < 4 + subjects.size())
            return subjects.get(column - 4).getName();
        if (column == 4 + subjects.size()) return "Total";
        if (column == 5 + subjects.size()) return "%";
        if (column == 6 + subjects.size()) return "Grade";
        return "";
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex)
    {
        return columnIndex > 0 && columnIndex < 4 + subjects.size();
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex)
    {
        StudentRecord student = students.get(rowIndex);
        if (columnIndex == 0) return getRank(rowIndex);   // O(1) after first build
        if (columnIndex == 1) return student.getRollNo();
        if (columnIndex == 2) return student.getName();
        if (columnIndex == 3) return student.getSection();
        if (columnIndex >= 4 && columnIndex < 4 + subjects.size())
            return student.getMark(columnIndex - 4);
        if (columnIndex == 4 + subjects.size()) return round(calculateTotal(student));
        if (columnIndex == 5 + subjects.size()) return round(calculatePercentage(student));
        if (columnIndex == 6 + subjects.size()) return calculateGrade(student);
        return null;
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex)
    {
        StudentRecord student = students.get(rowIndex);
        try
        {
            if (columnIndex == 1)
            {
                String newRoll = String.valueOf(value).trim();
                if (!newRoll.matches("\\d+"))
                    throw new IllegalArgumentException("Roll Number must contain only digits.");
                for (int i = 0; i < students.size(); i++)
                    if (i != rowIndex && students.get(i).getRollNo().equals(newRoll))
                        throw new IllegalArgumentException("Roll Number already exists.");
                student.setRollNo(newRoll);
            }
            else if (columnIndex == 2)
            {
                String newName = String.valueOf(value).trim();
                if (newName.isEmpty())
                    throw new IllegalArgumentException("Name cannot be empty.");
                if (!newName.matches("[A-Za-z ]+"))
                    throw new IllegalArgumentException("Name must contain only alphabets.");
                student.setName(newName);
            }
            else if (columnIndex == 3)
            {
                String section = String.valueOf(value).trim().toUpperCase();
                if (!section.matches("[ABCD]"))
                    throw new IllegalArgumentException("Section must be A, B, C or D.");
                student.setSection(section);
            }
            else if (columnIndex >= 4 && columnIndex < 4 + subjects.size())
            {
                int subjectIndex = columnIndex - 4;
                double mark = Double.parseDouble(String.valueOf(value).trim());
                double max  = subjects.get(subjectIndex).getMaxMarks();
                if (mark < 0 || mark > max)
                    throw new IllegalArgumentException("Marks must be between 0 and " + max);
                student.setMark(subjectIndex, mark);
            }

            invalidateRank();                              // data changed → stale rank
            fireTableCellUpdated(rowIndex, columnIndex);
            fireTableRowsUpdated(rowIndex, rowIndex);
            autoSaveCsv();
        }
        catch (Exception ex)
        {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void addStudent()
    {
        int row = students.size();
        students.add(new StudentRecord("", "", "", subjects.size()));
        invalidateRank();
        fireTableRowsInserted(row, row);
        autoSaveCsv();
    }

    public void removeStudent(int row)
    {
        if (row >= 0 && row < students.size())
        {
            lastDeletedStudent = students.get(row);
            lastDeletedIndex   = row;
            students.remove(row);
            invalidateRank();
            fireTableRowsDeleted(row, row);
            autoSaveCsv();
        }
    }

    public void undoDelete()
    {
        if (lastDeletedStudent != null)
        {
            students.add(lastDeletedIndex, lastDeletedStudent);
            lastDeletedStudent = null;
            lastDeletedIndex   = -1;
            invalidateRank();
            fireTableDataChanged();
            autoSaveCsv();
        }
    }

    public void addSubject(String name, double maxMarks)
    {
        subjects.add(new Subject(name, maxMarks));
        for (StudentRecord student : students)
            student.ensureSubjectCount(subjects.size());
        invalidateRank();
        fireTableStructureChanged();
    }

    public void removeSubject(int index)
    {
        if (index >= 0 && index < subjects.size())
        {
            subjects.remove(index);
            for (StudentRecord student : students)
                student.ensureSubjectCount(subjects.size());
            invalidateRank();
            fireTableStructureChanged();
        }
    }

    public void reload(List<Subject> newSubjects, List<StudentRecord> newStudents, List<GradeRule> newGradeRules)
    {
        subjects.clear();   subjects.addAll(newSubjects);
        students.clear();   students.addAll(newStudents);
        gradeRules.clear(); gradeRules.addAll(newGradeRules);
        for (StudentRecord student : students)
            student.ensureSubjectCount(subjects.size());
        invalidateRank();
        fireTableStructureChanged();
    }

    // ── Calculations ──────────────────────────────────────────────────────────

    public double calculateTotal(StudentRecord student)
    {
        double total = 0;
        for (double mark : student.getMarks()) total += mark;
        return total;
    }

    public double calculateMaxTotal()
    {
        double total = 0;
        for (Subject subject : subjects) total += subject.getMaxMarks();
        return total;
    }

    public double calculatePercentage(StudentRecord student)
    {
        double maxTotal = calculateMaxTotal();
        if (maxTotal <= 0) return 0;
        return (calculateTotal(student) / maxTotal) * 100.0;
    }

    public String calculateGrade(StudentRecord student)
    {
        double percentage = calculatePercentage(student);
        List<GradeRule> sorted = new ArrayList<>(gradeRules);
        sorted.sort(Comparator.comparingDouble(GradeRule::getMinPercentage).reversed());
        for (GradeRule rule : sorted)
            if (rule.matches(percentage)) return rule.getGrade();
        return "N/A";
    }

    public boolean canUndoDelete() { return lastDeletedStudent != null; }

    @Override
    public Class<?> getColumnClass(int columnIndex)
    {
        if (columnIndex == 0) return Integer.class;
        if (columnIndex == 1) return String.class;
        if (columnIndex == 2) return String.class;
        if (columnIndex == 3) return String.class;
        if (columnIndex >= 4 && columnIndex < 4 + subjects.size()) return Double.class;
        if (columnIndex == 4 + subjects.size()) return Double.class;
        if (columnIndex == 5 + subjects.size()) return Double.class;
        return String.class;
    }

    public List<Subject>       getSubjects()   { return subjects; }
    public List<StudentRecord> getStudents()   { return students; }
    public List<GradeRule>     getGradeRules() { return gradeRules; }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void autoSaveCsv()
    {
        try { CsvStore.save(new File("marksheet_data.csv"), subjects, students, gradeRules); }
        catch (Exception ex) { ex.printStackTrace(); }
    }

    private static double round(double value)
    {
        return Math.round(value * 100.0) / 100.0;
    }
}
