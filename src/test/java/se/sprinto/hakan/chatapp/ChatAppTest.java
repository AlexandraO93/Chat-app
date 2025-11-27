package se.sprinto.hakan.chatapp;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.sprinto.hakan.chatapp.dao.MessageDAO;
import se.sprinto.hakan.chatapp.dao.MessageDatabaseDAO;
import se.sprinto.hakan.chatapp.dao.UserDAO;
import se.sprinto.hakan.chatapp.dao.UserDatabaseDAO;
import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.model.User;
import se.sprinto.hakan.chatapp.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class ChatAppTest {

    @BeforeEach
    void setup() throws SQLException {
        Connection conn = DatabaseUtil.getInstance().getConnection();
        Statement stmt = conn.createStatement();
        stmt.execute("CREATE TABLE IF NOT EXISTS users (user_id int PRIMARY KEY AUTO_INCREMENT, username VARCHAR(50), password VARCHAR(100))");
        stmt.execute("CREATE TABLE IF NOT EXISTS messages (message_id int PRIMARY KEY AUTO_INCREMENT, text TEXT, timestamp datetime DEFAULT CURRENT_TIMESTAMP, user_id int, FOREIGN KEY (user_id) REFERENCES users (user_id))");
    }

    @Test
    public void testAddUserAndMessages() throws SQLException {
        //1. Arrange

        //Skapar användare
        UserDAO userDBDAO = new UserDatabaseDAO();
        User user = userDBDAO.register(new User("Testuser", "123"));
        int userId = user.getId();

        //Skapar meddelanden
        MessageDAO messageDBDAO = new MessageDatabaseDAO();
        messageDBDAO.saveMessage(new Message(userId, "test meddelande"));
        messageDBDAO.saveMessage(new Message(userId, "test2"));

        //2. Act
        //Testar mot databasen att användaren faktiskt finns
        User loggedInUser = userDBDAO.login("Testuser", "123");
        //Skapar en lista av meddelanden för ett specifikt användarId
        List<Message> messages = messageDBDAO.getMessagesByUserId(userId);
        //Sparar värdet av hur många meddelanden som finns i listan
        int result = messages.size();
        //Skriver ut meddelandena som är sparade i text
        for (Message message : messages) {
            System.out.println(message);
        }

        //3.Assert
        Assertions.assertEquals("Testuser", loggedInUser.getUsername());
        System.out.println("Användaren bör vara Testuser\n" + loggedInUser.getUsername() + "\n");

        Assertions.assertEquals(2, result);
        System.out.println("Antalet meddelanden borde vara 2\n" + messages.size() + "\n");

    }
}


