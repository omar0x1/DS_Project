import java.util.ArrayDeque;
import java.util.ArrayList;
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

    public User(String userID, String username, String password) {
        this.userID = userID;
        this.username = username;
        this.password = password;
        contacts = new ArrayList<Contact>();
        inbox = new ArrayList<Message>();
        sentMessages = new ArrayList<Message>();
        favorites = new ArrayDeque<Message>();
        undoStack = new Stack<Message>();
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

    public boolean hasReceivedMessageFrom(String senderID) {
        for (int i = 0; i < inbox.size(); i++) {
            Message m = inbox.get(i);
            if (m.getSenderID().equals(senderID)) {
                return true;
            }
        }
        return false;
    }

    public int countMessagesWith(String otherUserID) {
        int count = 0;
        for (int i = 0; i < inbox.size(); i++) {
            if (inbox.get(i).getSenderID().equals(otherUserID)) {
                count++;
            }
        }
        for (int i = 0; i < sentMessages.size(); i++) {
            if (sentMessages.get(i).getReceiverID().equals(otherUserID)) {
                count++;
            }
        }
        return count;
    }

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
            System.out.println("You can only add a user if they sent you a message.");
            return false;
        }
        int count = countMessagesWith(contactUserID);
        Contact c = new Contact(contactUserID, alias, count);
        contacts.add(c);
        return true;
    }

    public boolean removeContact(String contactUserID) {
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).getContactUserID().equals(contactUserID)) {
                contacts.remove(i);
                return true;
            }
        }
        return false;
    }

    public Contact searchContact(String contactUserID) {
        for (int i = 0; i < contacts.size(); i++) {
            Contact c = contacts.get(i);
            if (c.getContactUserID().equals(contactUserID)) {
                return c;
            }
        }
        return null;
    }

    // sort contacts from highest message count to lowest using bubble sort
    public List<Contact> viewContactsSorted() {
        List<Contact> sorted = new ArrayList<Contact>(contacts);
        for (int i = 0; i < sorted.size(); i++) {
            for (int j = 0; j < sorted.size() - 1 - i; j++) {
                if (sorted.get(j).getMessageCount() < sorted.get(j + 1).getMessageCount()) {
                    Contact temp = sorted.get(j);
                    sorted.set(j, sorted.get(j + 1));
                    sorted.set(j + 1, temp);
                }
            }
        }
        return sorted;
    }

    public void addSentMessage(Message message) {
        sentMessages.add(message);
        undoStack.push(message);
        Contact c = searchContact(message.getReceiverID());
        if (c != null) {
            c.incrementMessageCount();
        }
    }

    public void addReceivedMessage(Message message) {
        inbox.add(message);
        Contact c = searchContact(message.getSenderID());
        if (c != null) {
            c.incrementMessageCount();
        }
    }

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

    // return sent messages from latest to oldest
    public List<Message> viewSentMessages() {
        List<Message> result = new ArrayList<Message>();
        for (int i = sentMessages.size() - 1; i >= 0; i--) {
            result.add(sentMessages.get(i));
        }
        return result;
    }

    public List<Message> viewReceivedMessages(String contactUserID) {
        List<Message> result = new ArrayList<Message>();
        for (int i = 0; i < inbox.size(); i++) {
            Message m = inbox.get(i);
            if (m.getSenderID().equals(contactUserID)) {
                result.add(m);
            }
        }
        return result;
    }

    public Message findMessageByID(String messageID) {
        for (int i = 0; i < inbox.size(); i++) {
            if (inbox.get(i).getMessageID().equals(messageID)) {
                return inbox.get(i);
            }
        }
        for (int i = 0; i < sentMessages.size(); i++) {
            if (sentMessages.get(i).getMessageID().equals(messageID)) {
                return sentMessages.get(i);
            }
        }
        return null;
    }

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

    public Message removeOldestFavorite() {
        return favorites.pollFirst();
    }

    public List<Message> viewFavorites() {
        return new ArrayList<Message>(favorites);
    }
}
