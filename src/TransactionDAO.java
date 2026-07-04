import java.sql.*;

public class TransactionDAO {
    public static void borrowBook(Connection conn, int bookId, int memberId, String borrowDate, String dueDate) {
        String checkSql = "SELECT available_copies FROM books WHERE id = ?";
        String insertSql = "INSERT INTO transactions (book_id, member_id, borrow_date, due_date, return_date) VALUES (?, ?, ?, ?, NULL)";
        String updateSql = "UPDATE books SET available_copies = available_copies - 1 WHERE id = ?";

        try {
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, bookId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                int available = rs.getInt("available_copies");
                if (available <= 0) {
                    System.out.println("No copies available to borrow.");
                    return;
                }
            } else {
                System.out.println("Book not found.");
                return;
            }

            PreparedStatement insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setInt(1, bookId);
            insertStmt.setInt(2, memberId);
            insertStmt.setString(3, borrowDate);
            insertStmt.setString(4, dueDate);
            insertStmt.executeUpdate();

            PreparedStatement updateStmt = conn.prepareStatement(updateSql);
            updateStmt.setInt(1, bookId);
            updateStmt.executeUpdate();

            System.out.println("Book borrowed successfully.");

        } catch (Exception e) {
            System.out.println("Failed to borrow book: " + e.getMessage());
        }
    }

    public static void returnBook(Connection conn, int transactionId, String returnDate) {
        String getBookSql = "SELECT book_id FROM transactions WHERE id = ? AND return_date IS NULL";
        String updateTransactionSql = "UPDATE transactions SET return_date = ? WHERE id = ?";
        String updateBookSql = "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?";

        try {
            PreparedStatement getStmt = conn.prepareStatement(getBookSql);
            getStmt.setInt(1, transactionId);
            ResultSet rs = getStmt.executeQuery();

            if (!rs.next()) {
                System.out.println("Transaction not found or already returned.");
                return;
            }
            int bookId = rs.getInt("book_id");

            PreparedStatement updateTransactionStmt = conn.prepareStatement(updateTransactionSql);
            updateTransactionStmt.setString(1, returnDate);
            updateTransactionStmt.setInt(2, transactionId);
            updateTransactionStmt.executeUpdate();

            PreparedStatement updateBookStmt = conn.prepareStatement(updateBookSql);
            updateBookStmt.setInt(1, bookId);
            updateBookStmt.executeUpdate();

            System.out.println("Book returned successfully.");

        } catch (Exception e) {
            System.out.println("Failed to return book: " + e.getMessage());
        }
    }

    public static void listTransactions(Connection conn, java.util.List<Object[]> resultHolder) {
        String sql = "SELECT t.id, b.title, m.name, t.borrow_date, t.due_date, t.return_date " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.id " +
                     "JOIN members m ON t.member_id = m.id " +
                     "ORDER BY t.id DESC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                resultHolder.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("name"),
                    rs.getString("borrow_date"),
                    rs.getString("due_date"),
                    rs.getString("return_date")
                });
            }
        } catch (Exception e) {
            System.out.println("Failed to fetch transactions: " + e.getMessage());
        }
    }
}