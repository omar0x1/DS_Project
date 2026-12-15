import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Stack;

/**
 * Represents a user in the Saraha system.
 * Uses ArrayList for contacts/messages, Stack for undo, and ArrayDeque (Queue) for favorites.
 */
public class User {
    private String userID;
    private String username;
    private String password;

    private List<Contact> contacts;
    private List<Message> inbox;
    private List<Message> sentMessages;
    private Deque<Message> favorites; // FIFO Queue: oldest at front, newest at back
    private Stack<Message> undoStack; // LIFO Stack: last sent message on top

    public User(String userID, String username, String password) {
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.contacts = new ArrayList<>();
        this.inbox = new ArrayList<>();
        this.sentMessages = new ArrayList<>();
        this.favorites = new ArrayDeque<>();
        this.undoStack = new Stack<>();
    }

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

    /**
     * Checks if another user has sent at least one message to this user.
     */
    public boolean hasReceivedMessageFrom(String senderID) {
        for (Message m : inbox) {
            if (m.getSenderID().equals(senderID)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Counts total messages exchanged (sent + received) with a specific user.
     */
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

    /**
     * Adds a contact ONLY if that user has sent a message to this user.
     */
    public boolean addContact(String contactUserID) {
        return addContact(contactUserID, "User-" + contactUserID);
    }

    public boolean addContact(String contactUserID, String alias) {
        if (contactUserID.equals(this.userID)) {
            System.out.println("You cannot add yourself as a contact.");
            return false;
        }
        if (searchContact(contactUserID) != null) {
            System.out.println("Contact already exists.");
            return false;
        }
        if (!hasReceivedMessageFrom(contactUserID)) {
            System.out.println("Cannot add contact: You can only add a user if they sent you a message.");
            return false;
        }
        int msgCount = countMessagesWith(contactUserID);
        contacts.add(new Contact(contactUserID, alias, msgCount));
        return true;
    }

    /**
     * Removes a contact from the contacts list.
     * Messages in inbox and sentMessages are NOT deleted.
     */
    public boolean removeContact(String contactUserID) {
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getContactUserID().equals(contactUserID)) {
                contacts.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Searches for a contact by ID. Returns null if not found.
     */
    public Contact searchContact(String contactUserID) {
        for (Contact c : contacts) {
            if (c.getContactUserID().equals(contactUserID)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Returns a list of contacts sorted by number of messages (highest to lowest).
     */
    public List<Contact> viewContactsSorted() {
        List<Contact> sorted = new ArrayList<>(contacts);
        sorted.sort((a, b) -> Integer.compare(b.getMessageCount(), a.getMessageCount()));
        return sorted;
    }

    /**
     * Records a sent message and pushes it onto the undo stack.
     */
    public void addSentMessage(Message message) {
        sentMessages.add(message);
        undoStack.push(message);
        Contact c = searchContact(message.getReceiverID());
        if (c != null) {
            c.incrementMessageCount();
        }
    }

    /**
     * Records a received message in the inbox.
     */
    public void addReceivedMessage(Message message) {
        inbox.add(message);
        Contact c = searchContact(message.getSenderID());
        if (c != null) {
            c.incrementMessageCount();
        }
    }

    /**
     * Undoes the last sent message using the Stack (LIFO).
     * Returns the undone Message so SarahaSystem can also remove it from the receiver's inbox.
     */
    public Message undoLastMessage() {
        if (undoStack.isEmpty()) {
            return null;
        }
        Message last = undoStack.pop();
        sentMessages.remove(last);
        Contact c = searchContact(last.getReceiverID());
        if (c != null) {
            c.decrementMessageCount();
        }
        return last;
    }

    /**
     * Returns all sent messages from latest to oldest.
     */
    public List<Message> viewSentMessages() {
        List<Message> latestFirst = new ArrayList<>();
        for (int i = sentMessages.size() - 1; i >= 0; i--) {
            latestFirst.add(sentMessages.get(i));
        }
        return latestFirst;
    }

    /**
     * Returns all received messages from a specific contact (even if removed from contacts).
     */
    public List<Message> viewReceivedMessages(String contactUserID) {
        List<Message> result = new ArrayList<>();
        for (Message m : inbox) {
            if (m.getSenderID().equals(contactUserID)) {
                result.add(m);
            }
        }
        return result;
    }

    /**
     * Finds a message by ID in either inbox or sentMessages.
     */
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

    /**
     * Adds a message to favorites (Queue / FIFO).
     */
    public boolean addFavorite(String messageID) {
        Message target = findMessageByID(messageID);
        if (target == null) {
            System.out.println("Message ID not found in your inbox or sent messages.");
            return false;
        }
        for (Message fav : favorites) {
            if (fav.getMessageID().equals(messageID)) {
                System.out.println("Message is already in favorites.");
                return false;
            }
        }
        favorites.addLast(target);
        return true;
    }

    /**
     * Removes the oldest message from favorites (FIFO).
     */
    public Message removeOldestFavorite() {
        return favorites.pollFirst();
    }

    /**
     * Returns all favorite messages.
     */
    public List<Message> viewFavorites() {
        return new ArrayList<>(favorites);
    }
}
