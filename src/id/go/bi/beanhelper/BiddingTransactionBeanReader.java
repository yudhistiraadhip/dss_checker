package id.go.bi.beanhelper;

//import java.io.File;
//import java.io.InputStream;
//import java.sql.ResultSet;
//import java.sql.Statement;
//
//import org.beanio.BeanReader;
//import org.beanio.StreamFactory;
//
//import id.go.bi.dbhelper.DBQueryHelper;
//import id.go.bi.dbhelper.DBSQLFactory;
//import id.go.bi.model.BiddingTransaction;

public class BiddingTransactionBeanReader {

/*	
public void readAndCalc(String fileName, String sessId) throws Exception{
        
        DBSQLFactory db = null;
        
        try{
            StreamFactory factory = StreamFactory.newInstance();
        // load the mapping file
        InputStream is = this.getClass().getResourceAsStream("BeanConfig.xml");
        factory.load(is);
        
        // use a StreamFactory to create a BeanReader
        BeanReader in = factory.createReader("biddingTransactionFile", new File(fileName));
        BiddingTransaction bt;
        db = new DBSQLFactory();
        db.getConnection().setAutoCommit(false);
        
        while ((bt = (BiddingTransaction) in.read()) != null) {
            // process the BT
            if(bt.yield.equals("0") || bt.yield.equals("0.00") || bt.yield.equals("0.00000") ){
                bt.calAccruedInterest = "0.00";
                bt.calProceedCashValue = "0.00";
            }
            else{
                bt.calculateAICV();
            }
            
            bt.saveToDb(db, sessId);
        }
        
        
        db.getConnection().commit();
        String waSbn = DBQueryHelper.getWASBN(sessId);
        BiddingTransaction.updateWaDb(db, waSbn, sessId);
        db.getConnection().commit();
        
        //recalculate db 
        Statement stmt = null;
        
        stmt = db.getConnection().createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM BIDDING_TRANSACTION"+"_"+sessId+" WHERE CAL_ACCRUED_INTEREST = '0.00'");
        
        while ( rs.next() ) {
            BiddingTransaction btNew = new BiddingTransaction();
            btNew.sequenceNumber = rs.getString("SEQUENCE_NUMBER");
            btNew.securitiesCode = rs.getString("SECURITIES_CODE");
            btNew.quantityBid = rs.getString("QUANTITY_BID");
            btNew.yield = waSbn;
            
            btNew.calculateAICV();
            btNew.updateAICV(db, sessId);
            
        }
         db.getConnection().commit();
            
        rs.close();
        stmt.close();
        
        
        in.close();
        }catch(Exception ex){
            db.getConnection().rollback();
            throw ex;
        }finally{
            db.closeConnection();
        }
        
        
    }

*/
}
