package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    // 🌟 URL 뒤에 옵션을 쏙 추가해 줍니다!
    private static final String URL = "jdbc:mariadb://cdn.ditanet.duckdns.org:8306/injimaru?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = "root";
    private static final String PASS = "dita2414"; // HeidiSQL 접속 암호

    static {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}