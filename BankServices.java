import java.sql.*;
public class BankServices {
    private AccountDAO accountDAO=new AccountDAO();
    private TransitionDAO transitionDAO=new TransitionDAO();

    public void deposite(long accountNo,double amount) throws SQLException{
        if(amount<=0) throw new IllegalArgumentException("amount should be greater than 0");
        Connection conn=null;
        try{
             conn =DBConnection.getConnection();
            conn.setAutoCommit(false);
                double bal=accountDAO.getBalance(accountNo);
                double newBal= bal+amount;
                accountDAO.updateBalance(conn, accountNo, newBal);
                String sql = "insert into transition( account_no,type,amount) values(?,'deposite',?)";
            try(
            PreparedStatement psmt =conn.prepareStatement(sql);){
                psmt.setLong(1,accountNo);
               
                psmt.setDouble(2,amount);
                psmt.executeUpdate();

            }
            conn.commit();
            
                
        }catch(Exception ex){
if(conn!=null) conn.rollback();
throw ex;
        } finally{
            if(conn!=null) conn.close();
        }
        
    }

    public void withdraw(long accountNo,double amount)throws SQLException{
        if(amount<=0) throw new IllegalArgumentException("amount is invalid");

        Connection conn=null;
        try{
            conn= DBConnection.getConnection();
            conn.setAutoCommit(false);
            double bal=accountDAO.getBalance(accountNo);
            if(bal<amount) throw new IllegalArgumentException("insufficiant amount");
            double newBal= bal-amount;
            accountDAO.updateBalance(conn, accountNo, newBal);
            String sql= "insert into transition(account_no,type,amount) values(?,'withdraw',?)";
            try(
                PreparedStatement psmt =conn.prepareStatement(sql)
            ){
                psmt.setLong(1,accountNo);
                psmt.setDouble(2,amount);
                psmt.executeUpdate();

            }
            conn.commit();
        }
        catch(Exception ex){
            if(conn!=null) conn.rollback();
            throw ex;
        }
        finally{
            if(conn!=null) conn.close();
        }


    }
     public void transfer(long fromAcc,long toAcc,double amount) throws SQLException{
        if(amount<=0 ) throw new IllegalArgumentException("amount should be greater than 0");
        Connection conn=null;
       
        try{

            conn=DBConnection.getConnection();
         conn.setAutoCommit(false);
             
        
         double fromBal = accountDAO.getBalance(fromAcc);
         if(fromBal<amount) throw new IllegalArgumentException("money insufficient");
         double toBal=accountDAO.getBalance(toAcc);

         accountDAO.updateBalance(conn, fromAcc, fromBal-amount);
         accountDAO.updateBalance(conn, toAcc, toBal+amount);
         
         String sql="insert into transition(account_no,type,amount,target_account) values(?,'transfer',?,?)";
         try(  
            PreparedStatement psmt =conn.prepareStatement(sql)){
            psmt.setLong(1,fromAcc);
            psmt.setDouble(2,amount);
            psmt.setLong(3,toAcc);

            psmt.executeUpdate();
         }
         try(PreparedStatement psmt =conn.prepareStatement(sql)){
            psmt.setLong(1,toAcc);
            psmt.setDouble(2,amount);
            psmt.setLong(3,fromAcc);
            psmt.executeUpdate();
         }
         conn.commit();
            
        }catch( Exception ex){
            if(conn!=null) conn.rollback();
            throw ex;
        }
        finally{
            if(conn!=null)conn.close();
        }
     }
}
