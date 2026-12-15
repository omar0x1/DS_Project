import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Main system controller managing users, messaging, and file persistence.
 * Uses HashMap for O(1) user lookup by userID.
 */
public class SarahaSystem {
    private Map<String, User> users;
    private int nextUserNumber;
    private int nextMessageNumber;
    private User loggedInUser;

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.txt";
    private static final String MESSAGES_FILE = DATA_DIR + File.separator + "messages.txt";
    private static final String CONTACTS_FILE = DATA_DIR + File.separator + "contacts.txt";
    private static final String FAVORITES_FILE = DATA_DIR + File.separator + "favorites.txt";

    public SarahaSystem() {
        this.users = new HashMap<>();
        this.nextUserNumber = 1;
        this.nextMessageNumber = 1;
        this.loggedInUser = null;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    /**
     * Registers a new user with an auto-generated ID (e.g., U1, U2, ...).
     */
    public User registerUser(String username, String password) {
        String userID = "U" + nextUserNumber++;
        User newUser = new User(userID, username, password);
        users.put(userID, newUser);
        return newUser;
    }

    /**
     * Logs in a user by userID and password.
     */
    public User login(String userID, String password) {
        User user = users.get(userID);
        if (user != null && user.getPassword().equals(password)) {
            loggedInUser = user;
            return user;
        }
        return null;
    }

    /**
     * Logs out the specified user.
     */
    public void logout(String userID) {
        if (loggedInUser != null && loggedInUser.getUserID().equals(userID)) {
            loggedInUser = null;
        }
    }

    /**
     * Finds a user by userID in O(1) time using HashMap.
     */
    public User findUser(String userID) {
        return users.get(userID);
    }

    /**
     * Sends an anonymous message from senderID to receiverID.
     */
    public Message sendMessage(String senderID, String receiverID, String content) {
        User sender = users.get(senderID);
        User receiver = users.get(receiverID);
        if (sender == null || receiver == null) {
            return null;
        }
        String messageID = "M" + nextMessageNumber++;
        Message msg = new Message(messageID, senderID, receiverID, content);
        sender.addSentMessage(msg);
        receiver.addReceivedMessage(msg);
        return msg;
    }

    /**
     * Undoes the last message sent by senderID and removes it from the receiver's inbox.
     */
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

    /**
     * Loads all data once at program startup.
     */
    public void loadData() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            return; // First run, no saved files yet
        }

        // 1. Load users: userID|username|password
        File usersFile = new File(USERS_FILE);
        if (usersFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(usersFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|", 3);
                    if (parts.length == 3) {
                        User u = new User(parts[0], parts[1], parts[2]);
                        users.put(u.getUserID(), u);
                        updateNextUserNumber(u.getUserID());
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading users: " + e.getMessage());
            }
        }

        // 2. Load messages: messageID|senderID|receiverID|timestamp|content
        File messagesFile = new File(MESSAGES_FILE);
        if (messagesFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(messagesFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|", 5);
                    if (parts.length == 5) {
                        LocalDateTime ts = LocalDateTime.parse(parts[3]);
                        Message m = new Message(parts[0], parts[1], parts[2], parts[4], ts);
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
            } catch (IOException e) {
                System.out.println("Error loading messages: " + e.getMessage());
            }
        }

        // 3. Load contacts: ownerUserID|contactUserID|alias|messageCount
        File contactsFile = new File(CONTACTS_FILE);
        if (contactsFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(contactsFile))) {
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
            } catch (IOException e) {
                System.out.println("Error loading contacts: " + e.getMessage());
            }
        }

        // 4. Load favorites: ownerUserID|messageID
        File favoritesFile = new File(FAVORITES_FILE);
        if (favoritesFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(favoritesFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|", 2);
                    if (parts.length == 2) {
                        User owner = users.get(parts[0]);
                        if (owner != null) {
                            Message favMsg = owner.findMessageByID(parts[1]);
                            if (favMsg != null) {
                                owner.getFavoritesDeque().addLast(favMsg);
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Error loading favorites: " + e.getMessage());
            }
        }
    }

    /**
     * Saves all data once at the end of the program.
     */
    public void saveData() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 1. Save users
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : users.values()) {
                pw.println(u.getUserID() + "|" + u.getUsername() + "|" + u.getPassword());
            }
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }

        // 2. Save messages (save each user's sentMessages so every message is saved once)
        try (PrintWriter pw = new PrintWriter(new FileWriter(MESSAGES_FILE))) {
            for (User u : users.values()) {
                for (Message m : u.getSentMessagesList()) {
                    String safeContent = m.getContent().replace("\n", " ").replace("|", "/");
                    pw.println(m.getMessageID() + "|" + m.getSenderID() + "|" + m.getReceiverID()
                            + "|" + m.getTimestamp().toString() + "|" + safeContent);
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving messages: " + e.getMessage());
        }

        // 3. Save contacts
        try (PrintWriter pw = new PrintWriter(new FileWriter(CONTACTS_FILE))) {
            for (User u : users.values()) {
                for (Contact c : u.getContacts()) {
                    String safeAlias = c.getAlias().replace("|", "/");
                    pw.println(u.getUserID() + "|" + c.getContactUserID() + "|" + safeAlias + "|" + c.getMessageCount());
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving contacts: " + e.getMessage());
        }

        // 4. Save favorites
        try (PrintWriter pw = new PrintWriter(new FileWriter(FAVORITES_FILE))) {
            for (User u : users.values()) {
                for (Message fav : u.getFavoritesDeque()) {
                    pw.println(u.getUserID() + "|" + fav.getMessageID());
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving favorites: " + e.getMessage());
        }
    }

    private void updateNextUserNumber(String userID) {
        if (userID.startsWith("U")) {
            try {
                int num = Integer.parseInt(userID.substring(1));
                if (num >= nextUserNumber) {
                    nextUserNumber = num + 1;
                }
            } catch (NumberFormatException ignored) {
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
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
