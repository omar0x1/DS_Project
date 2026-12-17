public class Contact {

    private String contactUserID;
    private String alias;
    private int messageCount;

    public Contact(String contactUserID, String alias, int messageCount) {
        this.contactUserID = contactUserID;
        this.alias = alias;
        this.messageCount = messageCount;
    }

    public String getContactUserID() {
        return contactUserID;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(int messageCount) {
        this.messageCount = messageCount;
    }

    public void incrementMessageCount() {
        messageCount++;
    }

    public void decrementMessageCount() {
        if (messageCount > 0) {
            messageCount--;
        }
    }

    public String getContactDetails() {
        return "ID: " + contactUserID + " | Alias: " + alias + " | Messages: " + messageCount;
    }
}
