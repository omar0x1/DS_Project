# Saraha (Modified Version) — Data Structures Project

A console-based anonymous messaging application written in **Java** for the Data Structures course (Tanta University, Faculty of Computers and Informatics).

## Data Structures Used
- **`HashMap<String, User>`** (`SarahaSystem.users`): $O(1)$ average-time user lookup by `userID` for login, search, and messaging.
- **`Stack<Message>`** (`User.undoStack`): LIFO structure for undoing the last sent message in $O(1)$.
- **`Deque<Message>` / `ArrayDeque`** (`User.favorites`): FIFO queue for adding favorites and removing the oldest favorite in $O(1)$.
- **`ArrayList<Contact>` & `ArrayList<Message>`**: Stores contacts, inbox, and sent messages; supports reverse traversal (latest to oldest) and sorting contacts by message count.

## Project Structure
- `src/Message.java` — Message entity with ID, sender/receiver IDs, content, and timestamp.
- `src/Contact.java` — Contact entity with ID, alias, and exchanged message count.
- `src/User.java` — User entity managing contacts, inbox, sent messages, favorites, and undo stack.
- `src/SarahaSystem.java` — System controller for authentication, messaging, and file persistence (`data/*.txt`).
- `src/Main.java` — Console menu entry point.

## How to Run
```bash
javac -d out src/*.java
java -cp out Main
```
