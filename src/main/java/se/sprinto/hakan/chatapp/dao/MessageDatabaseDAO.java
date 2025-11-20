package se.sprinto.hakan.chatapp.dao;

import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.Util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageDatabaseDAO implements MessageDAO {

    @Override
    public void saveMessage(Message message) {
        String sql = "INSERT INTO message (user_id, message_text, date_time) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, message.getUserId());
            stmt.setString(2, message.getText());
            stmt.setTimestamp(3, Timestamp.valueOf(message.getTimestamp()));

            stmt.executeUpdate();

            // Hämta det genererade ID:t

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    @Override
    public List<Message> getMessagesByUserId(int userId) {
        String sql = "SELECT * FROM message WHERE user_id = ? ORDER BY date_time ASC";

        List<Message> messages = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                messages.add(rowToMessage(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return messages;
    }


    private Message rowToMessage(ResultSet rs) throws SQLException {
        int userId = rs.getInt("user_id");
        String text = rs.getString("message_text");

        LocalDateTime timeSent = rs.getTimestamp("date_time").toLocalDateTime();

        return new Message(userId, text, timeSent);
    }
}
