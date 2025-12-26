import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;

public class AccountDAO {

    // ✅ Method to create a new account
    public long createAccount(String name, int pin, double initialDeposit) throws SQLException {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBConnection.getConnection(); // Get database connection
            long accountNo = generateAccountNumber(); // Generate account number

            String sql = "INSERT INTO accounts(account_no, name, pin, balance, status) VALUES (?, ?, ?, ?, 'ACTIVE')";
            pstmt = conn.prepareStatement(sql);
            pstmt.setLong(1, accountNo);
            pstmt.setString(2, name);
            pstmt.setInt(3, pin);
            pstmt.setDouble(4, initialDeposit);

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                // Initial transaction record
                TransitionDAO txnDao = new TransitionDAO();
                txnDao.addTransition(accountNo, "DEPOSIT", initialDeposit, null);
                return accountNo;
            } else {
                throw new SQLException("Failed to create account.");
            }

        } finally {
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        }
    }

    // ✅ Generate a unique random account number
    private long generateAccountNumber() {
        Random rnd = new Random();
        long base = 1000000000L; // 10-digit start
        long add = Math.abs(rnd.nextLong()) % 9000000000L; // Add random number
        return base + add;
    }

    // ✅ Authenticate account login
    public boolean authenticate(long accountNo, int pin) throws SQLException {
        String sql = "SELECT pin, status FROM accounts WHERE account_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, accountNo);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int dbPin = rs.getInt("pin");
                String status = rs.getString("status");
                return (dbPin == pin) && "ACTIVE".equalsIgnoreCase(status);
            } else {
                return false;
            }
        }
    }

    // ✅ Get balance
    public double getBalance(long accountNo) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_no = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, accountNo);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("balance");
            } else {
                throw new SQLException("Account not found.");
            }
        }
    }

    // ✅ Update balance
    public void updateBalance(Connection conn, long accountNo, double newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_no = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newBalance);
            pstmt.setLong(2, accountNo);
            int r = pstmt.executeUpdate();
            if (r == 0)
                throw new SQLException("Failed to update balance, account not found.");
        }
    }
}
