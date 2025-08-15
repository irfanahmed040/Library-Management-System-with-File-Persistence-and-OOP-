import java.io.*;
import java.util.*;

class Book implements Serializable {
    private String isbn;
    private String title;
    private String author;
    private boolean issued;

    public Book(String isbn, String title, String author) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.issued = false;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isIssued() { return issued; }
    public void setIssued(boolean issued) { this.issued = issued; }

    public String toString() {
        return String.format("%s - %s by %s [%s]", isbn, title, author, issued ? "Issued" : "Available");
    }
}

class Member implements Serializable {
    private String id;
    private String name;
    private List<String> issuedBooks;

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
        this.issuedBooks = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public List<String> getIssuedBooks() { return issuedBooks; }

    public void issueBook(String isbn) { issuedBooks.add(isbn); }
    public void returnBook(String isbn) { issuedBooks.remove(isbn); }

    public String toString() {
        return String.format("%s - %s | Issued Books: %s", id, name, issuedBooks.toString());
    }
}

class Library implements Serializable {
    private HashMap<String, Book> books;
    private HashMap<String, Member> members;

    public Library() {
        books = new HashMap<>();
        members = new HashMap<>();
    }

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
        System.out.println("Book added: " + book);
    }

    public void addMember(Member member) {
        members.put(member.getId(), member);
        System.out.println("Member added: " + member);
    }

    public void issueBook(String isbn, String memberId) {
        Book book = books.get(isbn);
        Member member = members.get(memberId);

        if (book == null) {
            System.out.println("Book not found!");
            return;
        }
        if (member == null) {
            System.out.println("Member not found!");
            return;
        }
        if (book.isIssued()) {
            System.out.println("Book already issued!");
            return;
        }
        book.setIssued(true);
        member.issueBook(isbn);
        System.out.println("Book issued to member.");
    }

    public void returnBook(String isbn, String memberId) {
        Book book = books.get(isbn);
        Member member = members.get(memberId);

        if (book == null || member == null || !book.isIssued() || !member.getIssuedBooks().contains(isbn)) {
            System.out.println("Invalid return operation.");
            return;
        }
        book.setIssued(false);
        member.returnBook(isbn);
        System.out.println("Book returned.");
    }

    public void searchBooks(String keyword) {
        boolean found = false;
        for (Book b : books.values()) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase()) || 
                b.getAuthor().toLowerCase().contains(keyword.toLowerCase())) {
                System.out.println(b);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No books found with that keyword.");
        }
    }

    public void viewMembers() {
        if (members.isEmpty()) {
            System.out.println("No members.");
            return;
        }
        for (Member m : members.values()) {
            System.out.println(m);
        }
    }

    public void viewBooks() {
        if (books.isEmpty()) {
            System.out.println("No books.");
            return;
        }
        for (Book b : books.values()) {
            System.out.println(b);
        }
    }

    // Persistence
    public void saveData(String fileName) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(this);
        }
    }

    public static Library loadData(String fileName) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileName))) {
            return (Library) ois.readObject();
        }
    }
}

public class LibrarySystem {
    private static final String DATA_FILE = "library_data.ser";
    private static Library library;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            File file = new File(DATA_FILE);
            if (file.exists()) {
                library = Library.loadData(DATA_FILE);
            } else {
                library = new Library();
            }
        } catch (Exception e) {
            library = new Library();
        }

        int choice;
        do {
            System.out.println("\n===== Library Management Menu =====");
            System.out.println("1. Add Book");
            System.out.println("2. Add Member");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. View All Books");
            System.out.println("6. View All Members");
            System.out.println("7. Search Books");
            System.out.println("8. Save & Exit");
            System.out.print("Enter choice: ");

            while (!scanner.hasNextInt()) {
                System.out.println("Invalid choice! Enter a number.");
                scanner.next();
            }
            choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter ISBN: ");
                    String isbn1 = scanner.nextLine();
                    System.out.print("Enter Title: ");
                    String title1 = scanner.nextLine();
                    System.out.print("Enter Author: ");
                    String author1 = scanner.nextLine();
                    library.addBook(new Book(isbn1, title1, author1));
                    break;
                case 2:
                    System.out.print("Enter Member ID: ");
                    String id = scanner.nextLine();
                    System.out.print("Enter Name: ");
                    String name = scanner.nextLine();
                    library.addMember(new Member(id, name));
                    break;
                case 3:
                    System.out.print("Enter ISBN: ");
                    String isbn2 = scanner.nextLine();
                    System.out.print("Enter Member ID: ");
                    String memberId1 = scanner.nextLine();
                    library.issueBook(isbn2, memberId1);
                    break;
                case 4:
                    System.out.print("Enter ISBN: ");
                    String isbn3 = scanner.nextLine();
                    System.out.print("Enter Member ID: ");
                    String memberId2 = scanner.nextLine();
                    library.returnBook(isbn3, memberId2);
                    break;
                case 5:
                    library.viewBooks();
                    break;
                case 6:
                    library.viewMembers();
                    break;
                case 7:
                    System.out.print("Enter keyword to search: ");
                    String keyword = scanner.nextLine();
                    library.searchBooks(keyword);
                    break;
                case 8:
                    try {
                        library.saveData(DATA_FILE);
                        System.out.println("Data saved. Exiting.");
                    } catch (IOException e) {
                        System.out.println("Error saving data!");
                    }
                    break;
                default:
                    System.out.println("Invalid choice!");
            }
        } while (choice != 8);
    }
}
