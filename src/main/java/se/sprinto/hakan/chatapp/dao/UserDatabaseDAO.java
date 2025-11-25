package se.sprinto.hakan.chatapp.dao;


import se.sprinto.hakan.chatapp.model.User;
import se.sprinto.hakan.chatapp.Util.DatabaseUtil;

import java.sql.*;
// Den här klassen sköter alla anrop mot databasen för User-objekt
public class UserDatabaseDAO implements UserDAO {


    @Override
    public User login(String username, String password) {
        // SQL-fråga som hämtar en användare med visst namn och lösenord
        String sql = "SELECT * FROM user " +
                "WHERE user_name = ? AND user_password = ?";

        // try-catch: stänger automatiskt connection, statement och resultset
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            // Sätter in värdena i frågan
            stmt.setString(1, username); // första ? blir username
            stmt.setString(2, password); // andra ? blir password

            // Kör SELECT-frågan och får tillbaka resultatet
            ResultSet rs = stmt.executeQuery();

            // Om vi får en rad tillbaka så skapar vi ett User-objekt av den raden
            if (rs.next()) {

                return rowToUser(rs);
            }


        } catch (SQLException e) {
            // Skriver ut fel om något går snett mot databasen
            e.printStackTrace();
        }
        // Om ingen användare hittades, eller om fel uppstod, returnera null
        return null;
    }

    @Override
    public User register(User user) {
        // SQL-fråga som lägger till en ny användare i tabellen
        String sql = "INSERT INTO user (user_name, user_password) VALUES (?, ?)";

        // Statement.RETURN_GENERATED_KEYS gör att vi kan hämta det nya id:t efter INSERT
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Sätter in username och password i INSERT-frågan
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            // Kör INSERT-frågan
            stmt.executeUpdate();

            // Hämtar de genererade nycklarna (id som databasen skapade)
            ResultSet keys = stmt.getGeneratedKeys();
            // Om vi fick ett id tillbaka, spara det i user-objektet
            if (keys.next()) {
                user.setId(keys.getInt(1)); // första kolumnen är id
                return user;  // returnera användaren med satt id
            }

        } catch (SQLException e) {
            // Skriver ut fel om något går snett
            e.printStackTrace();
        }

        return null;
    }

    private User rowToUser(ResultSet rs) throws SQLException {
        User user = new User();                                     // Skapar ett nytt User-objekt
        user.setId(rs.getInt("id"));                    // Hämtar id från kolumnen "id"
        user.setUsername(rs.getString("user_name"));        // Hämtar användarnamn
        user.setPassword(rs.getString("user_password"));    // Hämtar lösenord
        return user;                                                     // Returnerar det färdiga User-objektet
    }
}
