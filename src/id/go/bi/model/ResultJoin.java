package id.go.bi.model;

import com.univocity.parsers.annotations.Parsed;

public class ResultJoin {
	@Parsed(field = "SEQUENCE_NUMBER")
	public String sequenceNumber;

	@Parsed(field = "ACCRUED_INTEREST")
    public long accruedInterest;
	
	@Parsed(field = "CASH_VALUE")
    public long cashValue;
	
	@Parsed(field = "CAL_ACCRUED_INTEREST")
    public long calAccruedInterest;
	
	@Parsed(field = "CAL_CASH_VALUE")
    public long calCashValue;
	
	@Parsed(field = "COMPARISON_AI")
    public String comparisonAI;
	
	@Parsed(field = "COMPARISON_CV")
    public String comparisonCV;
	
	@Parsed(field = "YIELD")
    public double yield;
	
	@Parsed(field = "QUANTITY_BID")
    public long quantityBid;
	
	@Parsed(field = "SECURITIES_CODE")
    public String securitiesCode;
    
    public ResultJoin(String sn, long ai, long cv, long cai, long ccv, String cai2, String ccv2, double y, long qb, String sc){
        this.sequenceNumber = sn;
        this.accruedInterest = ai;
        this.cashValue = cv;
        this.calAccruedInterest = cai;
        this.calCashValue = ccv;
        this.comparisonAI = cai2;
        this.comparisonCV = ccv2;
        this.yield = y;
        this.quantityBid = qb;
        this.securitiesCode = sc;
    }
}
