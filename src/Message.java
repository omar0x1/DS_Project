import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single anonymous message between two users.
 */
public class Message {
    private String messageID;
    private String senderID;
    private String receiverID;
    private String content;
    private LocalDateTime timestamp;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Message(String messageID, String senderID, String receiverID, String content) {
        this.messageID = messageID;
        this.senderID = senderID;
        this.receiverID = receiverID;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    // Constructor used when loading saved messages from file
    public Message(String messageID, String senderID, String receiverID, String content, LocalDateTime timestamp) {
        this.messageID = messageID;
        this.senderID = senderID;
        this.receiverID = receiverID;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getMessageID() {
        return messageID;
    }

    public String getSenderID() {
        return senderID;
    }

    public String getReceiverID() {
        return receiverID;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    /**
     * Returns formatted message details for display.
     */
    public String getMessageInfo() {
        return "[" + messageID + "] From: " + senderID + " -> To: " + receiverID
                + " | \"" + content + "\" (" + getFormattedTimestamp() + ")";
    }

    @Override
    public String toString() {
        return getMessageInfo();
    }
}
