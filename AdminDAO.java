import java.sql.*;
import java.util.Scanner;

public class AdminDAO {

   
    public static boolean authenticate(String username, String password) {
        
        return username.equals("sanket") && password.equals("admin456");
    }

   
    public static void adminMenu(Scanner sc) throws SQLException {
        while (true) {
            System.out.println("\n===== Admin Menu =====");
            System.out.println("1. View all accounts");
            System.out.println("2. View all transactions");
            System.out.println("3. Delete an account");
            System.out.println("4. Exit admin panel");
            System.out.print("Enter your choice: ");
            int ch = Integer.parseInt(sc.nextLine());

            switch (ch) {
                case 1 -> viewAllAccounts();
                case 2 -> viewAllTransactions();
                case 3 -> {
                    System.out.print("Enter account number to delete: ");
                    long accNo = Long.parseLong(sc.nextLine());
                    deleteAccount(accNo);
                }
                case 4 -> {
                    System.out.println("Exiting admin panel...");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

   
    private static void viewAllAccounts() throws SQLException {
        String sql = "SELECT account_no, name, balance, status FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- Account List ---");
            while (rs.next()) {
                System.out.println("Account No: " + rs.getLong("account_no"));
                System.out.println("Name: " + rs.getString("name"));
                System.out.println("Balance: " + rs.getDouble("balance"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("-----------------------------");
            }
        }
    }

    
    private static void viewAllTransactions() throws SQLException {
        String sql = "SELECT * FROM transition ORDER BY txn_id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n--- All Transactions ---");
            while (rs.next()) {
                System.out.println("Transaction ID: " + rs.getInt("txn_id"));
                System.out.println("Account No: " + rs.getLong("account_no"));
                System.out.println("Type: " + rs.getString("type"));
                System.out.println("Amount: " + rs.getDouble("amount"));
                System.out.println("Target Account: " + rs.getLong("target_account"));
                System.out.println("Date & Time: " + rs.getTimestamp("date_time"));
                System.out.println("-----------------------------------");
            }
        }
    }

    
    private static void deleteAccount(long accountNo) throws SQLException {
        String sql = "DELETE FROM accounts WHERE account_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, accountNo);
            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                System.out.println("Account deleted successfully.");
            } else {
                System.out.println("Account not found.");
            }
        }
    }
}
