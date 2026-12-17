import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public class SarahaSystem {

    private Map<String, User> users;
    private int nextUserNumber;
    private int nextMessageNumber;
    private User loggedInUser;

    public SarahaSystem() {
        users = new HashMap<String, User>();
        nextUserNumber = 1;
        nextMessageNumber = 1;
        loggedInUser = null;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    public User registerUser(String username, String password) {
        String userID = "U" + nextUserNumber;
        nextUserNumber++;
        User newUser = new User(userID, username, password);
        users.put(userID, newUser);
        return newUser;
    }

    public User login(String userID, String password) {
        User u = users.get(userID);
        if (u != null && u.getPassword().equals(password)) {
            loggedInUser = u;
            return u;
        }
        return null;
    }

    public void logout(String userID) {
        if (loggedInUser != null && loggedInUser.getUserID().equals(userID)) {
            loggedInUser = null;
        }
    }

    public User findUser(String userID) {
        return users.get(userID);
    }

    public Message sendMessage(String senderID, String receiverID, String content) {
        User sender = users.get(senderID);
        User receiver = users.get(receiverID);
        if (sender == null || receiver == null) {
            return null;
        }
        String messageID = "M" + nextMessageNumber;
        nextMessageNumber++;
        Message msg = new Message(messageID, senderID, receiverID, content);
        sender.addSentMessage(msg);
        receiver.addReceivedMessage(msg);
        return msg;
    }

    public Message undoLastMessage(String senderID) {
        User sender = users.get(senderID);
        if (sender == null) {
            return null;
        }
        Message undone = sender.undoLastMessage();
        if (undone != null) {
            User receiver = users.get(undone.getReceiverID());
            if (receiver != null) {
                receiver.getInbox().remove(undone);
                Contact c = receiver.searchContact(senderID);
                if (c != null) {
                    c.decrementMessageCount();
                }
            }
        }
        return undone;
    }

    // read all data once at the beginning of the program
    public void loadData() {
        File dir = new File("data");
        if (!dir.exists()) {
            return;
        }

        // 1. load users
        File usersFile = new File("data/users.txt");
        if (usersFile.exists()) {
            try {
                BufferedReader br = new BufferedReader(new FileReader(usersFile));
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|", 3);
                    if (parts.length == 3) {
                        User u = new User(parts[0], parts[1], parts[2]);
                        users.put(u.getUserID(), u);
                        updateNextUserNumber(u.getUserID());
                    }
                }
                br.close();
            } catch (IOException e) {
                System.out.println("Error reading users file.");
            }
        }

        // 2. load messages
        File messagesFile = new File("data/messages.txt");
        if (messagesFile.exists()) {
            try {
                BufferedReader br = new BufferedReader(new FileReader(messagesFile));
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|", 5);
                    if (parts.length == 5) {
                        Message m = new Message(parts[0], parts[1], parts[2], parts[4], parts[3]);
                        updateNextMessageNumber(m.getMessageID());

                        User sender = users.get(m.getSenderID());
                        User receiver = users.get(m.getReceiverID());
                        if (sender != null) {
                            sender.getSentMessagesList().add(m);
                            sender.getUndoStack().push(m);
                        }
                        if (receiver != null) {
                            receiver.getInbox().add(m);
                        }
                    }
                }
                br.close();
            } catch (IOException e) {
                System.out.println("Error reading messages file.");
            }
        }

        // 3. load contacts
        File contactsFile = new File("data/contacts.txt");
        if (contactsFile.exists()) {
            try {
                BufferedReader br = new BufferedReader(new FileReader(contactsFile));
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|", 4);
                    if (parts.length == 4) {
                        User owner = users.get(parts[0]);
                        if (owner != null) {
                            int count = Integer.parseInt(parts[3]);
                            owner.getContacts().add(new Contact(parts[1], parts[2], count));
                        }
                    }
                }
                br.close();
            } catch (IOException e) {
                System.out.println("Error reading contacts file.");
            }
        }

        // 4. load favorites
        File favoritesFile = new File("data/favorites.txt");
        if (favoritesFile.exists()) {
            try {
                BufferedReader br = new BufferedReader(new FileReader(favoritesFile));
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|", 2);
                    if (parts.length == 2) {
                        User owner = users.get(parts[0]);
                        if (owner != null) {
                            Message fav = owner.findMessageByID(parts[1]);
                            if (fav != null) {
                                owner.getFavoritesDeque().addLast(fav);
                            }
                        }
                    }
                }
                br.close();
            } catch (IOException e) {
                System.out.println("Error reading favorites file.");
            }
        }
    }

    // save all data once at the end of the program
    public void saveData() {
        File dir = new File("data");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 1. save users
        try {
            PrintWriter pw = new PrintWriter(new FileWriter("data/users.txt"));
            for (User u : users.values()) {
                pw.println(u.getUserID() + "|" + u.getUsername() + "|" + u.getPassword());
            }
            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving users file.");
        }

        // 2. save messages
        try {
            PrintWriter pw = new PrintWriter(new FileWriter("data/messages.txt"));
            for (User u : users.values()) {
                for (int i = 0; i < u.getSentMessagesList().size(); i++) {
                    Message m = u.getSentMessagesList().get(i);
                    String content = m.getContent().replace("\n", " ").replace("|", "/");
                    pw.println(m.getMessageID() + "|" + m.getSenderID() + "|" + m.getReceiverID() + "|" + m.getTimestamp() + "|" + content);
                }
            }
            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving messages file.");
        }

        // 3. save contacts
        try {
            PrintWriter pw = new PrintWriter(new FileWriter("data/contacts.txt"));
            for (User u : users.values()) {
                for (int i = 0; i < u.getContacts().size(); i++) {
                    Contact c = u.getContacts().get(i);
                    String alias = c.getAlias().replace("|", "/");
                    pw.println(u.getUserID() + "|" + c.getContactUserID() + "|" + alias + "|" + c.getMessageCount());
                }
            }
            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving contacts file.");
        }

        // 4. save favorites
        try {
            PrintWriter pw = new PrintWriter(new FileWriter("data/favorites.txt"));
            for (User u : users.values()) {
                for (Message fav : u.getFavoritesDeque()) {
                    pw.println(u.getUserID() + "|" + fav.getMessageID());
                }
            }
            pw.close();
        } catch (IOException e) {
            System.out.println("Error saving favorites file.");
        }
    }

    private void updateNextUserNumber(String userID) {
        if (userID.startsWith("U")) {
            try {
                int num = Integer.parseInt(userID.substring(1));
                if (num >= nextUserNumber) {
                    nextUserNumber = num + 1;
                }
            } catch (Exception e) {
            }
        }
    }

    private void updateNextMessageNumber(String messageID) {
        if (messageID.startsWith("M")) {
            try {
                int num = Integer.parseInt(messageID.substring(1));
                if (num >= nextMessageNumber) {
                    nextMessageNumber = num + 1;
                }
            } catch (Exception e) {
            }
        }
    }
}
