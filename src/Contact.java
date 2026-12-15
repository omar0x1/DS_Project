/**
 * Represents a saved contact for a user, storing their ID, alias, and message count.
 */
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
        this.messageCount++;
    }

    public void decrementMessageCount() {
        if (this.messageCount > 0) {
            this.messageCount--;
        }
    }

    /**
     * Returns formatted contact details for display.
     */
    public String getContactDetails() {
        return "Contact ID: " + contactUserID + " | Alias: " + alias + " | Messages: " + messageCount;
    }

    @Override
    public String toString() {
        return getContactDetails();
    }
}
