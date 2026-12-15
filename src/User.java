import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Stack;

public class User {

    private String userID;
    private String username;
    private String password;

    private List<Contact> contacts;
    private List<Message> inbox;
    private List<Message> sentMessages;

    private Deque<Message> favorites;
    private Stack<Message> undoStack;

    // Constructor
    public User(String userID, String username, String password) {

        this.userID = userID;
        this.username = username;
        this.password = password;

        contacts = new ArrayList<>();
        inbox = new ArrayList<>();
        sentMessages = new ArrayList<>();

        favorites = new ArrayDeque<>();
        undoStack = new Stack<>();
    }

    // Getters
    public String getUserID() {
        return userID;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public List<Contact> getContacts() {
        return contacts;
    }

    public List<Message> getInbox() {
        return inbox;
    }

    public List<Message> getSentMessagesList() {
        return sentMessages;
    }

    public Deque<Message> getFavoritesDeque() {
        return favorites;
    }

    public Stack<Message> getUndoStack() {
        return undoStack;
    }

    // Check if a user sent a message to me
    public boolean hasReceivedMessageFrom(String senderID) {

        for (Message m : inbox) {

            if (m.getSenderID().equals(senderID)) {
                return true;
            }
        }

        return false;
    }

    // Count messages between two users
    public int countMessagesWith(String otherUserID) {

        int count = 0;

        for (Message m : inbox) {

            if (m.getSenderID().equals(otherUserID)) {
                count++;
            }
        }

        for (Message m : sentMessages) {

            if (m.getReceiverID().equals(otherUserID)) {
                count++;
            }
        }

        return count;
    }

    // Add contact
    public boolean addContact(String contactUserID) {

        return addContact(contactUserID, "User-" + contactUserID);
    }

    public boolean addContact(String contactUserID, String alias) {

        if (contactUserID.equals(userID)) {
            System.out.println("You cannot add yourself.");
            return false;
        }

        if (searchContact(contactUserID) != null) {
            System.out.println("Contact already exists.");
            return false;
        }

        if (!hasReceivedMessageFrom(contactUserID)) {
            System.out.println("This user has not sent you a message.");
            return false;
        }

        int count = countMessagesWith(contactUserID);

        Contact c = new Contact(contactUserID, alias, count);

        contacts.add(c);

        return true;
    }

    // Remove contact
    public boolean removeContact(String contactUserID) {

        for (int i = 0; i < contacts.size(); i++) {

            if (contacts.get(i).getContactUserID().equals(contactUserID)) {

                contacts.remove(i);
                return true;
            }
        }

        return false;
    }

    // Search for a contact
    public Contact searchContact(String contactUserID) {

        for (Contact c : contacts) {

            if (c.getContactUserID().equals(contactUserID)) {
                return c;
            }
        }

        return null;
    }

    // Show contacts sorted by message count
    public List<Contact> viewContactsSorted() {

        List<Contact> sorted = new ArrayList<>(contacts);

        // Bubble Sort
        for (int i = 0; i < sorted.size(); i++) {

            for (int j = 0; j < sorted.size() - 1 - i; j++) {

                if (sorted.get(j).getMessageCount()
                        < sorted.get(j + 1).getMessageCount()) {

                    Contact temp = sorted.get(j);

                    sorted.set(j, sorted.get(j + 1));

                    sorted.set(j + 1, temp);
                }
            }
        }

        return sorted;
    }

    // Add sent message
    public void addSentMessage(Message message) {

        sentMessages.add(message);

        // Save message for undo
        undoStack.push(message);

        Contact c = searchContact(message.getReceiverID());

        if (c != null) {
            c.incrementMessageCount();
        }
    }

    // Add received message
    public void addReceivedMessage(Message message) {

        inbox.add(message);

        Contact c = searchContact(message.getSenderID());

        if (c != null) {
            c.incrementMessageCount();
        }
    }

    // Undo last sent message
    public Message undoLastMessage() {

        if (undoStack.isEmpty()) {
            return null;
        }

        Message lastMessage = undoStack.pop();

        sentMessages.remove(lastMessage);

        Contact c = searchContact(lastMessage.getReceiverID());

        if (c != null) {
            c.decrementMessageCount();
        }

        return lastMessage;
    }

    // Show sent messages from newest to oldest
    public List<Message> viewSentMessages() {

        List<Message> result = new ArrayList<>();

        for (int i = sentMessages.size() - 1; i >= 0; i--) {

            result.add(sentMessages.get(i));
        }

        return result;
    }

    // Show received messages from a specific user
    public List<Message> viewReceivedMessages(String contactUserID) {

        List<Message> result = new ArrayList<>();

        for (Message m : inbox) {

            if (m.getSenderID().equals(contactUserID)) {
                result.add(m);
            }
        }

        return result;
    }

    // Find message by ID
    public Message findMessageByID(String messageID) {

        for (Message m : inbox) {

            if (m.getMessageID().equals(messageID)) {
                return m;
            }
        }

        for (Message m : sentMessages) {

            if (m.getMessageID().equals(messageID)) {
                return m;
            }
        }

        return null;
    }

    // Add message to favorites
    public boolean addFavorite(String messageID) {

        Message m = findMessageByID(messageID);

        if (m == null) {
            System.out.println("Message not found.");
            return false;
        }

        for (Message fav : favorites) {

            if (fav.getMessageID().equals(messageID)) {
                System.out.println("Message already in favorites.");
                return false;
            }
        }

        favorites.addLast(m);

        return true;
    }

    // Remove oldest favorite message
    public Message removeOldestFavorite() {

        return favorites.pollFirst();
    }

    // Show all favorite messages
    public List<Message> viewFavorites() {

        return new ArrayList<>(favorites);
    }
}
