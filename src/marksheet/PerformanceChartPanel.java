/*
package marksheet;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
//import org.jfree.ui.RectangleAnchor;
//import org.jfree.ui.TextAnchor;
public class PerformanceChartPanel extends JPanel
{
    private final MarksheetTableModel tableModel;
    private final DefaultCategoryDataset dataset;
    private JLabel topperLabel;
    private JLabel averageLabel;
    private JFreeChart chart;
    private JLabel studentCountLabel;
    private JLabel highestLabel;
    private JLabel lowestLabel;
    private JLabel gradeDistributionLabel;
    private JComboBox<String> graphTypeCombo;
    private JLabel sectionALabel;
    private JLabel sectionBLabel;
    private JLabel sectionCLabel;
    private JLabel sectionDLabel;
    public PerformanceChartPanel(MarksheetTableModel tableModel)
    {
        this.tableModel = tableModel;
        dataset = new DefaultCategoryDataset();
        //rebuildDataset();
        //avgMarker.setLabel(String.format("Average %.2f%%", average));
        //avgMarker.setLabelAnchor(RectangleAnchor.TOP_LEFT);
        //avgMarker.setLabelTextAnchor(TextAnchor.BOTTOM_LEFT);
        setLayout(new BorderLayout());
        JPanel graphControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        graphControlPanel.add(new JLabel("Graph Type:"));
        //graphTypeCombo = new JComboBox<>(new String[]{"Overall Performance", "Top 5 Students", "Grade wise distribution"});
        graphTypeCombo = new JComboBox<>(
                new String[]{
                        "Overall Performance",
                        "Top 5 Students",
                        "Grade Distribution",
                        "Subject Performance",
                        "Section Performance"
                }
        );
        buildOverallDataset();
        chart = ChartFactory.createLineChart("Student's Performance Graph", "Students", "Percentage", dataset);
        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.BLACK);
        plot.setDomainGridlinePaint(Color.BLACK);
        plot.setDomainGridlinesVisible(true);
        plot.setRangeGridlinesVisible(true);
        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        renderer.setSeriesLinesVisible(0, true);
        renderer.setSeriesShapesVisible(0, true);
        plot.setRenderer(renderer);
        double total = 0;
        for(StudentRecord student : tableModel.getStudents())
        {
            total += tableModel.calculatePercentage(student);
        }
        double average = tableModel.getStudents().isEmpty() ? 0 : total / tableModel.getStudents().size();
        ValueMarker avgMarker = new ValueMarker(average);
        avgMarker.setStroke(new BasicStroke(2.0f));
        plot.addRangeMarker(avgMarker);
        CategoryAxis axis = plot.getDomainAxis();
        axis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        //CategoryPlot plot = chart.getCategoryPlot();
        graphTypeCombo.addActionListener(e ->
        {
            refreshChart();
        });
        graphControlPanel.add(graphTypeCombo);
        JPanel infoPanel = new JPanel(new GridLayout(6, 1));
        studentCountLabel = new JLabel();
        topperLabel = new JLabel();
        averageLabel = new JLabel();
        highestLabel = new JLabel();
        lowestLabel = new JLabel();
        gradeDistributionLabel = new JLabel();
        sectionALabel = new JLabel();
        sectionBLabel = new JLabel();
        sectionCLabel = new JLabel();
        sectionDLabel = new JLabel();
        infoPanel.add(studentCountLabel);
        infoPanel.add(topperLabel);
        infoPanel.add(averageLabel);
        infoPanel.add(highestLabel);
        infoPanel.add(lowestLabel);
        infoPanel.add(gradeDistributionLabel);
        JPanel sectionStatsPanel = new JPanel(new GridLayout(4,1));
        sectionStatsPanel.setBorder(BorderFactory.createTitledBorder("Section Statistics"));
        sectionStatsPanel.add(sectionALabel);
        sectionStatsPanel.add(sectionBLabel);
        sectionStatsPanel.add(sectionCLabel);
        sectionStatsPanel.add(sectionDLabel);
        //add(infoPanel, BorderLayout.NORTH);
        //add(new ChartPanel(chart), BorderLayout.CENTER);
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(infoPanel, BorderLayout.NORTH);
        northPanel.add(graphControlPanel, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);
        //add(new ChartPanel(chart), BorderLayout.CENTER);
        ChartPanel chartPanel = new ChartPanel(chart);
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(chartPanel, BorderLayout.CENTER);
        centerPanel.add(sectionStatsPanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
        updateStatistics();
        updateSectionStatistics();
    }
    */
/*public void refreshChart()
    {
        rebuildDataset();
    }*//*

    public void refreshChart() {
        rebuildDataset();
        updateStatistics();
        updateSectionStatistics();
        String selectedGraph = (String) graphTypeCombo.getSelectedItem();
        CategoryPlot plot = chart.getCategoryPlot();
        plot.clearRangeMarkers();
        double total = 0;
        for (StudentRecord student : tableModel.getStudents())
        {
            total += tableModel.calculatePercentage(student);
        }
        double average = tableModel.getStudents().isEmpty() ? 0 : total / tableModel.getStudents().size();
        ValueMarker avgMarker = new ValueMarker(average);
        avgMarker.setStroke(new BasicStroke(2.0f));
        avgMarker.setLabel(String.format("Average %.2f%%", average));
        plot.addRangeMarker(avgMarker);
        if(selectedGraph.equals("Grade Distribution"))
        {
            plot.getDomainAxis().setLabel("Grades");
            plot.getRangeAxis().setLabel("Number of Students");
        }
        else if(selectedGraph.equals("Subject Performance"))
        {
            plot.getDomainAxis().setLabel("Subjects");
            plot.getRangeAxis().setLabel("Average Marks");
        }
        else if(selectedGraph.equals("Section Performance"))
        {
            plot.getDomainAxis().setLabel("Sections");
            plot.getRangeAxis().setLabel("Average Percentage");
        }
        else
        {
            plot.getDomainAxis().setLabel("Students");
            plot.getRangeAxis().setLabel("Percentage");
        }
    }
    private void buildOverallDataset()
    {
        dataset.clear();
        for(StudentRecord student : tableModel.getStudents())
        {
            String name = student.getName();
            if(name == null || name.trim().isEmpty())
            {
                name = student.getRollNo();
            }
            dataset.addValue(tableModel.calculatePercentage(student), "Percentage", name);
        }
    }
    private void buildTop5Dataset()
    {
        dataset.clear();
        List<StudentRecord> students = new ArrayList<>(tableModel.getStudents());
        students.sort(
                (a,b) -> Double.compare(
                        tableModel.calculatePercentage(b),
                        tableModel.calculatePercentage(a)
                )
        );

        int limit = Math.min(5, students.size());
        for(int i = 0; i < limit; i++)
        {
            StudentRecord student = students.get(i);
            String name = student.getName();
            if(name == null || name.trim().isEmpty())
            {
                name = student.getRollNo();
            }
            dataset.addValue(tableModel.calculatePercentage(student), "Percentage", name);
        }
    }
    private void buildGradeDistributionDataset()
    {
        dataset.clear();
        int aPlus = 0;
        int a = 0;
        int bPlus = 0;
        int b = 0;
        int c = 0;
        int d = 0;
        int f = 0;
        for(StudentRecord student : tableModel.getStudents())
        {
            String grade = tableModel.calculateGrade(student);
            switch(grade)
            {
                case "A+" -> aPlus++;
                case "A"  -> a++;
                case "B+" -> bPlus++;
                case "B"  -> b++;
                case "C"  -> c++;
                case "D"  -> d++;
                default   -> f++;
            }
        }
        dataset.addValue(aPlus,"Students","A+");
        dataset.addValue(a,"Students","A");
        dataset.addValue(bPlus,"Students","B+");
        dataset.addValue(b,"Students","B");
        dataset.addValue(c,"Students","C");
        dataset.addValue(d,"Students","D");
        dataset.addValue(f,"Students","F");
    }
    private void updateStatistics()
    {

        if(tableModel.getStudents().isEmpty())
        {
            studentCountLabel.setText("Total Students: 0");
            topperLabel.setText("Topper: N/A");
            averageLabel.setText("Average: N/A");
            highestLabel.setText("Highest Score: N/A");
            lowestLabel.setText("Lowest Score: N/A");
            gradeDistributionLabel.setText("Grades: N/A");
            return;
        }
        StudentRecord topper = null;
        double highest = -1;
        double lowest = 101;
        double total = 0;
        int aPlus = 0;
        int a = 0;
        int b = 0;
        int bPlus =0;
        int c = 0;
        int d = 0;
        int f = 0;
        for(StudentRecord student : tableModel.getStudents())
        {
            double percentage = tableModel.calculatePercentage(student);
            total += percentage;
            if(percentage > highest)
            {
                highest = percentage;
                topper = student;
            }
            if(percentage < lowest)
            {
                lowest = percentage;
            }
            String grade = tableModel.calculateGrade(student);
            switch(grade) {
                case "A+":
                    aPlus++;
                    break;
                case "A":
                    a++;
                    break;
                case "B":
                    b++;
                    break;
                case "B+":
                    bPlus++;
                    break;
                case "C":
                    c++;
                    break;
                case "D":
                    d++;
                    break;
                default:
                    f++;
            }
        }
        double average = total / tableModel.getStudents().size();
        String topperName = topper.getName();
        if(topperName == null || topperName.trim().isEmpty())
        {
            topperName = topper.getRollNo();
        }
        studentCountLabel.setText("Total Students: " + tableModel.getStudents().size());
        topperLabel.setText(String.format("Class Topper: %s (%.2f%%)", topperName, highest));
        averageLabel.setText(String.format("Class Average: %.2f%%", average));
        highestLabel.setText(String.format("Highest Score: %.2f%%", highest));
        lowestLabel.setText(String.format("Lowest Score: %.2f%%", lowest));
        */
/*gradeDistributionLabel.setText(
                String.format(
                        "<html>Grade Distribution:<br>"
                                + "A+:%d  A:%d  B+:%d  B:%d  C:%d  D:%d  F:%d"
                                + "</html>",
                        aPlus, a, bPlus, b, c, d, f
                )
        );*//*

        System.out.println();
        gradeDistributionLabel.setText(String.format("Grades\n A+:%d A:%d B+:%d B:%d C:%d D:%d F:%d", aPlus, a, bPlus, b, c, d, f));
    }
    private void buildSubjectPerformanceDataset()
    {
        dataset.clear();
        List<Subject> subjects = tableModel.getSubjects();
        for(int i = 0; i < subjects.size(); i++)
        {
            Subject subject = subjects.get(i);
            double totalMarks = 0;
            for(StudentRecord student : tableModel.getStudents())
            {
                totalMarks += student.getMark(i);
            }
            double average = tableModel.getStudents().isEmpty() ? 0 : totalMarks / tableModel.getStudents().size();
            dataset.addValue(average, "Average Marks", subject.getName());
        }
    }
    private void buildSectionPerformanceDataset()
    {
        dataset.clear();
        String[] sections = {"A", "B", "C", "D"};
        for(String section : sections)
        {
            double total = 0;
            int count = 0;
            for(StudentRecord student : tableModel.getStudents())
            {
                if(section.equals(student.getSection()))
                {
                    total += tableModel.calculatePercentage(student);
                    count++;
                }
            }
            double average = count == 0 ? 0 : total / count;
            dataset.addValue(average, "Average Percentage", section);
        }
    }
    private void updateSectionStatistics()
    {
        updateSectionLabel("A", sectionALabel);
        updateSectionLabel("B", sectionBLabel);
        updateSectionLabel("C", sectionCLabel);
        updateSectionLabel("D", sectionDLabel);
    }
    private void updateSectionLabel(String section, JLabel label)
    {
        int students = 0;
        int pass = 0;
        int fail = 0;
        double totalPercentage = 0;
        for(StudentRecord student : tableModel.getStudents())
        {
            if(section.equalsIgnoreCase(student.getSection()))
            {
                students++;
                double percentage = tableModel.calculatePercentage(student);
                totalPercentage += percentage;
                String grade = tableModel.calculateGrade(student);
                if("F".equalsIgnoreCase(grade))
                {
                    fail++;
                }
                else
                {
                    pass++;
                }
            }
        }

        double average = students == 0 ? 0 : totalPercentage / students;
        label.setText(String.format("%s : %d Students | Avg %.2f%% | Pass %d | Fail %d", section, students, average, pass, fail));
    }
    public void rebuildDataset()
    {
        //String selectedGraph = (String) graphTypeCombo.getSelectedItem();
        String selectedGraph = (String) graphTypeCombo.getSelectedItem();
            if(selectedGraph.equals("Overall Performance"))
            {
                buildOverallDataset();
            }
            else if(selectedGraph.equals("Top 5 Students"))
            {
                buildTop5Dataset();
            }
            else if(selectedGraph.equals("Grade Distribution"))
            {
                buildGradeDistributionDataset();
            }
            else if(selectedGraph.equals("Subject Performance"))
            {
                buildSubjectPerformanceDataset();
            }
            else if(selectedGraph.equals("Section Performance"))
            {
                buildSectionPerformanceDataset();
            }

    }
    public JFreeChart getChart()
    {
        return chart;
    }
}*/

package marksheet;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
//import org.jfree.ui.RectangleAnchor;
//import org.jfree.ui.TextAnchor;
public class PerformanceChartPanel extends JPanel
{
    private final MarksheetTableModel tableModel;
    private final DefaultCategoryDataset dataset;
    private JLabel topperLabel;
    private JLabel averageLabel;
    private JFreeChart chart;
    private JLabel studentCountLabel;
    private JLabel highestLabel;
    private JLabel lowestLabel;
    private JLabel gradeDistributionLabel;
    private JComboBox<String> graphTypeCombo;
    private JLabel sectionALabel;
    private JLabel sectionBLabel;
    private JLabel sectionCLabel;
    private JLabel sectionDLabel;
    public PerformanceChartPanel(MarksheetTableModel tableModel)
    {
        this.tableModel = tableModel;
        dataset = new DefaultCategoryDataset();
        //rebuildDataset();
        //avgMarker.setLabel(String.format("Average %.2f%%", average));
        //avgMarker.setLabelAnchor(RectangleAnchor.TOP_LEFT);
        //avgMarker.setLabelTextAnchor(TextAnchor.BOTTOM_LEFT);
        setLayout(new BorderLayout());
        JPanel graphControlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        graphControlPanel.add(new JLabel("Graph Type:"));
        //graphTypeCombo = new JComboBox<>(new String[]{"Overall Performance", "Top 5 Students", "Grade wise distribution"});
        graphTypeCombo = new JComboBox<>(
                new String[]{
                        "Overall Performance",
                        "Top 5 Students",
                        "Grade Distribution",
                        "Subject Performance",
                        "Section Performance"
                }
        );
        buildOverallDataset();
        chart = ChartFactory.createLineChart("Student's Performance Graph", "Students", "Percentage", dataset);
        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.BLACK);
        plot.setDomainGridlinePaint(Color.BLACK);
        plot.setDomainGridlinesVisible(true);
        plot.setRangeGridlinesVisible(true);
        LineAndShapeRenderer renderer = new LineAndShapeRenderer();
        renderer.setSeriesLinesVisible(0, true);
        renderer.setSeriesShapesVisible(0, true);
        plot.setRenderer(renderer);
        double total = 0;
        for(StudentRecord student : tableModel.getStudents())
        {
            total += tableModel.calculatePercentage(student);
        }
        double average = tableModel.getStudents().isEmpty() ? 0 : total / tableModel.getStudents().size();
        ValueMarker avgMarker = new ValueMarker(average);
        avgMarker.setStroke(new BasicStroke(2.0f));
        plot.addRangeMarker(avgMarker);
        CategoryAxis axis = plot.getDomainAxis();
        axis.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        //CategoryPlot plot = chart.getCategoryPlot();
        graphTypeCombo.addActionListener(e ->
        {
            refreshChart();
        });
        graphControlPanel.add(graphTypeCombo);
        JPanel infoPanel = new JPanel(new GridLayout(6, 1));
        studentCountLabel = new JLabel();
        topperLabel = new JLabel();
        averageLabel = new JLabel();
        highestLabel = new JLabel();
        lowestLabel = new JLabel();
        gradeDistributionLabel = new JLabel();
        sectionALabel = new JLabel();
        sectionBLabel = new JLabel();
        sectionCLabel = new JLabel();
        sectionDLabel = new JLabel();
        infoPanel.add(studentCountLabel);
        infoPanel.add(topperLabel);
        infoPanel.add(averageLabel);
        infoPanel.add(highestLabel);
        infoPanel.add(lowestLabel);
        infoPanel.add(gradeDistributionLabel);
        JPanel sectionStatsPanel = new JPanel(new GridLayout(4,1));
        sectionStatsPanel.setBorder(BorderFactory.createTitledBorder("Section Statistics"));
        sectionStatsPanel.add(sectionALabel);
        sectionStatsPanel.add(sectionBLabel);
        sectionStatsPanel.add(sectionCLabel);
        sectionStatsPanel.add(sectionDLabel);
        //add(infoPanel, BorderLayout.NORTH);
        //add(new ChartPanel(chart), BorderLayout.CENTER);
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(infoPanel, BorderLayout.NORTH);
        northPanel.add(graphControlPanel, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);
        //add(new ChartPanel(chart), BorderLayout.CENTER);
        ChartPanel chartPanel = new ChartPanel(chart);
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(chartPanel, BorderLayout.CENTER);
        centerPanel.add(sectionStatsPanel, BorderLayout.SOUTH);
        add(centerPanel, BorderLayout.CENTER);
        // Populate chart + all stats immediately on construction
        refreshChart();
    }
    /*public void refreshChart()
    {
        rebuildDataset();
    }*/
    public void refreshChart() {
        rebuildDataset();
        updateStatistics();
        updateSectionStatistics();
        String selectedGraph = (String) graphTypeCombo.getSelectedItem();
        CategoryPlot plot = chart.getCategoryPlot();
        plot.clearRangeMarkers();
        double total = 0;
        for (StudentRecord student : tableModel.getStudents())
        {
            total += tableModel.calculatePercentage(student);
        }
        double average = tableModel.getStudents().isEmpty() ? 0 : total / tableModel.getStudents().size();
        ValueMarker avgMarker = new ValueMarker(average);
        avgMarker.setStroke(new BasicStroke(2.0f));
        avgMarker.setLabel(String.format("Average %.2f%%", average));
        plot.addRangeMarker(avgMarker);
        if(selectedGraph.equals("Grade Distribution"))
        {
            plot.getDomainAxis().setLabel("Grades");
            plot.getRangeAxis().setLabel("Number of Students");
        }
        else if(selectedGraph.equals("Subject Performance"))
        {
            plot.getDomainAxis().setLabel("Subjects");
            plot.getRangeAxis().setLabel("Average Marks");
        }
        else if(selectedGraph.equals("Section Performance"))
        {
            plot.getDomainAxis().setLabel("Sections");
            plot.getRangeAxis().setLabel("Average Percentage");
        }
        else
        {
            plot.getDomainAxis().setLabel("Students");
            plot.getRangeAxis().setLabel("Percentage");
        }
    }
    private void buildOverallDataset()
    {
        dataset.clear();
        for(StudentRecord student : tableModel.getStudents())
        {
            String name = student.getName();
            if(name == null || name.trim().isEmpty())
            {
                name = student.getRollNo();
            }
            dataset.addValue(tableModel.calculatePercentage(student), "Percentage", name);
        }
    }
    private void buildTop5Dataset()
    {
        dataset.clear();
        List<StudentRecord> students = new ArrayList<>(tableModel.getStudents());
        students.sort(
                (a,b) -> Double.compare(
                        tableModel.calculatePercentage(b),
                        tableModel.calculatePercentage(a)
                )
        );

        int limit = Math.min(5, students.size());
        for(int i = 0; i < limit; i++)
        {
            StudentRecord student = students.get(i);
            String name = student.getName();
            if(name == null || name.trim().isEmpty())
            {
                name = student.getRollNo();
            }
            dataset.addValue(tableModel.calculatePercentage(student), "Percentage", name);
        }
    }
    private void buildGradeDistributionDataset()
    {
        dataset.clear();
        int aPlus = 0;
        int a = 0;
        int bPlus = 0;
        int b = 0;
        int c = 0;
        int d = 0;
        int f = 0;
        for(StudentRecord student : tableModel.getStudents())
        {
            String grade = tableModel.calculateGrade(student);
            switch(grade)
            {
                case "A+" -> aPlus++;
                case "A"  -> a++;
                case "B+" -> bPlus++;
                case "B"  -> b++;
                case "C"  -> c++;
                case "D"  -> d++;
                default   -> f++;
            }
        }
        dataset.addValue(aPlus,"Students","A+");
        dataset.addValue(a,"Students","A");
        dataset.addValue(bPlus,"Students","B+");
        dataset.addValue(b,"Students","B");
        dataset.addValue(c,"Students","C");
        dataset.addValue(d,"Students","D");
        dataset.addValue(f,"Students","F");
    }
    private void updateStatistics()
    {

        if(tableModel.getStudents().isEmpty())
        {
            studentCountLabel.setText("Total Students: 0");
            topperLabel.setText("Topper: N/A");
            averageLabel.setText("Average: N/A");
            highestLabel.setText("Highest Score: N/A");
            lowestLabel.setText("Lowest Score: N/A");
            gradeDistributionLabel.setText("Grades: N/A");
            return;
        }
        StudentRecord topper = null;
        double highest = -1;
        double lowest = 101;
        double total = 0;
        int aPlus = 0;
        int a = 0;
        int b = 0;
        int bPlus =0;
        int c = 0;
        int d = 0;
        int f = 0;
        for(StudentRecord student : tableModel.getStudents())
        {
            double percentage = tableModel.calculatePercentage(student);
            total += percentage;
            if(percentage > highest)
            {
                highest = percentage;
                topper = student;
            }
            if(percentage < lowest)
            {
                lowest = percentage;
            }
            String grade = tableModel.calculateGrade(student);
            switch(grade) {
                case "A+":
                    aPlus++;
                    break;
                case "A":
                    a++;
                    break;
                case "B":
                    b++;
                    break;
                case "B+":
                    bPlus++;
                    break;
                case "C":
                    c++;
                    break;
                case "D":
                    d++;
                    break;
                default:
                    f++;
            }
        }
        double average = total / tableModel.getStudents().size();
        String topperName = topper.getName();
        if(topperName == null || topperName.trim().isEmpty())
        {
            topperName = topper.getRollNo();
        }
        studentCountLabel.setText("Total Students: " + tableModel.getStudents().size());
        topperLabel.setText(String.format("Class Topper: %s (%.2f%%)", topperName, highest));
        averageLabel.setText(String.format("Class Average: %.2f%%", average));
        highestLabel.setText(String.format("Highest Score: %.2f%%", highest));
        lowestLabel.setText(String.format("Lowest Score: %.2f%%", lowest));
        /*gradeDistributionLabel.setText(
                String.format(
                        "<html>Grade Distribution:<br>"
                                + "A+:%d  A:%d  B+:%d  B:%d  C:%d  D:%d  F:%d"
                                + "</html>",
                        aPlus, a, bPlus, b, c, d, f
                )
        );*/
        System.out.println();
        //gradeDistributionLabel.setText(String.format("Grades\n A+:%d A:%d B+:%d B:%d C:%d D:%d F:%d", aPlus, a, bPlus, b, c, d, f));
    }
    private void buildSubjectPerformanceDataset()
    {
        dataset.clear();
        List<Subject> subjects = tableModel.getSubjects();
        for(int i = 0; i < subjects.size(); i++)
        {
            Subject subject = subjects.get(i);
            double totalMarks = 0;
            for(StudentRecord student : tableModel.getStudents())
            {
                totalMarks += student.getMark(i);
            }
            double average = tableModel.getStudents().isEmpty() ? 0 : totalMarks / tableModel.getStudents().size();
            dataset.addValue(average, "Average Marks", subject.getName());
        }
    }
    private void buildSectionPerformanceDataset()
    {
        dataset.clear();
        String[] sections = {"A", "B", "C", "D"};
        for(String section : sections)
        {
            double total = 0;
            int count = 0;
            for(StudentRecord student : tableModel.getStudents())
            {
                if(section.equals(student.getSection()))
                {
                    total += tableModel.calculatePercentage(student);
                    count++;
                }
            }
            double average = count == 0 ? 0 : total / count;
            dataset.addValue(average, "Average Percentage", section);
        }
    }
    private void updateSectionStatistics()
    {
        updateSectionLabel("A", sectionALabel);
        updateSectionLabel("B", sectionBLabel);
        updateSectionLabel("C", sectionCLabel);
        updateSectionLabel("D", sectionDLabel);
    }
    private void updateSectionLabel(String section, JLabel label)
    {
        int students = 0;
        int pass = 0;
        int fail = 0;
        double totalPercentage = 0;
        for(StudentRecord student : tableModel.getStudents())
        {
            if(section.equalsIgnoreCase(student.getSection()))
            {
                students++;
                double percentage = tableModel.calculatePercentage(student);
                totalPercentage += percentage;
                String grade = tableModel.calculateGrade(student);
                if("F".equalsIgnoreCase(grade))
                {
                    fail++;
                }
                else
                {
                    pass++;
                }
            }
        }

        double average = students == 0 ? 0 : totalPercentage / students;
        label.setText(String.format("%s : %d Students | Avg %.2f%% | Pass %d | Fail %d", section, students, average, pass, fail));
    }
    public void rebuildDataset()
    {
        //String selectedGraph = (String) graphTypeCombo.getSelectedItem();
        String selectedGraph = (String) graphTypeCombo.getSelectedItem();
        if(selectedGraph.equals("Overall Performance"))
        {
            buildOverallDataset();
        }
        else if(selectedGraph.equals("Top 5 Students"))
        {
            buildTop5Dataset();
        }
        else if(selectedGraph.equals("Grade Distribution"))
        {
            buildGradeDistributionDataset();
        }
        else if(selectedGraph.equals("Subject Performance"))
        {
            buildSubjectPerformanceDataset();
        }
        else if(selectedGraph.equals("Section Performance"))
        {
            buildSectionPerformanceDataset();
        }

    }
    public JFreeChart getChart()
    {
        return chart;
    }
}
