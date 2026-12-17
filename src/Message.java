import java.time.LocalDateTime;

public class Message {

    private String messageID;
    private String senderID;
    private String receiverID;
    private String content;
    private String timestamp;

    public Message(String messageID, String senderID, String receiverID, String content) {
        this.messageID = messageID;
        this.senderID = senderID;
        this.receiverID = receiverID;
        this.content = content;
        this.timestamp = LocalDateTime.now().toString().substring(0, 19).replace("T", " ");
    }

    public Message(String messageID, String senderID, String receiverID, String content, String timestamp) {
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

    public String getTimestamp() {
        return timestamp;
    }

    public String getMessageInfo() {
        return "[" + messageID + "] From: " + senderID + " To: " + receiverID + " | " + content + " (" + timestamp + ")";
    }
}
