package marksheet;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
public class CsvStore {
    public static class DataBundle {
        public final List<Subject> subjects;
        public final List<StudentRecord> students;
        public final List<GradeRule> gradeRules;

        public DataBundle(List<Subject> subjects, List<StudentRecord> students, List<GradeRule> gradeRules) {
            this.subjects = subjects;
            this.students = students;
            this.gradeRules = gradeRules;
        }
    }

    public static void save(File file, List<Subject> subjects, List<StudentRecord> students, List<GradeRule> rules) throws IOException {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            out.println("#SUBJECTS");
            for (Subject subject : subjects) {
                out.println(escape(subject.getName()) + "," + subject.getMaxMarks());
            }
            out.println("#GRADES");
            for (GradeRule rule : rules) {
                out.println(rule.getMinPercentage() + "," + rule.getMaxPercentage() + "," + escape(rule.getGrade()));
            }
            out.println("#STUDENTS");
            StringBuilder header = new StringBuilder("Roll No,Name,Section");
            for (Subject subject : subjects) {
                header.append(',').append(escape(subject.getName()));
            }
            out.println(header);
            for (StudentRecord student : students) {
                StringBuilder line = new StringBuilder();
                line.append(escape(student.getRollNo()))
                        .append(',')
                        .append(escape(student.getName()))
                        .append(',')
                        .append(escape(student.getSection()));
                for (Double mark : student.getMarks()) {
                    line.append(',').append(mark);
                }
                out.println(line);
            }
        }
    }

    //NOW ACTUALLY LOAD NATIVE MARKSHEET CSV...
    public static DataBundle load(File file) throws IOException {
        List<Subject> subjects = new ArrayList<>();
        List<GradeRule> rules = new ArrayList<>();
        List<StudentRecord> students = new ArrayList<>();

        String section = "";
        boolean studentHeaderSkipped = false;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (line.startsWith("#")) {
                    section = line.trim();
                    if ("#STUDENTS".equals(section)) studentHeaderSkipped = false;
                    continue;
                }
                List<String> cells = parseCsvLine(line);
                if ("#SUBJECTS".equals(section)) {
                    if (cells.size() >= 2)
                        subjects.add(new Subject(cells.get(0), Double.parseDouble(cells.get(1))));
                } else if ("#GRADES".equals(section)) {
                    if (cells.size() >= 3)
                        rules.add(new GradeRule(Double.parseDouble(cells.get(0)), Double.parseDouble(cells.get(1)), cells.get(2)));
                } else if ("#STUDENTS".equals(section)) {
                    if (!studentHeaderSkipped) {
                        studentHeaderSkipped = true;
                        continue;
                    }
                    if (cells.size() >= 3) {
                        //StudentRecord student = new StudentRecord(cells.get(0), cells.get(1), subjects.size());
                        StudentRecord student = new StudentRecord(cells.get(0), cells.get(1), cells.get(2), subjects.size());
                        for (int i = 0; i < subjects.size(); i++) {
                            int cellIndex = i + 3;

                            if (cellIndex < cells.size() && !cells.get(cellIndex).isBlank()) {
                                student.setMark(i, Double.parseDouble(cells.get(cellIndex)));
                            }
                        }
                        students.add(student);
                        System.out.println(student.getRollNo() + " | " + student.getName() + " | " + student.getSection());
                    }
                }
            }
        }
        System.out.println("Subjects loaded: " + subjects.size());
        System.out.println("Students loaded: " + students.size());
        System.out.println("Rules loaded: " + rules.size());
        return new DataBundle(subjects, students, rules);
    }

    //THIS NOW THE LOAD FOR THE RECOGNITION AND USECASE OF ALL...
    public static DataBundle loadGenericCsv(File file) throws IOException
    {
        List<Subject> subjects = new ArrayList<>();
        List<StudentRecord> students = new ArrayList<>();
        List<GradeRule> rules = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null)
            {
                throw new IOException("Empty file.");
            }
            List<String> headers = parseCsvLine(headerLine);
            System.out.println("HEADERS:");
            for(String h : headers)
            {
                System.out.println("[" + h + "]");
            }
            ColumnMapping mapping = detectColumns(headers);
            System.out.println("ROLL = " + mapping.rollNoColumn);
            System.out.println("NAME = " + mapping.nameColumn);
            System.out.println("SECTION = " + mapping.sectionColumn);
            System.out.println("SUBJECTS FOUND:");
            for(String subject : mapping.subjectColumns.values())
            {
                System.out.println(subject);
            }
            if(mapping.rollNoColumn == -1)
            {
                throw new IOException("Unable to detect Roll Number column.");
            }
            if(mapping.nameColumn == -1)
            {
                throw new IOException("Unable to detect Name column.");
            }
            for(String subjectName : mapping.subjectColumns.values())
            {
                subjects.add(new Subject(subjectName, 100));
            }
            System.out.println("Roll Column = " + mapping.rollNoColumn);
            System.out.println("Name Column = " + mapping.nameColumn);
            System.out.println("Section Column = " + mapping.sectionColumn);
            System.out.println("Detected Subjects = " + mapping.subjectColumns.values());
            String line;
            while((line = reader.readLine()) != null)
            {
                if(line.trim().isEmpty())
                {
                    continue;
                }
                List<String> cells = parseCsvLine(line);
                String roll = mapping.rollNoColumn < cells.size() ? cells.get(mapping.rollNoColumn) : "";
                String name = mapping.nameColumn < cells.size() ? cells.get(mapping.nameColumn) : "";
                String section = mapping.sectionColumn >= 0 && mapping.sectionColumn < cells.size() ? cells.get(mapping.sectionColumn) : "A";
                StudentRecord student = new StudentRecord(roll, name, section, subjects.size());
                int subjectIndex = 0;
                for(Integer columnIndex : mapping.subjectColumns.keySet())
                {
                    if(columnIndex < cells.size())
                    {
                        String value = cells.get(columnIndex).trim();
                        if(!value.isEmpty())
                        {
                            try
                            {
                                student.setMark(subjectIndex, Double.parseDouble(value));
                            }
                            catch(NumberFormatException ignored)
                            {
                            }
                        }
                    }
                    subjectIndex++;
                }
                students.add(student);
            }
        }
        System.out.println("Subjects loaded: " + subjects.size());
        System.out.println("Students loaded: " + students.size());
        return new DataBundle(subjects, students, rules);
    }


    private static String escape(String value)
    {
        if (value == null) return "";
        boolean quote = value.contains(",") || value.contains("\"") || value.contains("\n");
        String escaped = value.replace("\"", "\"\"");
        return quote ? "\"" + escaped + "\"" : escaped;
    }
    private static ColumnMapping detectColumns(List<String> headers)
    {
        ColumnMapping mapping = new ColumnMapping();
        for(int i = 0; i < headers.size(); i++)
        {
            String header = headers.get(i).trim().toLowerCase();
            if(header.equals("roll no") || header.equals("roll") || header.equals("rollno") || header.equals("enrollment")
                    || header.equals("enrollment no") || header.equals("student id") || header.equals("id"))
            {
                mapping.rollNoColumn = i;
            }
            else if(header.equals("name") || header.equals("student name") || header.equals("candidate"))
            {
                mapping.nameColumn = i;
            }
            else if(header.equals("section") || header.equals("class") || header.equals("group") || header.equals("batch") || header.equals("division"))
            {
                mapping.sectionColumn = i;
            }
            else if(header.equals("total") || header.equals("%") || header.equals("percentage")
                    || header.equals("grade") || header.equals("rank"))
            {

            }
            else
            {
                mapping.subjectColumns.put(i, headers.get(i));
            }
        }
        return mapping;
    }
    private static List<String> parseCsvLine(String line)
    {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }
}
