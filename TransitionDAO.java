
import java.sql.*;
public class TransitionDAO {
    public void addTransition(long account_no,String type,double amount,Long target_account)throws SQLException{
        String sql="insert into transition( account_no,type,amount, target_account) values (?,?,?,?)";
        try( 
            Connection conn=DBConnection.getConnection();
           
             PreparedStatement psmt = conn.prepareStatement(sql)){
                psmt.setLong(1,account_no);
                psmt.setString(2,type);
                psmt.setDouble(3,amount);
                if(target_account==null){
                    psmt.setNull(4,Types.BIGINT);
                }else{
                    psmt.setLong(4,target_account);
                    
            }
            psmt.executeUpdate();
                }
        
    }
}

