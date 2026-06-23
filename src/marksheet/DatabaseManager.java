package marksheet;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseManager
{
    private static final String URL =
            "jdbc:sqlite:marksheet.db";

    public static Connection getConnection() throws Exception
    {
        Class.forName("org.sqlite.JDBC");

        File db = new File("marksheet.db");

        System.out.println(
                "DATABASE LOCATION = " +
                        db.getAbsolutePath()
        );

        return DriverManager.getConnection(
                "jdbc:sqlite:marksheet.db"
        );
    }
    public static void initializeDatabase()
    {
        try
        {
            Connection conn = getConnection();

            Statement stmt = conn.createStatement();

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS students(
                                         roll_no TEXT PRIMARY KEY,
                                         name TEXT,
                                         section TEXT
            
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS subjects(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT,
                    max_marks REAL
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS grade_rules(
                    min_percentage REAL,
                    max_percentage REAL,
                    grade TEXT
                )
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS marks(
                    roll_no TEXT,
                    subject_id INTEGER,
                    marks REAL
                )
            """);

            stmt.close();
            conn.close();

            System.out.println(
                    "Database Initialized!"
            );
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}