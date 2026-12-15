package Saraha;

public class Contact {

    private String alias;
    private String contactuserid;
    private int messagecount;


    public Contact() { }

    public Contact(String alias, String contactuserid, int messagecount)
   {
        this.alias = alias;
        this.contactuserid = contactuserid;
        this.messagecount = messagecount;
    
    }

    public void messagecount()
    {
        messagecount++;
    }


    public String getcontactdetails() 
    {
        return "Alias: " + alias + "\nContact User ID: " + contactuserid + "\nMessage Count: " + messagecount;
    }

}
