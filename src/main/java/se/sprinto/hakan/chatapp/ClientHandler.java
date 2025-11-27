package se.sprinto.hakan.chatapp;

import se.sprinto.hakan.chatapp.dao.MessageDAO;
import se.sprinto.hakan.chatapp.dao.MessageDatabaseDAO;
import se.sprinto.hakan.chatapp.dao.UserDAO;
import se.sprinto.hakan.chatapp.dao.UserDatabaseDAO;
import se.sprinto.hakan.chatapp.model.Message;
import se.sprinto.hakan.chatapp.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ChatServer server;
    private PrintWriter out;
    private User user;

    private final UserDAO userDBDAO = new UserDatabaseDAO();
    private final MessageDAO messageDBDAO = new MessageDatabaseDAO();

    ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    public User getUser() {
        return user;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)

        ) {
            this.out = writer;

            writer.println("Välkommen! Har du redan ett konto? (ja/nej)");
            String answer = in.readLine();

            if ("ja".equalsIgnoreCase(answer) || "j".equalsIgnoreCase(answer)) {
                writer.println("Ange användarnamn:");
                String username = in.readLine();
                writer.println("Ange lösenord:");
                String password = in.readLine();

                user = userDBDAO.login(username, password);

                if (user == null) {
                    writer.println("Fel användarnamn eller lösenord.\n");
                    writer.println("Du måste skriva /quit nu för att avsluta denna klient");
                    writer.println("Pröva att återansluta med en ny klient");
                }
            } else {
                writer.println("Skapa nytt konto. Ange användarnamn:");
                String username = in.readLine();
                writer.println("Ange lösenord:");
                String password = in.readLine();
                user = userDBDAO.register(new User(username, password));
                writer.println("Konto skapat. Välkommen, " + user.getUsername() + "!");
            }

            writer.println("Du är inloggad som: " + user.getUsername() + ".");
            writer.println("Du har: " + user.getMessages().size() + " meddelanden sparade\n");
            writer.println("Nu kan du börja skriva meddelanden\n");
            writer.println("Skriv /quit för att avsluta");
            writer.println("Skriv /mymsgs för att lista alla dina meddelanden");

            String message;
            while ((message = in.readLine()) != null) {
                if (message.equalsIgnoreCase("/quit")) {
                    break;
                } else if (message.equalsIgnoreCase("/mymsgs")) {
                    List<Message> messages = messageDBDAO.getMessagesByUserId(user.getId());
                    if (messages.isEmpty()) {
                        out.println("Inga sparade meddelanden.");
                    } else {
                        //Formaterar om datum till snyggare stil
                        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        out.println("Dina meddelanden:");
                        for (Message m : messages) {
                            out.println("[" + m.getTimestamp().format(dateFormat) + "] " + m.getText());
                        }
                        System.out.println(message);
                    }
                } else {
                    server.broadcast(message, this);
                    messageDBDAO.saveMessage(new Message(user.getId(), message, LocalDateTime.now()));
                }
            }
        } catch (IOException e) {
            System.out.println("Problem med klient: " + e.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            server.removeClient(this);
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    void sendMessage(String msg) {
        if (out != null) out.println(msg);
    }
}

