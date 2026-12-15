package id.go.bi.beanhelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.Statement;

import id.go.bi.dbhelper.DBQueryHelper;
import id.go.bi.dbhelper.DBSQLFactory;
import id.go.bi.helper.FunctionCalc;
import id.go.bi.model.AuctionWinner;
import id.go.bi.model.ParameterCoupon;

import com.univocity.parsers.csv.CsvRoutines;
import com.univocity.parsers.csv.CsvParserSettings;

public class AuctionWinnerBeanReader {
	private static CsvRoutines routines;
	
	public AuctionWinnerBeanReader() {
        CsvParserSettings settings = new CsvParserSettings();
		settings.setIgnoreLeadingWhitespaces(true);
        settings.setIgnoreTrailingWhitespaces(true);
        routines = new CsvRoutines(settings);
	}
	
	
	public void read2(String fileName, String sessId) throws Exception{
	    DBSQLFactory db = null;
	    
	    try (InputStreamReader reader = new InputStreamReader(new FileInputStream(new File(fileName)), StandardCharsets.UTF_8)) {
	        for (AuctionWinner aw : routines.iterate(AuctionWinner.class, reader)) {
	        	aw.saveToDb(db, sessId);
	        }
	        
	        db = new DBSQLFactory();
	        db.getConnection().setAutoCommit(false);
	        db.getConnection().commit();
	        db.closeConnection();
	    }catch(Exception ex){
	        db.getConnection().rollback();
	        throw ex;
	    }
	    finally{
	    	try { if (db.getConnection() != null) db.closeConnection(); } catch (Exception e){};
	    }
	}
    
    public void readAndCalc(File file, String sessId, String auctionCode, String parentAuctionCode, ParameterCoupon pc) throws Exception {
        DBSQLFactory db = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try{
        	System.out.println("-----> ReadAndCalc");
      
	        db = new DBSQLFactory();
	        db.getConnection().setAutoCommit(false);
	        int i = 1;
	        
	        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
		        for (AuctionWinner aw : routines.iterate(AuctionWinner.class, reader)) {
		        	System.out.println("-----> ReadAndCalc Iterate No-" + i);
		        	System.out.println(aw.toString());
		        	
		        	if (aw.yield.compareTo(BigDecimal.ZERO) <= 0){
		                aw.calAccruedInterest = 0.00;
		                aw.calProceedCashValue = 0.00;
		            } else {
		            	aw.calculateAICV(pc);
		            }
		        	
		        	i++;
		        	
		        	aw.saveToDb(db, sessId);
		        }
	        }
        
	        db.getConnection().commit();
	        
	        BigDecimal waSbn = DBQueryHelper.getWASBNByAW(auctionCode, sessId, parentAuctionCode);
	        System.out.println("-----> updateWaDb");
	        
	        AuctionWinner.updateWaDb(db, FunctionCalc.round(waSbn, 5), sessId);
	        db.getConnection().commit();
	        
	        String couponType = pc.secType;
	        
	        if (couponType != null) {
	        	if(couponType.contains("FR") || couponType.contains("PBS")){
		            //recalculate db 
		        	System.out.println("-----> Recalculate FR, PBS");
		
		            stmt = db.getConnection().createStatement();
		            rs = stmt.executeQuery("SELECT * FROM AUCTION_WINNER_" + sessId + " WHERE CAL_ACCRUED_INTEREST = 0 AND QUANTITY_BID_ACCEPTED <> 0");
		
		            while ( rs.next() ) {
		            	System.out.println("Aw Proceed updateAICV: " + rs.getString("SEQUENCE_NUMBER"));
		                AuctionWinner awNew = new AuctionWinner();
		                awNew.sequenceNumber = rs.getString("SEQUENCE_NUMBER");
		                awNew.securitiesCode = rs.getString("SECURITIES_CODE");
		                awNew.quantityBid = rs.getLong("QUANTITY_BID");
		                awNew.quantityBidAccepted = rs.getLong("QUANTITY_BID_ACCEPTED");
		                awNew.yield = rs.getBigDecimal("YIELD");
		                
		                awNew.calculateAICV(pc);
		                awNew.updateAICV(db, sessId);
		                
		            }
		            
		            db.getConnection().commit();
		            
		            rs.close();
		            stmt.close();
		        }
		        
		        if(couponType.contains("VR") || couponType.contains("ZC")){
		            //recalculate db 
		        	System.out.println("-----> Recalculate VR, ZC");
		            stmt = null;
		
		            stmt = db.getConnection().createStatement();
		            rs = stmt.executeQuery("SELECT * FROM AUCTION_WINNER"+"_"+sessId+" WHERE UPDATED = '1'");
		
		            while ( rs.next() ) {
		            	System.out.println("Aw Proceed updateAICV: " + rs.getString("SEQUENCE_NUMBER"));
		                AuctionWinner awNew = new AuctionWinner();
		                awNew.sequenceNumber = rs.getString("SEQUENCE_NUMBER");
		                awNew.securitiesCode = rs.getString("SECURITIES_CODE");
		                awNew.quantityBid = rs.getLong("QUANTITY_BID");
		                awNew.quantityBidAccepted = rs.getLong("QUANTITY_BID_ACCEPTED");
		                awNew.yield = waSbn;
		
		                awNew.calculateAICV(pc);
		                awNew.updateAICV(db, sessId);
		            }
		            
		            db.getConnection().commit();
		            
		            rs.close();
		            stmt.close();
		        }
		        
		        if(couponType.contains("SPN")){
		            //recalculate db 
		        	System.out.println("-----> Recalculate SPN");
		            stmt = null;
		
		            stmt = db.getConnection().createStatement();
		            //Different in CAL_PROCEED_CASH_VALUE dan CAL_ACCRUED_INTEREST with above FR or PBS
		            rs = stmt.executeQuery("SELECT * FROM AUCTION_WINNER"+"_"+sessId+" WHERE CAL_PROCEED_CASH_VALUE = '0.00' AND QUANTITY_BID_ACCEPTED <> '0'");
		
		            while ( rs.next() ) {
		                AuctionWinner awNew = new AuctionWinner();
		                awNew.sequenceNumber = rs.getString("SEQUENCE_NUMBER");
		                awNew.securitiesCode = rs.getString("SECURITIES_CODE");
		                awNew.quantityBid = rs.getLong("QUANTITY_BID");
		                awNew.quantityBidAccepted = rs.getLong("QUANTITY_BID_ACCEPTED");
		                awNew.yield = waSbn;
		
		                awNew.calculateAICV(pc);
		                awNew.updateAICVSPN(db, sessId);
		            }
		            
		            db.getConnection().commit();
		            
		            rs.close();
		            stmt.close();
		        }
	        }
        
	        db.closeConnection();
	        System.out.println("-----> End of ReadAndCalc");
        
        } catch(Exception ex){
        	if(db != null)
            	db.getConnection().rollback();
            ex.printStackTrace();
            throw ex;
        } finally{
        	try { if (rs != null) rs.close(); } catch (Exception e){};
            try { if (stmt != null) stmt.close(); } catch (Exception e){};
        	try { if (db.getConnection() != null) db.closeConnection(); } catch (Exception e){};
        }
    }   
}
