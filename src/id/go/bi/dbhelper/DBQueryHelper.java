package id.go.bi.dbhelper;

import id.go.bi.helper.FunctionCalc;
import id.go.bi.model.GsoParentAuction;
import id.go.bi.model.ParameterCoupon;
import id.go.bi.model.ResultJoin;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;

public class DBQueryHelper {
	
//private static final Logger log = LoggerFactory.getLogger(DBQueryHelper.class);

    public static ArrayList<ResultJoin> joinTable2(String sessId) throws Exception{
        
        DBSQLFactory db = new DBSQLFactory();
        Statement stmt = null;
        ResultSet rs = null;
        ArrayList<ResultJoin> aList = new ArrayList<ResultJoin>();
        
        try{
            db = new DBSQLFactory();

            stmt = db.getConnection().createStatement();
            rs = stmt.executeQuery("SELECT * FROM AUCTION_WINNER_" +sessId);

            while ( rs.next() ) {
                String comStrAi = "AI Different";
                String comStrCv= "CV Different";
                String btSn = rs.getString("SEQUENCE_NUMBER");
                long btCai = rs.getLong("CAL_ACCRUED_INTEREST");
                long btCpcv = rs.getLong("CAL_PROCEED_CASH_VALUE");
                long awAi = rs.getLong("ACCRUED_INTEREST");
                long awPcv = rs.getLong("PROCEED_CASH_VALUE");
                double btY = rs.getDouble("YIELD");
                long btQb = rs.getLong("QUANTITY_BID_ACCEPTED");
                String btSc = rs.getString("SECURITIES_CODE");
                
//                if (Double.parseDouble(awAi) - FunctionCalc.roundDown(Double.parseDouble(awAi), 0) == 0.0D)
//				awAi = awAi.concat(".00"); 
//				if (Double.parseDouble(awPcv) - FunctionCalc.roundDown(Double.parseDouble(awPcv), 0) == 0.0D)
//				awPcv = awPcv.concat(".00"); 
				if (btCai == awAi) comStrAi = "AI Identic"; 
				if (btCpcv == awPcv) comStrCv = "CV Identic"; 
				ResultJoin rj = new ResultJoin(btSn, awAi, awPcv, btCai, btCpcv, comStrAi, comStrCv, btY, btQb, btSc);
				aList.add(rj);
            }
            
            stmt.close();
            rs.close();
            db.closeConnection();
            
        }
        catch(Exception ex){
            throw ex;
        }
        finally{
            try { if (rs != null) rs.close(); } catch (Exception e){};
            try { if (stmt != null) stmt.close(); } catch (Exception e){};
            try { if (db.getConnection() != null) db.closeConnection(); } catch (Exception e){};
        }
        
    return aList;
    }
    
    public static BigDecimal getWASBNByAW(String ac, String sessId, String pac) throws Exception{
        
        DBSQLFactory db = new DBSQLFactory();
        Statement stmt = null;
        ResultSet rs = null;
        BigDecimal res;
        
        System.out.println("-----> getWASBNByAW");
        double nominalPerUnit = FunctionCalc.round(Double.parseDouble("1000000"), 2);
        
        ParameterCoupon pc = new ParameterCoupon(ac);
        if (pc.faceValue != null)
            nominalPerUnit = FunctionCalc.round((double) pc.faceValue,2);
            
        
        try {
            System.out.println("Connecting to: " + db.getConnection().getMetaData().getURL());
            
            stmt = db.getConnection().createStatement();
            rs = stmt.executeQuery("SELECT * FROM AUCTION_WINNER_" + sessId + " WHERE YIELD > 0.0 AND CAL_PROCEED_CASH_VALUE <> 0");
            
            System.out.println("SQL: " + "SELECT * FROM AUCTION_WINNER_" + sessId + " WHERE YIELD > 0.0 AND CAL_PROCEED_CASH_VALUE <> 0");
         
            int rowCount = 0;
            double anw = 0.00;
            double anwxy = 0.00;;
            
            if (!rs.isBeforeFirst()) {    
                System.out.println("No data found or cursor is not at the beginning.");
            }

            while(rs.next()){
                double sp = rs.getLong("QUANTITY_BID_ACCEPTED") * nominalPerUnit;
                double stp = sp * FunctionCalc.round(rs.getBigDecimal("YIELD"), 5);
                System.out.println("qb: "+ rs.getLong("QUANTITY_BID"));
                System.out.println("y: "+ FunctionCalc.round(rs.getBigDecimal("YIELD"), 5));
                System.out.println("sp: " + sp);
                System.out.println("stp: " + stp);
                anw += sp;
                anwxy += stp;
                
                rowCount++;
            }
            System.out.println("Total result: "+ rowCount);
            

            System.out.println("anw: "+anw);
            System.out.println("anwxy: "+anwxy);
            
            double dp = anwxy/anw;
            System.out.println("dp: "+dp);
            
            if(!pac.equals("") || Double.isNaN(dp)){
            	System.out.println("Getting WA From DB, PAC: "+pac);
            	res = getGsoPac(pac);
            }
            else{
            	System.out.println("Getting WA From Calculation");
                res = BigDecimal.valueOf(dp);
                
                if(!GsoParentAuction.isGsoParentAuctionExist(ac)){
                	insertGsoParent(db, ac, FunctionCalc.round(res, 5));
                }
                
            }
            
            stmt.close();
            rs.close();
            db.closeConnection();
            
            System.out.println("-----> End Of getWASBNByAW");
            
        }
        catch(Exception ex){
        	
            throw ex;
        }
        finally{
            try { if (rs != null) rs.close(); } catch (Exception e){};
            try { if (stmt != null) stmt.close(); } catch (Exception e){};
            try { if (db.getConnection() != null) db.closeConnection(); } catch (Exception e){};
        }
        
        System.out.println("WASBN: "+res);
        
        return res;
    }
    
    public static BigDecimal getGsoPac(String pac) throws Exception{
    	BigDecimal res = BigDecimal.ZERO;
		DBSQLFactory db = new DBSQLFactory();
		ResultSet rs = null;
		PreparedStatement ps = null;
		try{
            db = new DBSQLFactory();

            String sql = "SELECT * FROM GSO_PARENT_AUCTION_CODE WHERE PARENT_AUCTION_CODE = ?";
            System.out.println("SQL Getting WA: "+sql);
            ps = db.getConnection().prepareStatement(sql);
            ps.setString(1, pac);
            rs = ps.executeQuery();
            
            while(rs.next()){
            	res = rs.getBigDecimal("WA_YIELD");
            }
            
            ps.close();
            rs.close();
            db.closeConnection();
        }
        catch(Exception ex){
        	res = BigDecimal.ZERO;
        }
        finally{
            try { if (rs != null) rs.close(); } catch (Exception e){};
            try { if (ps != null) ps.close(); } catch (Exception e){};
            try { if (db.getConnection() != null) db.closeConnection(); } catch (Exception e){};
        }
        return res;
    }
    
    public static void insertGsoParent(DBSQLFactory db, String pac, double way) throws Exception{
        
        PreparedStatement ps = null;
        
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = new Date();
        
        String sql = "INSERT INTO GSO_PARENT_AUCTION_CODE (PARENT_AUCTION_CODE, WA_YIELD, "
               + "TIME_INSERTED) VALUES ("
               + "?,"
               + "?,"
               + "?"
               + ")";
        ps = db.getConnection().prepareStatement(sql);
        ps.setString(1, pac);
        ps.setDouble(2, way);
        ps.setString(3, dateFormat.format(date));
        ps.executeUpdate();
        ps.close();
    }
    
}
