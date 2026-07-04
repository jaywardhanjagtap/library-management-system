import java.sql.*;

public class BookDAO {
    public static void addBook(Connection conn, String title, String author, String isbn, int copies) {

        String sql = "INSERT INTO books (title, author, isbn, total_copies, available_copies) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.setString(2, author);
            pstmt.setString(3, isbn);
            pstmt.setInt(4, copies);
            pstmt.setInt(5, copies); // available = total initially
            pstmt.executeUpdate();
            System.out.println("Book added: " + title);
        } catch (Exception e) {
            System.out.println("Failed to add book: " + e.getMessage());
        }
    }

    public static void listBooks(Connection conn) {
    String sql = "SELECT id, title, author, isbn, total_copies, available_copies FROM books";
        try (Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

        System.out.println("\n--- Library Books ---");
        while (rs.next()) {
            int id = rs.getInt("id");
            String title = rs.getString("title");
            String author = rs.getString("author");
            int available = rs.getInt("available_copies");
            int total = rs.getInt("total_copies");

            System.out.println(id + ". " + title + " by " + author +
                " (" + available + "/" + total + " available)");
        }

    } catch (Exception e) {
    System.out.println("Failed to fetch books: " + e.getMessage());
    }
}
    }