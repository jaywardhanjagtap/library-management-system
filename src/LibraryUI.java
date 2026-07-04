import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class LibraryUI extends JFrame {
    private Connection conn;
    private DefaultTableModel bookTableModel;
    private JTable bookTable;

    public LibraryUI(Connection conn) {
        this.conn = conn;

        setTitle("Library Management System");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // centers window on screen

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Books", createBooksPanel());
        tabs.addTab("Members", createMembersPanel());
        tabs.addTab("Transactions", createTransactionsPanel());
        add(tabs);
        setVisible(true);
    }

    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- Table setup ---
        String[] columns = {"ID", "Title", "Author", "ISBN", "Total", "Available"};
        bookTableModel = new DefaultTableModel(columns, 0);
        bookTable = new JTable(bookTableModel);
        JScrollPane scrollPane = new JScrollPane(bookTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // --- Form for adding a book ---
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 5, 5));
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField isbnField = new JTextField();
        JTextField copiesField = new JTextField();
        JButton addButton = new JButton("Add Book");

        formPanel.add(new JLabel("Title"));
        formPanel.add(new JLabel("Author"));
        formPanel.add(new JLabel("ISBN"));
        formPanel.add(new JLabel("Copies"));
        formPanel.add(new JLabel("")); // empty spot above button
        formPanel.add(titleField);
        formPanel.add(authorField);
        formPanel.add(isbnField);
        formPanel.add(copiesField);
        formPanel.add(addButton);

        panel.add(formPanel, BorderLayout.SOUTH);

        // --- Button action ---
        addButton.addActionListener(e -> {
            try {
                String title = titleField.getText();
                String author = authorField.getText();
                String isbn = isbnField.getText();
                int copies = Integer.parseInt(copiesField.getText());

                BookDAO.addBook(conn, title, author, isbn, copies);

                titleField.setText("");
                authorField.setText("");
                isbnField.setText("");
                copiesField.setText("");

                refreshBookTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Copies must be a number.");
            }
        });

        refreshBookTable(); // load existing books on startup
        return panel;
    }

    private void refreshBookTable() {
        bookTableModel.setRowCount(0); // clear existing rows
        String sql = "SELECT id, title, author, isbn, total_copies, available_copies FROM books";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                bookTableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("author"),
                    rs.getString("isbn"),
                    rs.getInt("total_copies"),
                    rs.getInt("available_copies")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load books: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String url = "jdbc:sqlite:library.db";
        try {
            Connection conn = DriverManager.getConnection(url);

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

            SwingUtilities.invokeLater(() -> new LibraryUI(conn));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private DefaultTableModel memberTableModel;
    private JTable memberTable;

    private JPanel createMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"ID", "Name", "Email", "Join Date"};
        memberTableModel = new DefaultTableModel(columns, 0);
        memberTable = new JTable(memberTableModel);
        JScrollPane scrollPane = new JScrollPane(memberTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField joinDateField = new JTextField();
        JButton addButton = new JButton("Add Member");

        formPanel.add(new JLabel("Name"));
        formPanel.add(new JLabel("Email"));
        formPanel.add(new JLabel("Join Date (YYYY-MM-DD)"));
        formPanel.add(new JLabel(""));
        formPanel.add(nameField);
        formPanel.add(emailField);
        formPanel.add(joinDateField);
        formPanel.add(addButton);

        panel.add(formPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String joinDate = joinDateField.getText();

            MemberDAO.addMember(conn, name, email, joinDate);

            nameField.setText("");
            emailField.setText("");
            joinDateField.setText("");

            refreshMemberTable();
        });

        refreshMemberTable();
        return panel;
    }

    private void refreshMemberTable() {
        memberTableModel.setRowCount(0);
        String sql = "SELECT id, name, email, join_date FROM members";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                memberTableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("join_date")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load members: " + e.getMessage());
        }
    }

    private JComboBox<String> bookDropdown;
    private JComboBox<String> memberDropdown;
    private JTextField transactionIdField;
    private DefaultTableModel transactionTableModel;
    private JTable transactionTable;

    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // --- Borrow section ---
        JPanel borrowPanel = new JPanel(new GridLayout(4, 2, 5, 10));
        borrowPanel.setBorder(BorderFactory.createTitledBorder("Borrow a Book"));

        bookDropdown = new JComboBox<>();
        memberDropdown = new JComboBox<>();
        JTextField borrowDateField = new JTextField("2026-07-04");
        JTextField dueDateField = new JTextField("2026-07-18");
        JButton borrowButton = new JButton("Borrow");

        borrowPanel.add(new JLabel("Select Book"));
        borrowPanel.add(bookDropdown);
        borrowPanel.add(new JLabel("Select Member"));
        borrowPanel.add(memberDropdown);
        borrowPanel.add(new JLabel("Borrow Date"));
        borrowPanel.add(borrowDateField);
        borrowPanel.add(new JLabel("Due Date"));
        borrowPanel.add(dueDateField);

        JPanel borrowButtonWrap = new JPanel();
        borrowButtonWrap.add(borrowButton);

        // --- Return section ---
        JPanel returnPanel = new JPanel(new GridLayout(2, 2, 5, 10));
        returnPanel.setBorder(BorderFactory.createTitledBorder("Return a Book"));

        transactionIdField = new JTextField();
        JTextField returnDateField = new JTextField("2026-07-04");
        JButton returnButton = new JButton("Return");

        returnPanel.add(new JLabel("Transaction ID"));
        returnPanel.add(transactionIdField);
        returnPanel.add(new JLabel("Return Date"));
        returnPanel.add(returnDateField);

        JPanel returnButtonWrap = new JPanel();
        returnButtonWrap.add(returnButton);

        panel.add(borrowPanel);
        panel.add(borrowButtonWrap);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(returnPanel);
        panel.add(returnButtonWrap);

        // --- Actions ---
        borrowButton.addActionListener(e -> {
            try {
                int bookId = extractId((String) bookDropdown.getSelectedItem());
                int memberId = extractId((String) memberDropdown.getSelectedItem());
                TransactionDAO.borrowBook(conn, bookId, memberId, borrowDateField.getText(), dueDateField.getText());
                refreshBookTable();
                refreshDropdowns();
                refreshTransactionTable();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Select a valid book and member.");
            }
        });

        returnButton.addActionListener(e -> {
            try {
                int transactionId = Integer.parseInt(transactionIdField.getText());
                TransactionDAO.returnBook(conn, transactionId, returnDateField.getText());
                refreshBookTable();
                transactionIdField.setText("");
                refreshTransactionTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Transaction ID must be a number.");
            }
        });

        // --- Transaction history table ---
        String[] txnColumns = {"Txn ID", "Book", "Member", "Borrow Date", "Due Date", "Return Date"};
        transactionTableModel = new DefaultTableModel(txnColumns, 0);
        transactionTable = new JTable(transactionTableModel);
        JScrollPane txnScroll = new JScrollPane(transactionTable);
        txnScroll.setPreferredSize(new Dimension(600, 200));

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(new JLabel("Transaction History"));
        panel.add(txnScroll);

        refreshDropdowns();
        refreshTransactionTable();
        return panel;
    }

    // Pulls "id" out of a dropdown string like "3 - The Hobbit"
    private int extractId(String dropdownText) {
        return Integer.parseInt(dropdownText.split(" - ")[0]);
    }

    private void refreshDropdowns() {
        bookDropdown.removeAllItems();
        memberDropdown.removeAllItems();

        try (Statement stmt = conn.createStatement()) {
            ResultSet books = stmt.executeQuery("SELECT id, title FROM books WHERE available_copies > 0");
            while (books.next()) {
                bookDropdown.addItem(books.getInt("id") + " - " + books.getString("title"));
            }

            ResultSet members = stmt.executeQuery("SELECT id, name FROM members");
            while (members.next()) {
                memberDropdown.addItem(members.getInt("id") + " - " + members.getString("name"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load dropdowns: " + e.getMessage());
        }
    }

    private void refreshTransactionTable() {
        transactionTableModel.setRowCount(0);
        String sql = "SELECT t.id, b.title, m.name, t.borrow_date, t.due_date, t.return_date " +
                     "FROM transactions t " +
                     "JOIN books b ON t.book_id = b.id " +
                     "JOIN members m ON t.member_id = m.id " +
                     "ORDER BY t.id DESC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                transactionTableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("name"),
                    rs.getString("borrow_date"),
                    rs.getString("due_date"),
                    rs.getString("return_date")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load transactions: " + e.getMessage());
        }
    }
}