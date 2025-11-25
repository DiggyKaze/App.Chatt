package se.sprinto.hakan.chatapp.Util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseUtil {
    // Singleton-instance - endast en instans av den klass får exitera
    private static DatabaseUtil instance;
    // Här lagras alla värden som läses från application.properties
    private Properties properties;
    // Privat konstruktor – kan endast anropas inuti klassen (singleton-mönster).
    private DatabaseUtil() {
        properties = new Properties();

        // Laddar application.properties från resources-mappen
        try (InputStream input = ClassLoader.getSystemResourceAsStream("application.properties")) {
            properties.load(input);

        } catch (IOException e) {
            e.printStackTrace(); // Vid fel skrivs stacktrace ut
        }
    }
    // Returnerar den enda instansen av DatabaseUtil
    public static DatabaseUtil getInstance() {
        if (instance == null) {
            instance = new DatabaseUtil();
        }
        return instance;
    }

    // Hämtar ett värde från properties-filen baserat på nyckeln
    private String getProperty(String key) {
        return properties.getProperty(key);
    }
    // Skapar en ny databasanslutning med hjälp av värden från properties-filen
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getProperty("db.url"),
                getProperty("db.username"), getProperty("db.password"));
    }
}
