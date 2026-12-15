package id.go.bi.dbhelper;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class DBSQLFactory {
	
	private Connection connection;
	
	public DBSQLFactory() throws SQLException{
		try{
			Context ctx = new InitialContext();
			DataSource ds = (DataSource)ctx.lookup("java:comp/env/jdbc/dsscheckeroracle");
			connection = ds.getConnection();
		}
		catch (NamingException ex){
			connection = null;
		}
		
	}
	
	public Connection getConnection() {
        return connection;
    }
    
    public void closeConnection() throws SQLException{
        connection.close();
    }
    
    
    public void initializeDb(String sessId) throws SQLException{
        
        if(this.connection != null){
            Statement stmt = null;
            
//            stmt = this.connection.createStatement();
//            try{
//            	stmt.executeUpdate("DROP TABLE BIDDING_TRANSACTION"+"_"+sessId);
//            } catch(Exception e){
//            	System.out.println("Exception when dropping BIDDING_TRANSACTION_"+sessId+" not exitting");
//            }
//            stmt = null;
            
            stmt = this.connection.createStatement();
            try{
            	stmt.executeUpdate("DROP TABLE AUCTION_WINNER"+"_"+sessId);
            } catch(Exception e){
            	System.out.println("Exception when dropping AUCTION_WINNER"+sessId+" not exists");
            }
            
            stmt = null;
            stmt = this.connection.createStatement();
            String sql = "CREATE TABLE AUCTION_WINNER_" + sessId + " (" +
	                     "SEQUENCE_NUMBER        VARCHAR2(20) PRIMARY KEY NOT NULL, " +
	                     "SECURITIES_CODE        VARCHAR2(20), " +
	                     "YIELD                  NUMBER(10,4), " +
	                     "QUANTITY_BID           NUMBER(15), " +
	                     "DATE_TIME              TIMESTAMP, " +
	                     "SUBMITTER              VARCHAR2(40), " +
	                     "PAYMENT_AGENT          VARCHAR2(40), " +
	                     "CUSTOMER_NAME          VARCHAR2(70), " +
	                     "BIDDER                 VARCHAR2(30), " +
	                     "INVESTOR_TYPE          VARCHAR2(4), " +
	                     "CUSTODY_CODE           VARCHAR2(4), " +
	                     "QUANTITY_BID_ACCEPTED  NUMBER(15), " +
	                     "PROCEED_CASH_VALUE     NUMBER(18,2), " +
	                     "CAL_PROCEED_CASH_VALUE NUMBER(18,2), " +
	                     "CAL_ACCRUED_INTEREST   NUMBER(18,2), " +
	                     "ACCRUED_INTEREST       NUMBER(18,2), " +
	                     "UPDATED                VARCHAR2(2)" +
	                     ")";
            try{
            	stmt.executeUpdate(sql);
            } catch(Exception e){
            	System.out.println("Exception when create table AUCTION_WINNER_" + sessId + " already exists");
            }
            stmt.close();
            
//            stmt = null;
//            stmt = this.connection.createStatement();
//            sql = "CREATE TABLE PARAMETER (" +
//                  "AUCTION_CODE      VARCHAR2(100), " +
//                  "ISSUE_CODE        VARCHAR2(100), " +
//                  "SETTLE_DATE       DATE, " +
//                  "MATURITY_DATE     DATE, " +
//                  "PREV_COUPON_DATE  DATE, " +
//                  "NEXT_COUPON_DATE  DATE, " +
//                  "NOMINAL_PER_UNIT  NUMBER(18,2), " +
//                  "COUPON_RANGE      NUMBER(10,4), " +
//                  "PROCEED_DATE      DATE, " +
//                  "SEC_TYPE          VARCHAR2(20), " +
//                  "RATE              NUMBER(10,4)" +
//                  ")";
//            
//            try{
//            	stmt.executeUpdate(sql);
//            } catch(Exception e){
//            	System.out.println("Exception when create table PARAMETER already exists");
//            }
//            stmt.close();
            
//            stmt = null;
//            stmt = this.connection.createStatement();
//            sql = "CREATE TABLE PARAMETER_DB (" +
//                   "IP           VARCHAR2(45), " +
//                   "PORT         NUMBER(5), " +
//                   "SERVICE_NAME VARCHAR2(100), " +
//                   "USER_ID      VARCHAR2(50), " +
//                   "PASS         VARCHAR2(256)" +
//                   ")";
//            try{
//            	stmt.executeUpdate(sql);
//            }catch(Exception e){
//            	System.out.println("Exception when create table PARAMETER_DB already exists");
//            }
//            stmt.close();
            
        }
    }
    
}
