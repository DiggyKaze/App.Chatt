package se.sprinto.hakan.chatapp.Util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtil {
    private static DatabaseUtil instance;
    private Properties properties;

    private DatabaseUtil() {
        properties = new Properties();

        //ClassLoader.getSystemResourceAsStream letar efter application.properties i resource mapen
        try (InputStream input = ClassLoader.getSystemResourceAsStream("application.properties")) {
            properties.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static DatabaseUtil getInstance() {
        if (instance == null) {
            instance = new DatabaseUtil();
        }
        return instance;
    }

    //letar och returnerar specifik text från property filen i resources t.ex b.pass skulle returnera lösenordet
    private String getProperty(String key) {
        return properties.getProperty(key);
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getProperty("db.url"),
                getProperty("db.username"), getProperty("db.password"));
    }
}
