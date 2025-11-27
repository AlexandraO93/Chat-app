package se.sprinto.hakan.chatapp.dao;

import org.mindrot.jbcrypt.BCrypt;
import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.model.User;
import se.sprinto.hakan.chatapp.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;

public class UserDatabaseDAO implements UserDAO {

    @Override
    public User login(String username, String password) {
        if (username == null || password == null) {
            System.out.println("Användarnamn och lösenord kan ej vara null");
        }
        String sql = """
                SELECT u.user_id, u.username, u.password, m.message_id, m.text, m.timestamp
                FROM users u
                LEFT JOIN messages m
                ON u.user_id = m.user_id
                WHERE u.username = ? 
                """;

        User user = null;
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                user = null;

                while (rs.next()) {
                    if (user == null) {
                        user = validateUserLoginIn(rs, password);
                        if (user == null) {
                            System.out.println("Fel lösenord");
                            break;
                        }
                    }
                    int messageId = rs.getInt("message_id");

                    if (!rs.wasNull()) {
                        String text = rs.getString("text");
                        Timestamp timestamp = rs.getTimestamp("timestamp");
                        LocalDateTime date = timestamp.toLocalDateTime();
                        Message message = new Message(messageId, user.getId(), text, date);
                        user.addMessage(message);
                    }
                }
                if (user == null) {
                    System.out.println("Fel användarnamn eller lösenord");
                }
            }
        } catch (SQLException e) {
            System.out.println("Fel vid inloggning: " + e.getMessage());
        }
        return user;
    }

    @Override
    public User register(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null) {
            System.out.println("Användarnamn eller lösenord kan ej var null");
        }
        String sql = """
                INSERT INTO users (username, password)
                VALUES (?,?)
                """;

        try (Connection conn = DatabaseUtil.getInstance().getConnection();      //Returnerar autogenererat id
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            //Skapar ett hashat lösenord av inmatat värde
            String hashPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt(10));

            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, hashPassword);

            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        //Sparar användarnamn och hashat lösenord på användaren mot autogenererade id:t
                        user.setId(generatedId);
                        user.setPassword(hashPassword);
                        System.out.println("Användare tillagda: " + generatedId);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Fel vid registrering: " + e.getMessage());
        }
        return user;
    }

    private User validateUserLoginIn(ResultSet rs, String password) throws SQLException {
        int user_id = rs.getInt("user_id");
        String username = rs.getString("username");
        String hashPassword = rs.getString("password");

        return BCrypt.checkpw(password, hashPassword) ? new User(user_id, username, hashPassword) : null;

    }
}