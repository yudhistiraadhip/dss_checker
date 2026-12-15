package id.go.bi.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

import id.go.bi.dbhelper.DBSQLFactory;

public class GsoParentAuction {
    
    public static boolean isGsoParentAuctionExist(String pac){
    	System.out.println("Checking if GsoParamCoupon is Exists");
        DBSQLFactory db = null;
        ResultSet rs = null;
        boolean resBool = false;
        //Statement stmt = null;
        PreparedStatement ps = null;
        
        try{
            db = new DBSQLFactory();
            //stmt = db.getConnection().createStatement();
            String sql = "SELECT * FROM GSO_PARENT_AUCTION_CODE WHERE PARENT_AUCTION_CODE = ?";
            ps = db.getConnection().prepareStatement(sql);
            ps.setString(1, pac);
            rs = ps.executeQuery();
            if(rs.next()){
                resBool = true;
            }
            
            rs.close();
            ps.close();
            db.closeConnection();
        }
        catch(Exception ex){}
        return resBool;
    }
}
