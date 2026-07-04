import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Scanner;

public static void main(String[] args) {
    String url = "jdbc:sqlite:library.db";
    Scanner scanner = new Scanner(System.in);

    try (Connection conn = DriverManager.getConnection(url)) {
        if (conn != null) {
            System.out.println("Connected to SQLite database successfully!");
        }

        Statement stmt = conn.createStatement();

        stmt.execute("CREATE TABLE IF NOT EXISTS books (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "title TEXT NOT NULL," +
            "author TEXT NOT NULL," +
            "isbn TEXT," +
            "total_copies INTEGER NOT NULL," +
            "available_copies INTEGER NOT NULL)");

        stmt.execute("CREATE TABLE IF NOT EXISTS members (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "name TEXT NOT NULL," +
            "email TEXT," +
            "join_date TEXT)");

        stmt.execute("CREATE TABLE IF NOT EXISTS transactions (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "book_id INTEGER," +
            "member_id INTEGER," +
            "borrow_date TEXT," +
            "due_date TEXT," +
            "return_date TEXT," +
            "FOREIGN KEY(book_id) REFERENCES books(id)," +
            "FOREIGN KEY(member_id) REFERENCES members(id))");

        boolean running = true;
        while (running) {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Book");
            System.out.println("2. List Books");
            System.out.println("3. Add Member");
            System.out.println("4. List Members");
            System.out.println("5. Borrow Book");
            System.out.println("6. Return Book");
            System.out.println("7. Exit");
            System.out.print("Choose an option: ");

            int choice = Integer.parseInt(scanner.nextLine());

            switch (choice) {
                case 1:
                    System.out.print("Title: ");
                    String title = scanner.nextLine();
                    System.out.print("Author: ");
                    String author = scanner.nextLine();
                    System.out.print("ISBN: ");
                    String isbn = scanner.nextLine();
                    System.out.print("Number of copies: ");
                    int copies = Integer.parseInt(scanner.nextLine());
                    BookDAO.addBook(conn, title, author, isbn, copies);
                    break;

                case 2:
                    BookDAO.listBooks(conn);
                    break;

                case 3:
                    System.out.print("Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Email: ");
                    String email = scanner.nextLine();
                    System.out.print("Join date (YYYY-MM-DD): ");
                    String joinDate = scanner.nextLine();
                    MemberDAO.addMember(conn, name, email, joinDate);
                    break;

                case 4:
                    MemberDAO.listMembers(conn);
                    break;

                case 5:
                    System.out.print("Book ID: ");
                    int bId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Member ID: ");
                    int mId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Borrow date (YYYY-MM-DD): ");
                    String bDate = scanner.nextLine();
                    System.out.print("Due date (YYYY-MM-DD): ");
                    String dDate = scanner.nextLine();
                    TransactionDAO.borrowBook(conn, bId, mId, bDate, dDate);
                    break;

                case 6:
                    System.out.print("Transaction ID: ");
                    int tId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Return date (YYYY-MM-DD): ");
                    String rDate = scanner.nextLine();
                    TransactionDAO.returnBook(conn, tId, rDate);
                    break;

                case 7:
                    running = false;
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option, try again.");
            }
        }

    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage());
    }

    scanner.close();
}