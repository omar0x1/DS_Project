import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Saraha (Modified Version) project.
 * Loads data once at startup and saves data once on exit.
 */
public class Main {
    public static void main(String[] args) {
        SarahaSystem system = new SarahaSystem();
        system.loadData();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("   Welcome to Saraha (Modified Version)  ");
        System.out.println("=========================================");

        while (running) {
            User currentUser = system.getLoggedInUser();

            if (currentUser == null) {
                System.out.println("\n--- Main Menu ---");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit & Save");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1":
                        System.out.print("Enter username: ");
                        String regUsername = scanner.nextLine().trim();
                        System.out.print("Enter password: ");
                        String regPassword = scanner.nextLine().trim();
                        User newUser = system.registerUser(regUsername, regPassword);
                        System.out.println("Registered successfully! Your User ID is: " + newUser.getUserID());
                        break;

                    case "2":
                        System.out.print("Enter User ID (e.g., U1): ");
                        String loginID = scanner.nextLine().trim();
                        System.out.print("Enter password: ");
                        String loginPass = scanner.nextLine().trim();
                        User logged = system.login(loginID, loginPass);
                        if (logged != null) {
                            System.out.println("Welcome, " + logged.getUsername() + " (" + logged.getUserID() + ")!");
                        } else {
                            System.out.println("Invalid User ID or password.");
                        }
                        break;

                    case "3":
                        system.saveData();
                        System.out.println("Data saved. Goodbye!");
                        running = false;
                        break;

                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } else {
                System.out.println("\n--- User Menu (" + currentUser.getUsername() + " | ID: " + currentUser.getUserID() + ") ---");
                System.out.println("1. Send Message");
                System.out.println("2. Undo Last Sent Message");
                System.out.println("3. Add Contact");
                System.out.println("4. Remove Contact");
                System.out.println("5. Search Contact");
                System.out.println("6. View Contacts (Sorted by Message Count)");
                System.out.println("7. View Sent Messages (Latest to Oldest)");
                System.out.println("8. View Received Messages from a Contact");
                System.out.println("9. Add Message to Favorites");
                System.out.println("10. Remove Oldest Message from Favorites");
                System.out.println("11. View Favorite Messages");
                System.out.println("12. Logout");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1":
                        System.out.print("Enter Receiver User ID: ");
                        String receiverID = scanner.nextLine().trim();
                        if (system.findUser(receiverID) == null) {
                            System.out.println("Receiver user NOT FOUND.");
                            break;
                        }
                        System.out.print("Enter message content: ");
                        String content = scanner.nextLine();
                        Message sent = system.sendMessage(currentUser.getUserID(), receiverID, content);
                        if (sent != null) {
                            System.out.println("Message sent! ID: " + sent.getMessageID());
                        }
                        break;

                    case "2":
                        Message undone = system.undoLastMessage(currentUser.getUserID());
                        if (undone != null) {
                            System.out.println("Undid message: " + undone.getMessageInfo());
                        } else {
                            System.out.println("No sent messages to undo.");
                        }
                        break;

                    case "3":
                        System.out.print("Enter User ID to add as contact: ");
                        String addID = scanner.nextLine().trim();
                        if (system.findUser(addID) == null) {
                            System.out.println("User does not exist in the system.");
                            break;
                        }
                        System.out.print("Enter alias (nickname) for this contact: ");
                        String alias = scanner.nextLine().trim();
                        if (alias.isEmpty()) {
                            alias = "User-" + addID;
                        }
                        if (currentUser.addContact(addID, alias)) {
                            System.out.println("Contact added successfully!");
                        }
                        break;

                    case "4":
                        System.out.print("Enter Contact User ID to remove: ");
                        String removeID = scanner.nextLine().trim();
                        if (currentUser.removeContact(removeID)) {
                            System.out.println("Contact removed. (Messages between you are still kept.)");
                        } else {
                            System.out.println("Contact NOT FOUND.");
                        }
                        break;

                    case "5":
                        System.out.print("Enter Contact User ID to search: ");
                        String searchID = scanner.nextLine().trim();
                        Contact found = currentUser.searchContact(searchID);
                        if (found != null) {
                            System.out.println("Found: " + found.getContactDetails());
                        } else {
                            System.out.println("NOT FOUND");
                        }
                        break;

                    case "6":
                        List<Contact> sortedContacts = currentUser.viewContactsSorted();
                        if (sortedContacts.isEmpty()) {
                            System.out.println("No contacts yet.");
                        } else {
                            System.out.println("--- Contacts (Sorted by Message Count) ---");
                            for (Contact c : sortedContacts) {
                                System.out.println(c.getContactDetails());
                            }
                        }
                        break;

                    case "7":
                        List<Message> sentList = currentUser.viewSentMessages();
                        if (sentList.isEmpty()) {
                            System.out.println("No sent messages.");
                        } else {
                            System.out.println("--- Sent Messages (Latest to Oldest) ---");
                            for (Message m : sentList) {
                                System.out.println(m.getMessageInfo());
                            }
                        }
                        break;

                    case "8":
                        System.out.print("Enter Sender/Contact User ID: ");
                        String senderID = scanner.nextLine().trim();
                        List<Message> received = currentUser.viewReceivedMessages(senderID);
                        if (received.isEmpty()) {
                            System.out.println("No received messages from " + senderID + ".");
                        } else {
                            System.out.println("--- Received Messages from " + senderID + " ---");
                            for (Message m : received) {
                                System.out.println(m.getMessageInfo());
                            }
                        }
                        break;

                    case "9":
                        System.out.print("Enter Message ID to add to favorites: ");
                        String favID = scanner.nextLine().trim();
                        if (currentUser.addFavorite(favID)) {
                            System.out.println("Message added to favorites!");
                        }
                        break;

                    case "10":
                        Message removedFav = currentUser.removeOldestFavorite();
                        if (removedFav != null) {
                            System.out.println("Removed oldest favorite: " + removedFav.getMessageInfo());
                        } else {
                            System.out.println("Favorites list is empty.");
                        }
                        break;

                    case "11":
                        List<Message> favs = currentUser.viewFavorites();
                        if (favs.isEmpty()) {
                            System.out.println("No favorite messages.");
                        } else {
                            System.out.println("--- Favorite Messages ---");
                            for (Message m : favs) {
                                System.out.println(m.getMessageInfo());
                            }
                        }
                        break;

                    case "12":
                        system.logout(currentUser.getUserID());
                        System.out.println("Logged out successfully.");
                        break;

                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        }

        scanner.close();
    }
}
