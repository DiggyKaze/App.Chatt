package se.sprinto.hakan.chatapp.dao;

import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.model.User;
import se.sprinto.hakan.chatapp.Util.DatabaseUtil;

import java.sql.*;

public class UserDatabaseDAO implements UserDAO {


    @Override
    public User login(String username, String password) {
        String sql = "SELECT * FROM user " +
                "WHERE user_name = ? AND user_password = ?";


        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            //skapa en Ny user utanför loopen för att spara
            if (rs.next()) {

                return rowToUser(rs);
            }


        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public User register(User user) {
        String sql = "INSERT INTO user (user_name, user_password) VALUES (?, ?)";

        //Statement.RETURN_GENERATED_KEYS gör så att man kan få tillbaka dom genererade nycklarna
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                user.setId(keys.getInt(1));
                return user;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private User rowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("user_name"));
        user.setPassword(rs.getString("user_password"));
        return user;
    }
}
