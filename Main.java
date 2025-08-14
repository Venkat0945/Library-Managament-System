import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        LibraryApp app = new LibraryApp();
        app.run();
    }
}

/* Simple Book model */
class Book {
    private final String id;
    private final String title;
    private final String author;

    public Book(String id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }

    @Override
    public String toString() {
        return String.format("%s | %s | %s", id, title, author);
    }
}

/* Library holds books and handles file persistence */
class Library {
    private final List<Book> books = new ArrayList<>();
    private final String FILE_NAME = "library.txt";

    public synchronized void addBook(Book b) {
        books.add(b);
    }

    public synchronized List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public synchronized List<Book> search(String keyword) {
        List<Book> result = new ArrayList<>();
        if (keyword == null) return result;
        String k = keyword.toLowerCase();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(k) ||
                b.getAuthor().toLowerCase().contains(k) ||
                b.getId().toLowerCase().contains(k)) {
                result.add(b);
            }
        }
        return result;
    }

    public synchronized boolean deleteById(String id) {
        Iterator<Book> it = books.iterator();
        while (it.hasNext()) {
            Book b = it.next();
            if (b.getId().equals(id)) {
                it.remove();
                return true;
            }
        }
        return false;
    }

    public synchronized boolean isIdUnique(String id) {
        if (id == null) return false;
        for (Book b : books) if (b.getId().equals(id)) return false;
        return true;
    }

    /* Save to file. Fields are separated by '|' and sanitized. */
    public synchronized void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Book b : books) {
                String line = sanitize(b.getId()) + "|" + sanitize(b.getTitle()) + "|" + sanitize(b.getAuthor());
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving file: " + e.getMessage());
        }
    }

    /* Load from file into memory. */
    public synchronized void loadFromFile() {
        books.clear();
        File f = new File(FILE_NAME);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                // split into at most 3 parts to allow '|' inside fields (we sanitize on save)
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    books.add(new Book(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading file: " + e.getMessage());
        }
    }

    private String sanitize(String s) {
        if (s == null) return "";
        // remove newlines and replace '|' (our delimiter) to avoid corrupting the file
        return s.replace("\r", " ").replace("\n", " ").replace("|", "/").trim();
    }
}

/* Application loop and user interaction */
class LibraryApp {
    private final Scanner sc = new Scanner(System.in);
    private final Library library = new Library();

    public void run() {
        library.loadFromFile();
        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": handleAdd(); break;
                case "2": handleView(); break;
                case "3": handleSearch(); break;
                case "4": handleDelete(); break;
                case "5":
                    library.saveToFile();
                    System.out.println("Data saved. Exiting.");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n=== Library Management System ===");
        System.out.println("1. Add Book");
        System.out.println("2. View All Books");
        System.out.println("3. Search Book (by id/title/author)");
        System.out.println("4. Delete Book (by id)");
        System.out.println("5. Exit");
        System.out.print("Choose an option: ");
    }

    private void handleAdd() {
        System.out.print("Enter Book ID: ");
        String id = sc.nextLine().trim();
        if (id.isEmpty()) {
            System.out.println("ID cannot be empty.");
            return;
        }
        if (!library.isIdUnique(id)) {
            System.out.println("A book with this ID already exists. Choose a different ID.");
            return;
        }

        System.out.print("Enter Book Title: ");
        String title = sc.nextLine().trim();
        System.out.print("Enter Book Author: ");
        String author = sc.nextLine().trim();

        library.addBook(new Book(id, title, author));
        System.out.println("Book added successfully.");
    }

    private void handleView() {
        List<Book> all = library.getAllBooks();
        if (all.isEmpty()) {
            System.out.println("No books in the library.");
            return;
        }
        System.out.println("\n-- All Books --");
        for (Book b : all) System.out.println(b);
    }

    private void handleSearch() {
        System.out.print("Enter search keyword: ");
        String kw = sc.nextLine().trim();
        List<Book> res = library.search(kw);
        if (res.isEmpty()) {
            System.out.println("No books found for: " + kw);
            return;
        }
        System.out.println("Search results:");
        for (Book b : res) System.out.println(b);
    }

    private void handleDelete() {
        System.out.print("Enter Book ID to delete: ");
        String id = sc.nextLine().trim();
        if (library.deleteById(id)) {
            System.out.println("Book deleted.");
        } else {
            System.out.println("No book found with ID: " + id);
        }
    }
}
