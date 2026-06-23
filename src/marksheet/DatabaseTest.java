package marksheet;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseTest {

    public static void main(String[] args) {
        try {
            Class.forName("org.sqlite.JDBC");

            Connection conn =
                    DriverManager.getConnection(
                            "jdbc:sqlite:marksheet.db"
                    );

            System.out.println("Database Connected!");

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}