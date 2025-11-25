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

        // SQL statement that inserts a new message into the database
        // Vi använder tre värden: user_id, message_text och date_time.
        String sql = "INSERT INTO message (user_id, message_text, date_time) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             // Förbereder SQL-statement och begär att få tillbaka genererade nycklar (ex. message_id).
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // Fyller i plats 1 med användarens ID.
            stmt.setInt(1, message.getUserId());
            // Fyller i plats 2 med själva texten i meddelandet.
            stmt.setString(2, message.getText());
            // Fyller i plats 3 med tidsstämpeln som ett Timestamp-objekt.
            stmt.setTimestamp(3, Timestamp.valueOf(message.getTimestamp()));
            // Kör INSERT-frågan.
            stmt.executeUpdate();



        } catch (SQLException e) {
            // Vid databasfel skrivs felet ut i konsolen.
            e.printStackTrace();
        }
    }


    @Override
    public List<Message> getMessagesByUserId(int userId) {

        // SQL-fråga som hämtar alla meddelanden för angivet user_id
        // Sortering sker i tidsordning (äldst först).
        String sql = "SELECT * FROM message WHERE user_id = ? ORDER BY date_time ASC";

        List<Message> messages = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getInstance().getConnection()) {

            // Förbereder SELECT-statement.
            PreparedStatement stmt = conn.prepareStatement(sql);

            // Sätter användarens ID i första frågetecknet.
            stmt.setInt(1, userId);

            // Kör SELECT-frågan och får tillbaka ett ResultSet med rader från databasen.
            ResultSet rs = stmt.executeQuery();

            // Loopar igenom alla rader och omvandlar dem till Message-objekt.
            while (rs.next()) {
                messages.add(rowToMessage(rs));
            }

        } catch (SQLException e) {
            // Vid fel skrivs stacktracen ut.
            e.printStackTrace();
        }

        // Returnerar listan med alla hittade meddelanden.
        return messages;
    }


    private Message rowToMessage(ResultSet rs) throws SQLException {

        // Hämtar user_id från kolumnen i databasen.
        int userId = rs.getInt("user_id");

        // Hämtar meddelandetext från kolumnen "message_text".
        String text = rs.getString("message_text");

        // Hämtar tidsstämpeln från "date_time" och omvandlar till LocalDateTime.
        LocalDateTime timeSent = rs.getTimestamp("date_time").toLocalDateTime();

        // Returnerar ett nytt Message-objekt baserat på värdena i databasen.
        return new Message(userId, text, timeSent);
    }
}
