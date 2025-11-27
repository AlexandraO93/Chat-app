package se.sprinto.hakan.chatapp.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Message {
    private int id;
    //använder endast userId här, eftersom hela Usern inte behövs
    private int messageId;
    private int userId;
    private String text;
    private LocalDateTime timestamp;

    //Konstruktor för att hämta befintliga meddelanden från databasen - messageId är AUTO_INCREMENT
    public Message(int messageId, int userId, String text, LocalDateTime timestamp) {
        this.messageId = messageId;
        this.userId = userId;
        this.text = text;
        this.timestamp = timestamp;
    }

    //Konstruktor för nya meddelanden
    public Message(int userId, String text, LocalDateTime timestamp) {
        this.userId = userId;
        this.text = text;
        this.timestamp = timestamp;
    }

    public Message(int userId, String text) {
        this.userId = userId;
        this.text = text;
    }

    public int getMessageId() {
        return messageId;
    }

    public int getUserId() {
        return userId;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    @Override
    public String toString() {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return "Message\n" +
                "--------------\n" +
                "Timestamp: " + getTimestamp().format(dateFormat) + "\n" +
                "MessageId: " + messageId + "\n" +
                "UserId: " + userId + "\n" +
                "Text: " + text + "\n\n";
    }
}

