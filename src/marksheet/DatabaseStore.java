/*package marksheet;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseStore
{
    public static class DataBundle
    {
        public final List<Subject> subjects;
        public final List<StudentRecord> students;
        public final List<GradeRule> gradeRules;

        public DataBundle(
                List<Subject> subjects,
                List<StudentRecord> students,
                List<GradeRule> gradeRules)
        {
            this.subjects = subjects;
            this.students = students;
            this.gradeRules = gradeRules;
        }
    }

    public static void save(List<Subject> subjects, List<StudentRecord> students, List<GradeRule> rules) throws Exception
    {
        Connection conn = DatabaseManager.getConnection();
        Statement stmt = conn.createStatement();
        stmt.executeUpdate("DELETE FROM marks");
        stmt.executeUpdate("DELETE FROM students");
        stmt.executeUpdate("DELETE FROM subjects");
        stmt.executeUpdate("DELETE FROM grade_rules");

        List<Integer> subjectIds = new ArrayList<>();

        PreparedStatement subjectsStmt =
                conn.prepareStatement(
                        "INSERT INTO subjects(name,max_marks) VALUES(?,?)"
                );

        for(Subject subject : subjects)
        {
            subjectsStmt.setString(1, subject.getName());
            subjectsStmt.setDouble(2, subject.getMaxMarks());
            //subjectsStmt.executeUpdate();
            subjectsStmt.addBatch();
            ResultSet rs =
                    stmt.executeQuery("SELECT last_insert_rowid()");

            rs.next();
            subjectIds.add(rs.getInt(1));
        }

        PreparedStatement gradeStmt =
                conn.prepareStatement(
                        "INSERT INTO grade_rules VALUES(?,?,?)"
                );

        for(GradeRule rule : rules)
        {
            gradeStmt.setDouble(1, rule.getMinPercentage());
            gradeStmt.setDouble(2, rule.getMaxPercentage());
            gradeStmt.setString(3, rule.getGrade());
            gradeStmt.addBatch();
            //gradeStmt.executeUpdate();
        }

        PreparedStatement studentStmt =
                conn.prepareStatement(
                        "INSERT INTO students VALUES(?,?,?)"
                );

        PreparedStatement marksStmt =
                conn.prepareStatement(
                        "INSERT INTO marks VALUES(?,?,?)"
                );

        for(StudentRecord student : students)
        {
            studentStmt.setString(1, student.getRollNo());
            studentStmt.setString(2, student.getName());
            studentStmt.setString(3, student.getSection());
            studentStmt.addBatch();
            //studentStmt.executeUpdate();

            for(int i=0;i<student.getMarks().size();i++)
            {
                marksStmt.setString(1, student.getRollNo());
                marksStmt.setInt(2, subjectIds.get(i));
                marksStmt.setDouble(3, student.getMarks().get(i));
                marksStmt.addBatch();
                //marksStmt.executeUpdate();
            }
        }
        gradeStmt.executeBatch();
        studentStmt.executeBatch();
        marksStmt.executeBatch();
        subjectsStmt.close();
        gradeStmt.close();
        studentStmt.close();
        marksStmt.close();
        stmt.close();
        conn.close();
    }

    public static DataBundle load() throws Exception
    {
        Map<String, StudentRecord> studentMap = new HashMap<>();
        Connection conn = DatabaseManager.getConnection();
        conn.setAutoCommit(false);
        List<Subject> subjects = new ArrayList<>();
        List<GradeRule> rules = new ArrayList<>();
        List<StudentRecord> students = new ArrayList<>();
        ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM subjects ORDER BY id");
        while(rs.next())
        {
            subjects.add(new Subject(rs.getString("name"), rs.getDouble("max_marks")));
        }
        Map<Integer,Integer> subjectIndexMap =
                new HashMap<>();

        for(int i = 0; i < subjects.size(); i++)
        {
            subjectIndexMap.put(i + 1, i);
        }
        rs = conn.createStatement().executeQuery("SELECT * FROM grade_rules");
        while(rs.next())
        {
            rules.add(new GradeRule(rs.getDouble("min_percentage"), rs.getDouble("max_percentage"), rs.getString("grade")));
        }
        rs = conn.createStatement().executeQuery("SELECT * FROM students");
        while(rs.next())
        {
            StudentRecord student = new StudentRecord(
                    rs.getString("roll_no"),
                    rs.getString("name"),
                    rs.getString("section"),
                    subjects.size());

            students.add(student);
            studentMap.put(student.getRollNo(), student);
        }

        ResultSet marksRs =
                conn.createStatement().executeQuery(
                        """
                        SELECT roll_no,
                               subject_id,
                               marks
                        FROM marks
                        ORDER BY roll_no, subject_id
                        """
                );
        conn.commit();
        conn.close();
        System.out.println("Subjects = " + subjects.size());
        System.out.println("Students = " + students.size());
        System.out.println("Rules = " + rules.size());
        return new DataBundle(subjects, students, rules);
    }
}*/
package marksheet;

import java.sql.*;
import java.util.*;

public class DatabaseStore
{
    public static class DataBundle
    {
        public final List<Subject>       subjects;
        public final List<StudentRecord> students;
        public final List<GradeRule>     gradeRules;

        public DataBundle(List<Subject> subjects,
                          List<StudentRecord> students,
                          List<GradeRule> gradeRules)
        {
            this.subjects   = subjects;
            this.students   = students;
            this.gradeRules = gradeRules;
        }
    }
    public static void save(List<Subject>       subjects,
                            List<StudentRecord> students,
                            List<GradeRule>     rules) throws Exception
    {
        Connection conn = DatabaseManager.getConnection();
        conn.setAutoCommit(false);          // wrap everything in one transaction

        try (conn)
        {
            try (Statement stmt = conn.createStatement())
            {
                stmt.executeUpdate("DELETE FROM marks");
                stmt.executeUpdate("DELETE FROM students");
                stmt.executeUpdate("DELETE FROM subjects");
                stmt.executeUpdate("DELETE FROM grade_rules");
            }

            List<Integer> subjectIds = new ArrayList<>();

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO subjects(name, max_marks) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS))
            {
                for (Subject s : subjects)
                {
                    ps.setString(1, s.getName());
                    ps.setDouble(2, s.getMaxMarks());
                    ps.executeUpdate();                       // execute immediately

                    try (ResultSet keys = ps.getGeneratedKeys())
                    {
                        if (keys.next()) subjectIds.add(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO grade_rules(min_percentage, max_percentage, grade) VALUES (?, ?, ?)"))
            {
                for (GradeRule r : rules)
                {
                    ps.setDouble(1, r.getMinPercentage());
                    ps.setDouble(2, r.getMaxPercentage());
                    ps.setString(3, r.getGrade());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            try (PreparedStatement studentPs = conn.prepareStatement(
                    "INSERT INTO students(roll_no, name, section) VALUES (?, ?, ?)");
                 PreparedStatement marksPs = conn.prepareStatement(
                         "INSERT INTO marks(roll_no, subject_id, marks) VALUES (?, ?, ?)"))
            {
                for (StudentRecord st : students)
                {
                    studentPs.setString(1, st.getRollNo());
                    studentPs.setString(2, st.getName());
                    studentPs.setString(3, st.getSection());
                    studentPs.addBatch();

                    List<Double> marks = st.getMarks();
                    for (int i = 0; i < marks.size() && i < subjectIds.size(); i++)
                    {
                        marksPs.setString(1, st.getRollNo());
                        marksPs.setInt   (2, subjectIds.get(i));
                        marksPs.setDouble(3, marks.get(i));
                        marksPs.addBatch();
                    }
                }
                studentPs.executeBatch();
                marksPs.executeBatch();
            }

            conn.commit();
        }
        catch (Exception e)
        {
            conn.rollback();
            throw e;
        }
    }

    public static DataBundle load() throws Exception
    {
        List<Subject>       subjects = new ArrayList<>();
        List<GradeRule>     rules    = new ArrayList<>();
        List<StudentRecord> students = new ArrayList<>();

        Connection conn = DatabaseManager.getConnection();
        conn.setAutoCommit(false);          // read-only snapshot consistency

        try (conn)
        {

            Map<Integer, Integer> subjectIdToIndex = new LinkedHashMap<>();
            try (ResultSet rs = conn.createStatement()
                    .executeQuery("SELECT id, name, max_marks FROM subjects ORDER BY id"))
            {
                while (rs.next())
                {
                    subjectIdToIndex.put(rs.getInt("id"), subjects.size());
                    subjects.add(new Subject(rs.getString("name"), rs.getDouble("max_marks")));
                }
            }

            try (ResultSet rs = conn.createStatement()
                    .executeQuery("SELECT min_percentage, max_percentage, grade FROM grade_rules"))
            {
                while (rs.next())
                    rules.add(new GradeRule(
                            rs.getDouble("min_percentage"),
                            rs.getDouble("max_percentage"),
                            rs.getString("grade")));
            }

            Map<String, StudentRecord> studentMap = new LinkedHashMap<>();
            try (ResultSet rs = conn.createStatement()
                    .executeQuery("SELECT roll_no, name, section FROM students ORDER BY roll_no"))
            {
                while (rs.next())
                {
                    StudentRecord st = new StudentRecord(
                            rs.getString("roll_no"),
                            rs.getString("name"),
                            rs.getString("section"),
                            subjects.size());
                    students.add(st);
                    studentMap.put(st.getRollNo(), st);
                }
            }

            try (ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT roll_no, subject_id, marks FROM marks"))
            {
                while (rs.next())
                {
                    String rollNo    = rs.getString("roll_no");
                    int    subjectId = rs.getInt("subject_id");
                    double mark      = rs.getDouble("marks");

                    StudentRecord st  = studentMap.get(rollNo);
                    Integer       idx = subjectIdToIndex.get(subjectId);

                    if (st != null && idx != null && idx < st.getMarks().size())
                        st.setMark(idx, mark);
                }
            }

            conn.commit();
        }

        System.out.println("Loaded — subjects=" + subjects.size()
                + "  students=" + students.size()
                + "  rules=" + rules.size());

        return new DataBundle(subjects, students, rules);
    }
}