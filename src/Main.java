import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        SarahaSystem system = new SarahaSystem();
        system.loadData();

        Scanner sc = new Scanner(System.in);
        boolean running = true;

        System.out.println("Welcome to Saraha System");

        while (running) {
            User currentUser = system.getLoggedInUser();

            if (currentUser == null) {
                System.out.println();
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Enter choice: ");

                String choice = sc.nextLine();

                if (choice.equals("1")) {
                    System.out.print("Enter username: ");
                    String username = sc.nextLine();
                    System.out.print("Enter password: ");
                    String password = sc.nextLine();
                    User u = system.registerUser(username, password);
                    System.out.println("Registered! Your ID is: " + u.getUserID());
                } else if (choice.equals("2")) {
                    System.out.print("Enter User ID: ");
                    String id = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pass = sc.nextLine();
                    User u = system.login(id, pass);
                    if (u != null) {
                        System.out.println("Welcome " + u.getUsername());
                    } else {
                        System.out.println("Wrong ID or password.");
                    }
                } else if (choice.equals("3")) {
                    system.saveData();
                    System.out.println("Saved. Bye!");
                    running = false;
                } else {
                    System.out.println("Invalid choice.");
                }
            } else {
                System.out.println();
                System.out.println("User: " + currentUser.getUsername() + " (" + currentUser.getUserID() + ")");
                System.out.println("1. Send Message");
                System.out.println("2. Undo Last Sent Message");
                System.out.println("3. Add Contact");
                System.out.println("4. Remove Contact");
                System.out.println("5. Search Contact");
                System.out.println("6. View Contacts Sorted");
                System.out.println("7. View Sent Messages");
                System.out.println("8. View Received Messages from Contact");
                System.out.println("9. Add Message to Favorites");
                System.out.println("10. Remove Oldest Favorite");
                System.out.println("11. View Favorites");
                System.out.println("12. Logout");
                System.out.print("Enter choice: ");

                String choice = sc.nextLine();

                if (choice.equals("1")) {
                    System.out.print("Enter receiver ID: ");
                    String receiverID = sc.nextLine();
                    if (system.findUser(receiverID) == null) {
                        System.out.println("User not found.");
                    } else {
                        System.out.print("Enter message: ");
                        String content = sc.nextLine();
                        Message m = system.sendMessage(currentUser.getUserID(), receiverID, content);
                        if (m != null) {
                            System.out.println("Message sent. ID: " + m.getMessageID());
                        }
                    }
                } else if (choice.equals("2")) {
                    Message undone = system.undoLastMessage(currentUser.getUserID());
                    if (undone != null) {
                        System.out.println("Undone: " + undone.getMessageInfo());
                    } else {
                        System.out.println("No messages to undo.");
                    }
                } else if (choice.equals("3")) {
                    System.out.print("Enter contact user ID: ");
                    String addID = sc.nextLine();
                    if (system.findUser(addID) == null) {
                        System.out.println("User does not exist.");
                    } else {
                        System.out.print("Enter alias: ");
                        String alias = sc.nextLine();
                        if (alias.equals("")) {
                            alias = "User-" + addID;
                        }
                        if (currentUser.addContact(addID, alias)) {
                            System.out.println("Contact added.");
                        }
                    }
                } else if (choice.equals("4")) {
                    System.out.print("Enter contact ID to remove: ");
                    String removeID = sc.nextLine();
                    if (currentUser.removeContact(removeID)) {
                        System.out.println("Contact removed.");
                    } else {
                        System.out.println("NOT FOUND");
                    }
                } else if (choice.equals("5")) {
                    System.out.print("Enter contact ID to search: ");
                    String searchID = sc.nextLine();
                    Contact c = currentUser.searchContact(searchID);
                    if (c != null) {
                        System.out.println(c.getContactDetails());
                    } else {
                        System.out.println("NOT FOUND");
                    }
                } else if (choice.equals("6")) {
                    List<Contact> list = currentUser.viewContactsSorted();
                    if (list.isEmpty()) {
                        System.out.println("No contacts.");
                    } else {
                        for (int i = 0; i < list.size(); i++) {
                            System.out.println(list.get(i).getContactDetails());
                        }
                    }
                } else if (choice.equals("7")) {
                    List<Message> list = currentUser.viewSentMessages();
                    if (list.isEmpty()) {
                        System.out.println("No sent messages.");
                    } else {
                        for (int i = 0; i < list.size(); i++) {
                            System.out.println(list.get(i).getMessageInfo());
                        }
                    }
                } else if (choice.equals("8")) {
                    System.out.print("Enter contact ID: ");
                    String senderID = sc.nextLine();
                    List<Message> list = currentUser.viewReceivedMessages(senderID);
                    if (list.isEmpty()) {
                        System.out.println("No messages from " + senderID);
                    } else {
                        for (int i = 0; i < list.size(); i++) {
                            System.out.println(list.get(i).getMessageInfo());
                        }
                    }
                } else if (choice.equals("9")) {
                    System.out.print("Enter message ID: ");
                    String favID = sc.nextLine();
                    if (currentUser.addFavorite(favID)) {
                        System.out.println("Added to favorites.");
                    }
                } else if (choice.equals("10")) {
                    Message removed = currentUser.removeOldestFavorite();
                    if (removed != null) {
                        System.out.println("Removed: " + removed.getMessageInfo());
                    } else {
                        System.out.println("Favorites is empty.");
                    }
                } else if (choice.equals("11")) {
                    List<Message> list = currentUser.viewFavorites();
                    if (list.isEmpty()) {
                        System.out.println("No favorites.");
                    } else {
                        for (int i = 0; i < list.size(); i++) {
                            System.out.println(list.get(i).getMessageInfo());
                        }
                    }
                } else if (choice.equals("12")) {
                    system.logout(currentUser.getUserID());
                    System.out.println("Logged out.");
                } else {
                    System.out.println("Invalid choice.");
                }
            }
        }

        sc.close();
    }
}
