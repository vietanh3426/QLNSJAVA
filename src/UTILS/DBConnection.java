package UTILS;
import java.sql.*;
public class DBConnection {
    private static final String URL = "jdbc:sqlserver://localhost:1440;databaseName=QLNS;encrypt=false;";


    private static final String USERNAME = "sa";
    private static final String PASSWORD = "123456";
    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME , PASSWORD);
    }
}
