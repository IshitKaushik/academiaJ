package marksheet;

public class Subject {
    private String name;
    private double maxMarks;

    public Subject(String name, double maxMarks) {
        this.name = name;
        this.maxMarks = maxMarks;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(double maxMarks) {
        this.maxMarks = maxMarks;
    }
}
