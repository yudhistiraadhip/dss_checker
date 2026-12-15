package id.go.bi.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.Optional;

//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;

import id.go.bi.dbhelper.DBSQLFactory;
import id.go.bi.helper.DSSException;
import id.go.bi.helper.DateTimeFormatterHelper;
import id.go.bi.dbhelper.ParameterCouponDao;

public class ParameterCoupon {
//	private static final Logger log = LoggerFactory.getLogger(ParameterCoupon.class);
	public String auctionCode;
    public String issueCode;
    public LocalDate settlDate;
    public LocalDate maturityDate;
    public LocalDate prevCoupon;
    public LocalDate nextCoupon;
    public Long faceValue;
    public double rate;
    public int couponRange;
    public LocalDate proceedDate;
    public String secType;
    public String currencyCode;

    public ParameterCoupon() {}
    
    
    public ParameterCoupon(String auctionCode) throws DSSException {
        try{
        	
            ParameterCoupon result = ParameterCouponDao.getParameterCoupon(auctionCode);
            
            this.auctionCode = result.auctionCode;
            this.issueCode = result.issueCode;
            this.prevCoupon = Optional.ofNullable(result.prevCoupon).orElse(DateTimeFormatterHelper.toLD("01011900"));
            this.nextCoupon = Optional.ofNullable(result.nextCoupon).orElse(DateTimeFormatterHelper.toLD("01011900"));
            this.settlDate = Optional.ofNullable(result.settlDate).orElse(DateTimeFormatterHelper.toLD("01011900"));
            this.maturityDate = Optional.ofNullable(result.maturityDate).orElse(DateTimeFormatterHelper.toLD("01011900"));
            this.proceedDate = Optional.ofNullable(result.proceedDate).orElse(DateTimeFormatterHelper.toLD("01011900"));
            this.faceValue = Optional.ofNullable(result.faceValue).orElse(Long.valueOf(0));
            this.rate = Optional.ofNullable(result.rate).orElse(0.);
            this.couponRange = Optional.ofNullable(result.couponRange).orElse(0);
            this.secType = result.secType;
            this.currencyCode = result.currencyCode;

            System.out.println("Initiate Parameter Coupon Complete");
        
        } catch (DSSException ex) {
        	throw ex;
        } catch(Exception ex){
        	ex.printStackTrace();
        } 
    }
    
    public ParameterCoupon(String auctionCode, boolean acOnly){
    	
    	DBSQLFactory db = null;
        try{
        	db = new DBSQLFactory();
            PreparedStatement ps = null;
            
            String sql = "SELECT * FROM PARAMETER WHERE AUCTION_CODE = ?";
            ps = db.getConnection().prepareStatement(sql);
            ps.setString(1, auctionCode);
            
            ResultSet rs = ps.executeQuery();
            
            while ( rs.next() ) {
                
                this.auctionCode = rs.getString("AUCTION_CODE");
                this.issueCode = rs.getString("ISSUE_CODE");
                this.settlDate = DateTimeFormatterHelper.toLD(rs.getString("SETTLE_DATE"));
                this.maturityDate = DateTimeFormatterHelper.toLD(rs.getString("MATURITY_DATE"));
                this.prevCoupon = DateTimeFormatterHelper.toLD(rs.getString("PREV_COUPON_DATE"));
                this.nextCoupon = DateTimeFormatterHelper.toLD(rs.getString("NEXT_COUPON_DATE"));
                this.faceValue = Long.parseLong(rs.getString("NOMINAL_PER_UNIT"));
                this.couponRange = Integer.parseInt(rs.getString("COUPON_RANGE"));
                this.proceedDate = DateTimeFormatterHelper.toLD(rs.getString("PROCEED_DATE"));
                this.secType = rs.getString("SEC_TYPE");
                this.rate = Double.parseDouble(rs.getString("RATE"));
             }
            
            rs.close();
            ps.close();
            db.closeConnection();
        
        }catch(Exception ex){
        	try { if (db.getConnection() != null) db.closeConnection(); } catch (Exception e){};
        }
    }
    
//	public static boolean isParamCouponExists(String ac){
//	
//	    boolean resBool = false;
//	    
//	    DBSQLFactory2 db2 = null;
//	    ResultSet rs2 = null;
//	    PreparedStatement ps = null;
//	    
//	    try{
//	    	System.out.println("Checking if ParamCoupon is Exists");
//	        
//	        String sql = "SELECT  case when isu.payment_freq = 'ANNU' then 1 when isu.payment_freq = 'SEMI' then 2 when isu.payment_freq = 'QUTR' then 4 when isu.payment_freq = 'MNTH' then 12 else 0 end as coupon_range, tda.auction_code, tda.issue_code, tda.settl_date, isu.sec_type, isu.maturity_date, case when isu.payment_freq = 'NONE' then null else ipp.date_from end as prev_coupon, isu.face_value,  ipp.rate, case when isu.payment_freq = 'NONE' then null else ipp.date_end end as next_coupon, (SELECT MAX(proceed_date) FROM i_payment_profile ipp2 WHERE ipp2.issue_code = tda.issue_code) as proceed_date FROM auction_v tda, issues isu, i_payment_profile ipp WHERE  tda.issue_code = isu.issue_code  AND ipp.issue_code = isu.issue_code AND tda.issue_code = ipp.issue_code AND ( (isu.payment_freq != 'NONE' AND ipp.proceed_type = 'C' AND ipp.date_from <= tda.settl_date AND ipp.date_end > tda.settl_date) OR isu.payment_freq = 'NONE')";
//	        sql = String.valueOf(sql) + " AND tda.auction_code = ?";
//	        
//	        log.debug(sql);
//	        db2 = new DBSQLFactory2();
//	        ps = db2.getConnection().prepareStatement(sql);
//	        ps.setString(1, ac);
//	        rs2 = ps.executeQuery();
//	        
//	        if(rs2.next())
//	        	resBool = true;
//	       
//	        ps.close();
//	        rs2.close();
//	        db2.closeConnection();
//	    
//	    } catch(Exception ex) {
//	    	ex.printStackTrace();
//	    } finally {
//	        try { if (rs2 != null) rs2.close(); } catch (Exception e){};
//	        try { if (ps != null) ps.close(); } catch (Exception e){};
//	        try { if (db2.getConnection() != null) db2.closeConnection(); } catch (Exception e){};
//	    }
//	    return resBool;
//    }
    
    @Override
    public String toString() {
        return "ParameterCoupon [" +
                "auctionCode=" + auctionCode +
                ", issueCode=" + issueCode +
                ", settleDate=" + settlDate +
                ", maturityDate=" + maturityDate +
                ", prevCouponDate=" + prevCoupon +
                ", nextCouponDate=" + nextCoupon +
                ", nominalPerUnit=" + faceValue +
                ", rate=" + rate +
                ", couponRange=" + couponRange +
                ", lastCouponDate=" + proceedDate +
                ", couponType=" + secType +
                "]";
    }


	public void setAuctionCode(String auctionCode) {
		this.auctionCode = auctionCode;
	}


	public void setIssueCode(String issueCode) {
		this.issueCode = issueCode;
	}


	public void setSettlDate(LocalDate settlDate) {
		this.settlDate = settlDate;
	}


	public void setMaturityDate(LocalDate maturityDate) {
		this.maturityDate = maturityDate;
	}


	public void setPrevCoupon(LocalDate prevCoupon) {
		this.prevCoupon = prevCoupon;
	}


	public void setNextCoupon(LocalDate nextCoupon) {
		this.nextCoupon = nextCoupon;
	}


	public void setFaceValue(Long faceValue) {
		this.faceValue = faceValue;
	}


	public void setRate(double rate) {
		this.rate = rate;
	}


	public void setCouponRange(int couponRange) {
		this.couponRange = couponRange;
	}


	public void setProceedDate(LocalDate proceedDate) {
		this.proceedDate = proceedDate;
	}


	public void setSecType(String secType) {
		this.secType = secType;
	}


	public void setCurrencyCode(String currencyCode) {
		this.currencyCode = currencyCode;
	}
    
    
}
