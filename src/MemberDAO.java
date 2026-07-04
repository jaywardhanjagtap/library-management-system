import java.sql.*;

public class MemberDAO {
    public static void addMember(Connection conn, String name, String email, String joinDate) {
        String sql = "INSERT INTO members (name, email, join_date) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, joinDate);
            pstmt.executeUpdate();
            System.out.println("Member added: " + name);
        } catch (Exception e) {
            System.out.println("Failed to add member: " + e.getMessage());
        }
    }

    public static void listMembers(Connection conn) {
        String sql = "SELECT id, name, email, join_date FROM members";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- Library Members ---");
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String joinDate = rs.getString("join_date");

                System.out.println(id + ". " + name + " (" + email + ") - Joined on: " + joinDate);
            }

        } catch (Exception e) {
            System.out.println("Failed to fetch members: " + e.getMessage());
        }
    }
}