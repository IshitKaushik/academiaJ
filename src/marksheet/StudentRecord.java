package marksheet;

import java.util.ArrayList;
import java.util.List;

public class StudentRecord {
    private String rollNo;
    private String name;
    private String section;
    private final List<Double> marks;

    public StudentRecord(String rollNo, String name, String section, int subjectCount)
    {
        this.rollNo = rollNo;
        this.name = name;
        this.section = section;
        this.marks = new ArrayList<>();
        for (int i = 0; i < subjectCount; i++) {
            marks.add(0.0);
        }
    }

    public String getRollNo() {
        return rollNo;
    }
    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }
    public String getName() {
        return name;
    }
    public void setName(String name)
    {
        this.name = name;

    }
    public String getSection()
    {
        return section;
    }
    public void setSection(String section)
    {
        this.section = section;
    }
    public Double getMark(int index) {
        return marks.get(index);
    }
    public void setMark(int index, double value) {
        marks.set(index, value);
    }
    public List<Double> getMarks() {
        return marks;
    }
    public void ensureSubjectCount(int count)
    {
        while (marks.size() < count) {
            marks.add(0.0);
        }
        while (marks.size() > count) {
            marks.remove(marks.size() - 1);
        }
    }
}
