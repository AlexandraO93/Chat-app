package se.sprinto.hakan.chatapp.dao;

import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageDatabaseDAO implements MessageDAO {

    @Override
    public void saveMessage(Message message) {
        if (message == null || message.getText() == null) {
            System.out.println("Meddelande får ej vara null");
            return;
        }
        String sql = """
                INSERT INTO messages (text, user_id)
                VALUES (?,?)
                """;

        try (Connection conn = DatabaseUtil.getInstance().getConnection();      //Returnerar autogenererat ID
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, message.getText());
            pstmt.setInt(2, message.getUserId());

            int rowsInserted = pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rowsInserted == 0) {
                    System.out.println("Inga meddelanden sparade");
                }
                if (rs.next()) {        //Sparar autogenererade user_id:t till meddelandet
                    int generatedId = rs.getInt(1);
                    message.setMessageId(generatedId);
                }
            }
            System.out.println("Meddelandet sparat. Antal: " + rowsInserted);


        } catch (SQLException e) {
            System.out.println("Fel vid sparande av meddelande" + e.getMessage());
        }
    }

    @Override
    public List<Message> getMessagesByUserId(int userId) {
        List<Message> messages = new ArrayList<>();     //Skapar lista där alla meddelanden sparas som separata objekt
        String sql = """
                SELECT * FROM messages
                WHERE user_id = ?
                """;

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int messageId = rs.getInt("message_id");
                    String text = rs.getString("text");
                    Timestamp timestamp = rs.getTimestamp("timestamp");
                    //Konverterar från JDBC till Java
                    LocalDateTime date = timestamp.toLocalDateTime();
                    int uid = rs.getInt("user_id");
                    messages.add(new Message(messageId, uid, text, date));
                }
            }
        } catch (SQLException e) {
            System.out.println("Fel vid inläsning av meddelanden" + e.getMessage());
        }
        return messages;
    }
}
