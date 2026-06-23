package marksheet;

public class GradeRule {
    private double minPercentage;
    private double maxPercentage;
    private String grade;

    public GradeRule(double minPercentage, double maxPercentage, String grade) {
        this.minPercentage = minPercentage;
        this.maxPercentage = maxPercentage;
        this.grade = grade;
    }

    public double getMinPercentage() {
        return minPercentage;
    }

    public void setMinPercentage(double minPercentage) {
        this.minPercentage = minPercentage;
    }

    public double getMaxPercentage() {
        return maxPercentage;
    }

    public void setMaxPercentage(double maxPercentage) {
        this.maxPercentage = maxPercentage;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public boolean matches(double percentage) {
        return percentage >= minPercentage && percentage <= maxPercentage;
    }
}
