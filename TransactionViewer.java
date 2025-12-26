import java.sql.*;

public class TransactionViewer {

    // static method so it can be called directly: TransactionViewer.printTransactions(accNo);
    public static void printTransactions(long accountNo) {
        String sql = "SELECT * FROM transition WHERE account_no = ? ORDER BY txn_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psmt = conn.prepareStatement(sql)) {

            psmt.setLong(1, accountNo);
            ResultSet rs = psmt.executeQuery();

            System.out.println("\n---- Transaction History ----");
            boolean found = false;

            while (rs.next()) {
                found = true;
                long acc = rs.getLong("account_no");
                String type = rs.getString("type");
                double amount = rs.getDouble("amount");
                long target = rs.getLong("target_account");
                Timestamp time = rs.getTimestamp("date_time"); // ✅ correct column name

                System.out.println("Account No: " + acc);
                System.out.println("Type: " + type);
                System.out.println("Amount: " + amount);
                if (target != 0) {
                    System.out.println("Target Account: " + target);
                }
                System.out.println("Date & Time: " + time);
                System.out.println("---------------------------");
            }

            if (!found) {
                System.out.println("No transactions found for this account.");
            }

        } catch (SQLException e) {
            System.out.println("Error while fetching transactions: " + e.getMessage());
        }
    }
}
