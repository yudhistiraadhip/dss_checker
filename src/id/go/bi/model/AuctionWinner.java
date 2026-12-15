package id.go.bi.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import com.univocity.parsers.annotations.NullString;
import com.univocity.parsers.annotations.*;

import id.go.bi.dbhelper.DBSQLFactory;
import id.go.bi.helper.FunctionCalcClass;
import id.go.bi.helper.CsvDateTimeConverter;
import id.go.bi.helper.DSSException;
import id.go.bi.helper.FunctionCalc;

public class AuctionWinner {
	@Parsed(index = 0)
	public String sequenceNumber;
	
	@Parsed(index = 1)
	@Trim
	@NullString(nulls = {"", "NA", "N/A", "NULL", "null"})
    public String securitiesCode;
	
	@Parsed(index = 2, defaultNullRead = "0.00")
    public BigDecimal yield;
	
	@Parsed(index = 3, defaultNullRead = "0")
    public Long quantityBid;
	
	@Parsed(index = 4)
	@Convert(conversionClass = CsvDateTimeConverter.class)
    public LocalDateTime dateTime;
	
	@Parsed(index = 5)
	@NullString(nulls = {"", "NA", "N/A", "NULL", "null"})
    public String submitter;
	
	@Parsed(index = 6)
	@NullString(nulls = {"", "NA", "N/A", "NULL", "null"})
    public String paymentAgent;
	
	@Parsed(index = 7)
	@NullString(nulls = {"", "NA", "N/A", "NULL", "null"})
    public String customerName;
	
	@Parsed(index = 8)
	@NullString(nulls = {"", "NA", "N/A", "NULL", "null"})
    public String bidder;
	
	@Parsed(index = 9)
	@NullString(nulls = {"", "NA", "N/A", "NULL", "null"})
    public String investorType;
	
	@Parsed(index = 10)
	@NullString(nulls = {"", "NA", "N/A", "NULL", "null"})
    public String custodyCode;
	
	@Parsed(index = 11, defaultNullRead = "0")
    public Long quantityBidAccepted;
	
	@Parsed(index = 12, defaultNullRead = "0")
    public Long proceedCashValue;
	
	@Parsed(index = 13, defaultNullRead = "0")
    public Long accruedInterest;
	
    public Double calProceedCashValue = 0.00;
    public Double calAccruedInterest = 0.00;
    
    public void calculateAICV(ParameterCoupon pc) throws DSSException {
        if (!pc.issueCode.equalsIgnoreCase(this.securitiesCode)) {
        	System.out.println("PC:" + pc.issueCode + " AW Securities Code: " + this.securitiesCode);
        	throw new DSSException("Auction Code dan Seri Surat Berhaga tidak cocok (" + this.securitiesCode + ")");
        }
        
        System.out.println("-----> calculateAICV");
        System.out.println(pc);
        System.out.println("--QBA: "+ this.quantityBidAccepted);
        
        if(pc.secType.contains("ZC")){
        	pc.couponRange = 2;
        }
        
        this.calAccruedInterest = FunctionCalc.round(FunctionCalcClass.getGovAIRoundEnhance(pc, this), 2);
        this.calProceedCashValue = FunctionCalc.round(FunctionCalcClass.getGovPrice(pc, this), 2) ;
        
        System.out.println("-----> End Of calculateAICV");
    }
    
    public void saveToDb(DBSQLFactory db, String sessId) throws Exception {
    	
    	
        String sql = "INSERT INTO AUCTION_WINNER_" + sessId + " (" +
                "SEQUENCE_NUMBER, SECURITIES_CODE, YIELD, QUANTITY_BID, DATE_TIME, " +
                "SUBMITTER, PAYMENT_AGENT, CUSTOMER_NAME, BIDDER, INVESTOR_TYPE, " +
                "CUSTODY_CODE, QUANTITY_BID_ACCEPTED, PROCEED_CASH_VALUE, CAL_PROCEED_CASH_VALUE, " +
                "CAL_ACCRUED_INTEREST, ACCRUED_INTEREST) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    	
        PreparedStatement ps = db.getConnection().prepareStatement(sql);

        try {
	        ps.setString(1, this.sequenceNumber);
	        ps.setString(2, this.securitiesCode);
	        ps.setBigDecimal(3, this.yield);
	        ps.setLong(4, this.quantityBid);
	        ps.setTimestamp(5, Timestamp.valueOf(this.dateTime));
	        ps.setString(6, this.submitter);
	        ps.setString(7, this.paymentAgent);
	        ps.setString(8, this.customerName);
	        ps.setString(9, this.bidder);
	        ps.setString(10, this.investorType);
	        ps.setString(11, this.custodyCode);
	        ps.setLong(12, this.quantityBidAccepted);
	        ps.setLong(13, this.proceedCashValue);
	        ps.setDouble(14, this.calProceedCashValue);
	        ps.setDouble(15, this.calAccruedInterest);
	        ps.setLong(16, this.accruedInterest);
        } catch (Exception e) {
        	e.printStackTrace();
        }
        
        ps.executeUpdate();
        ps.close();
    }
    
    public static void updateWaDb(DBSQLFactory db, double str, String sessId) throws Exception{
        String sql = "UPDATE AUCTION_WINNER_" + sessId + " SET YIELD = ?, UPDATED = '1' WHERE YIELD = 0";
    	PreparedStatement ps = db.getConnection().prepareStatement(sql);
    	ps.setDouble(1, str);
    	ps.executeUpdate();
    	ps.close();
    }
    
    public void updateAICV(DBSQLFactory db, String sessId) throws Exception{
        String sql = "UPDATE AUCTION_WINNER_" + sessId + " " +
                "SET YIELD = ?, " +
                "CAL_PROCEED_CASH_VALUE = ?, " +
                "CAL_ACCRUED_INTEREST = ? " +
                "WHERE SEQUENCE_NUMBER = ?";
        
        PreparedStatement ps = db.getConnection().prepareStatement(sql);
        
        ps.setBigDecimal(1, this.yield);
        ps.setDouble(2, this.calProceedCashValue);
        ps.setDouble(3, this.calAccruedInterest);
        ps.setString(4, this.sequenceNumber);
        ps.executeUpdate();
        ps.close();
    }
    
    public void updateAICVSPN(DBSQLFactory db, String sessId) throws Exception{
    	Statement stmt = null;
        stmt = db.getConnection().createStatement();
        String sql = "UPDATE AUCTION_WINNER_" + sessId + 
        		" SET YIELD = ?, " + 
        		"CAL_PROCEED_CASH_VALUE = ?, " +
        		"CAL_ACCRUED_INTEREST = ? " + 
        		"WHERE SEQUENCE_NUMBER = ?";
        PreparedStatement ps = db.getConnection().prepareStatement(sql);
        
        ps.setBigDecimal(1, this.yield);
        ps.setDouble(2, this.calProceedCashValue);
        ps.setDouble(3, this.calAccruedInterest);
        ps.setString(4, this.sequenceNumber);
        stmt.executeUpdate(sql);
        stmt.close();
    }
    
    @Override
    public String toString() {
        return "AuctionWinner" +
                "sequenceNumber='" + sequenceNumber + '\'' +
                ", securitiesCode='" + securitiesCode + '\'' +
                ", yield='" + yield + '\'' +
                ", quantityBid='" + quantityBid + '\'' +
                ", dateTime='" + dateTime + '\'' +
                ", submitter='" + submitter + '\'' +
                ", paymentAgent='" + paymentAgent + '\'' +
                ", customerName='" + customerName + '\'' +
                ", bidder='" + bidder + '\'' +
                ", investorType='" + investorType + '\'' +
                ", custodyCode='" + custodyCode + '\'' +
                ", quantityBidAccepted='" + quantityBidAccepted + '\'' +
                ", proceedCashValue='" + proceedCashValue + '\'' +
                ", accruedInterest='" + accruedInterest + '\'' +
                ", calProceedCashValue='" + calProceedCashValue + '\'' +
                ", calAccruedInterest='" + calAccruedInterest + '\'' +
                '}';
    }
}
