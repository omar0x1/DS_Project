package Saraha;

public class Message {

            private String messageid;
            private String senderid;
            private String receiverid;
            private String content;
            private String timestamp;

            public Message() { }


            public Message(String messageid, String senderid, String receiverid, String content, String timestamp)
           {
                this.messageid = messageid;
                this.senderid = senderid;
                this.receiverid = receiverid;
                this.content = content;
                this.timestamp = timestamp;
            }


            public String getmessageinf() 
            {
                return "Message ID: " + messageid + "\nSender ID: " + senderid + "\nReceiver ID: " + receiverid + "\nContent: " + content + "\nTimestamp: " + timestamp;
            }


}
