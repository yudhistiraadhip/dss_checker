package id.go.bi.helper;

import id.go.bi.model.AuctionWinner;
import id.go.bi.model.ParameterCoupon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FunctionCalcClass {
	private static final Logger log = LoggerFactory.getLogger(FunctionCalcClass.class);
    
	public static double getGovPrice(ParameterCoupon pc, AuctionWinner bt){
		double res = 0;
        
        System.out.println("-----> getGovPrice");
        log.debug("Calculating Government Price For: "+ pc.secType);
        
        if (pc.secType.contains("FR") || pc.secType.contains("PBS")) {
        	log.debug("Calculating FR");
            System.out.println("Calculating FR");
            if (pc.currencyCode.equalsIgnoreCase("IDR")) {
            	res = FunctionCalc.govPriceRounding(FunctionCalc2.pricePerUnitFR(pc, FunctionCalc.round(bt.yield, 5)));
            } else if (pc.currencyCode.equalsIgnoreCase("USD")) {
            	res = FunctionCalc.govPriceRoundingUSD(FunctionCalc2.pricePerUnitFR(pc, FunctionCalc.round(bt.yield, 5)));
            }
          } else if (pc.secType.contains("ORI")) {
        	  log.debug("Calculating ORI");
        	  System.out.println("Calculating ORI");
        	  res = FunctionCalc.govPriceRounding(FunctionCalc2.pricePerUnitORI(pc, FunctionCalc.round(bt.yield, 5)));
          } else if (pc.secType.contains("VR")) {
        	  log.debug("Calculating VR");
        	  System.out.println("Calculating VR");
        	  if (pc.currencyCode.equalsIgnoreCase("IDR")) {
        		  res = FunctionCalc.govPriceRounding(FunctionCalc2.pricePerUnitVR(pc, FunctionCalc.round(bt.yield, 5)));
        	  } else if (pc.currencyCode.equalsIgnoreCase("USD")) {
        		  res = FunctionCalc.govPriceRoundingUSD(FunctionCalc2.pricePerUnitVR(pc, FunctionCalc.round(bt.yield, 5)));
        	  } 
          } else if (pc.secType.contains("SPN")) {
        	  log.debug("Calculating SPN");
        	  System.out.println("Calculating SPN");
        	  if (pc.currencyCode.equalsIgnoreCase("IDR")) {
        		  res = FunctionCalc.govPriceRounding(FunctionCalc2.pricePerUnitSPN(pc, FunctionCalc.round(bt.yield, 5)));
        	  } else if (pc.currencyCode.equalsIgnoreCase("USD")) {
        		  res = FunctionCalc.govPriceRoundingUSD(FunctionCalc2.pricePerUnitSPN(pc, FunctionCalc.round(bt.yield, 5)));
        	  } 
          } else if (pc.secType.contains("ZC")) {
        	  log.debug("Calculating ZC");
        	  System.out.println("Calculating ZC");
        	  if (pc.currencyCode.equalsIgnoreCase("IDR")) {
        		  res = FunctionCalc.govPriceRounding(FunctionCalc2.pricePerUnitZC(pc, FunctionCalc.round(bt.yield, 5)));
        	  } else if (pc.currencyCode.equalsIgnoreCase("USD")) {
        		  res = FunctionCalc.govPriceRoundingUSD(FunctionCalc2.pricePerUnitZC(pc, FunctionCalc.round(bt.yield, 5)));
        	  } 
          } 
        log.debug("Calculation Unit: " + res);
        System.out.println("Calculation Unit: " + res);
        res *= FunctionCalc.round(bt.quantityBidAccepted, 2);
		log.debug("Calculation Total Unit: " + res);
		System.out.println("Calculation Total Unit DY: " + String.format("%.8f", new Object[] { Double.valueOf(res) }));
		
		double res2 = FunctionCalc.round(getGovAIRoundEnhance(pc, bt), 2);
		log.debug("Calculation Total 2: " + res2);
		System.out.println("Calculation Total 2 DY: " + String.format("%.8f", new Object[] { Double.valueOf(res2) }));
		
		double resLast = res + res2;
		log.debug("Calculation Total Last: " + resLast);
		System.out.println("Calculation Total Last DY: " + String.format("%.8f", new Object[] { Double.valueOf(resLast) }));
		System.out.println("-----> End Of getGovPrice");
		
		return resLast;
    }
    
    public static double getGovAI(ParameterCoupon pc, AuctionWinner bt){
        double res = 0;
        if(pc.secType.contains("FR") || pc.secType.contains("PBS") || pc.secType.contains("VR")){
            //res = FunctionCalc.round(FunctionCalc.getF3(Long.parseLong(pc.nominalPerUnit),FunctionCalc.round(bt.yield, 5), pc.maturityDate, pc.settleDate, pc.couponRange, FunctionCalc.round(Double.parseDouble(pc.rate), 3)),0);
        	res = FunctionCalc.round(FunctionCalc2.getF3(pc, FunctionCalc.round(bt.yield, 5)),0);
        	res = res * FunctionCalc.round(bt.quantityBidAccepted,2);
        }
        else{
            res = 0.00;
        }
        
        System.out.println("Res double: "+res);
        
        return res;
    }
    
    public static double getGovAIRoundEnhance(ParameterCoupon pc, AuctionWinner bt){
        double res = 0;
        
        System.out.println("-----> getGovAIRoundEnhance");
        
    	if (pc.secType.contains("FR") || pc.secType.contains("PBS") || pc.secType.contains("VR")) {
			if (pc.currencyCode.equalsIgnoreCase("IDR")) {
				res = FunctionCalc.govPriceRounding(FunctionCalc2.getF3AI(pc, FunctionCalc.round(bt.yield, 5)));
			} else if (pc.currencyCode.equalsIgnoreCase("USD")) {
				res = FunctionCalc.govPriceRoundingUSD(FunctionCalc2.getF3AI(pc, FunctionCalc.round(bt.yield, 5)));
			} 
			
			res *= FunctionCalc.round(bt.quantityBidAccepted, 2);
			
    	} else {
    		res = 0.00;
    	} 
    	
    	
    	System.out.println("-----> PC in getGovAIRoundEnhance:" + pc);
    	System.out.println("-----> BT in getGovAIRoundEnhance:" + bt);
        
        System.out.println("Res double: "+ res);
        System.out.println("-----> End Of getGovAIRoundEnhance");
        
        return res;
    }

}
