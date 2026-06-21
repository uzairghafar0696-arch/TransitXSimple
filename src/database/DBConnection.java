package database;

import java.sql.*;

public class DBConnection {
    private static final String URL  = "jdbc:mysql://localhost:3306/transitx_simple?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "uzair0696@";
    private DBConnection() {}
    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
