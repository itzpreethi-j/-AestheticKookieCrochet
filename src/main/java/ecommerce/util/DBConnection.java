package ecommerce.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Central JDBC connection factory for the AestheticKookieCrochet web app. */
public final class DBConnection {
    private static final String URL =
            "jdbc:mysql://localhost:3306/AestheticKookieCrochet"
            + "?useSSL=false"
            + "&allowPublicKeyRetrieval=true"
            + "&serverTimezone=UTC"
            + "&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASSWORD = "Kookie@2020";

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Connector/J is not available to Tomcat.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
