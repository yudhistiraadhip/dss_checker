package id.go.bi.dbhelper;

import java.sql.Connection;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.apache.commons.dbutils.BasicRowProcessor;
import org.apache.commons.dbutils.GenerousBeanProcessor;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;

import id.go.bi.model.ParameterCoupon;


public class ParameterCouponDao {
	private static final BeanListHandler<ParameterCoupon> rowHandler = new BeanListHandler<>(ParameterCoupon.class, new BasicRowProcessor(new GenerousBeanProcessor() {
		@Override
		protected Object processColumn(ResultSet rs, int index, Class<?> propType) throws SQLException {
			// Handle LocalDate mapping from Oracle DATE / TIMESTAMP
            if (propType.equals(LocalDate.class)) {
                Date date = rs.getDate(index);
                return date != null ? date.toLocalDate() : null;
            }
            
            // Handle LocalDateTime mapping from Oracle TIMESTAMP
            if (propType.equals(LocalDateTime.class)) {
                Timestamp ts = rs.getTimestamp(index);
                return ts != null ? ts.toLocalDateTime() : null;
            }
            
            return super.processColumn(rs, index, propType);
        }
	}));
    
    public static ParameterCoupon getParameterCoupon(String auctionCode, String couponType) throws SQLException {
    	try {
    		DBSQLFactory2 db2 = new DBSQLFactory2();
    		
    		String sql = "SELECT  case when isu.payment_freq = 'ANNU' then 1 when isu.payment_freq = 'SEMI' then 2 when isu.payment_freq = 'QUTR' then 4 when isu.payment_freq = 'MNTH' then 12 else 0 end as coupon_range, tda.auction_code, tda.issue_code, tda.settl_date, isu.sec_type, isu.maturity_date, case when isu.payment_freq = 'NONE' then null else ipp.date_from end as prev_coupon, isu.face_value,  ipp.rate, case when isu.payment_freq = 'NONE' then null else ipp.date_end end as next_coupon, (SELECT MAX(proceed_date) FROM i_payment_profile ipp2 WHERE ipp2.issue_code = tda.issue_code) as proceed_date, ISU.CURRENCY_CODE FROM tr_doc_auctions tda, issues isu, i_payment_profile ipp WHERE  tda.issue_code = isu.issue_code  AND ipp.issue_code = isu.issue_code AND tda.issue_code = ipp.issue_code AND ( (isu.payment_freq != 'NONE' AND ipp.proceed_type = 'C' AND ipp.date_from <= tda.settl_date AND ipp.date_end > tda.settl_date) OR isu.payment_freq = 'NONE')";
            sql += " AND tda.auction_code = ? AND tda.issue_code = ?";
            
            System.out.println("SQL ParameterCoupon: "+sql);
            
            Connection connection = db2.getConnection();
            
            QueryRunner run = new QueryRunner();

            return run.query(connection, sql, rowHandler, auctionCode, couponType).getFirst();
    	} catch (Exception e) {
    		throw e;
    	}
    }
    
    public static ParameterCoupon getParameterCoupon(String auctionCode) throws SQLException {
    	try {
    		DBSQLFactory2 db2 = new DBSQLFactory2();
    		
    		String sql = "SELECT  case when isu.payment_freq = 'ANNU' then 1 when isu.payment_freq = 'SEMI' then 2 when isu.payment_freq = 'QUTR' then 4 when isu.payment_freq = 'MNTH' then 12 else 0 end as coupon_range, tda.auction_code, tda.issue_code, tda.settl_date, isu.sec_type, isu.maturity_date, case when isu.payment_freq = 'NONE' then null else ipp.date_from end as prev_coupon, isu.face_value,  ipp.rate, case when isu.payment_freq = 'NONE' then null else ipp.date_end end as next_coupon, (SELECT MAX(proceed_date) FROM i_payment_profile ipp2 WHERE ipp2.issue_code = tda.issue_code) as proceed_date, ISU.CURRENCY_CODE FROM tr_doc_auctions tda, issues isu, i_payment_profile ipp WHERE  tda.issue_code = isu.issue_code  AND ipp.issue_code = isu.issue_code AND tda.issue_code = ipp.issue_code AND ( (isu.payment_freq != 'NONE' AND ipp.proceed_type = 'C' AND ipp.date_from <= tda.settl_date AND ipp.date_end > tda.settl_date) OR isu.payment_freq = 'NONE')";
            sql += " AND tda.auction_code = ?";
            
            System.out.println("SQL ParameterCoupon: "+sql);
            
            Connection connection = db2.getConnection();
            
            QueryRunner run = new QueryRunner();

            return run.query(connection, sql, rowHandler, auctionCode).getFirst();
    	} catch (Exception e) {
    		throw e;
    	}
    }
    
    
}
