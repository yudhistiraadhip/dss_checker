package id.go.bi.helper;

import java.math.BigDecimal;
import java.math.RoundingMode;

import id.go.bi.model.ParameterCoupon;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.temporal.ChronoUnit;
import java.time.LocalDate;

public class FunctionCalc2 {
	private static final Logger log = LoggerFactory.getLogger(FunctionCalc2.class);
    
    public static int getCouponRemaining(ParameterCoupon pc){
        int i = 0;
        
        LocalDate mddt = pc.maturityDate;
        LocalDate sddt = pc.settlDate;
        
        while(mddt.isAfter(sddt)){
            i = i+1;
            mddt = mddt.minusMonths(12 / pc.couponRange);
        }
        return i;
    }
    
    public static int getCouponRemainingEnhance(ParameterCoupon pc){
        int i = 1;
        
        LocalDate mddt = pc.maturityDate;
        LocalDate ncd = pc.nextCoupon;
        
        while(ncd.isBefore(mddt)){
            i = i+1;
            ncd = ncd.plusMonths(12 / pc.couponRange);
        }
        System.out.println("I Return: "+i);
        return i;
    }
    
    public static int getF(ParameterCoupon pc){
        int ret;
        
        if(pc.issueCode.contains("FR")){
            //ret = (mddt.getYear() - sddt.getYear())*pc.couponRange;
            ret = getCouponRemainingEnhance(pc);
        }
        else{
            ret = getCouponRemainingEnhance(pc);
        }
        
        System.out.println("getF Ret: "+ret);
        return ret;
    }
    
    public static int getFZC(ParameterCoupon pc, LocalDate mddt, LocalDate ncd){
		
    	int i = 1;
        LocalDate ncdLocal = ncd;
        
        while(ncdLocal.isBefore(mddt)){
            i = i+1;
            ncdLocal = ncdLocal.plusMonths(12/pc.couponRange);
            //System.out.println("Iter: "+i+" NCD: "+ncdLocal.toString());
        }
        System.out.println("FZC I Return: "+i);
        return i;
    }
    
    
    
    public static double getF1(ParameterCoupon pc, double yield){
                
        LocalDate mddt = pc.maturityDate;
        LocalDate sddt = pc.settlDate;
        LocalDate ncd = pc.nextCoupon;
        LocalDate pcd = pc.prevCoupon;
        
        long interval1 = ChronoUnit.DAYS.between(sddt, ncd);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        int f = getF(pc);
        double result = (double) pc.faceValue / (Math.pow(1+(yield/100/pc.couponRange),(double)f-1+((double)interval1/(double)interval2)));
//        double per1 = round((double)d/(double)E,9);
        //System.out.println("=="+per1+"=="+d+"=="+E+"=="+f);
        log.debug("//F1:"+result+" NPUU: "+pc.faceValue+" Yield: "+yield+" F: "+f+" d: "+ interval1 + " E: "+interval2+" ncd: "+ ncd.toString() + " pcd: "+pcd.toString()+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        System.out.println("//F1 Calc2:"+result+" NPUU: "+pc.faceValue+" Yield: "+yield+" F: "+f+" d: "+ interval1 + " E: "+interval2+" ncd: "+ ncd.toString() + " pcd: "+pcd.toString()+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        //return round(result,2);
        return result;
    }
    
    public static double getF2(ParameterCoupon pc, double yield){
        LocalDate sddt =  pc.settlDate;
        LocalDate ncd = pc.nextCoupon;
        LocalDate lcd = pc.proceedDate;
        LocalDate pcd = pc.prevCoupon;
        
        long interval1 = ChronoUnit.DAYS.between(sddt, ncd);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        
        int cr = getCouponRemainingEnhance(pc);
        double cal1 = (double) pc.faceValue * round(pc.rate, 5)/100 / (double) pc.couponRange;
        double cal2 = 1 + (yield/100/(double)pc.couponRange);
        double cal3 = Double.parseDouble("0");
        
        for(int i = 0;i < cr;i++){
            cal3 = cal3 + cal1 / (Math.pow(cal2,(i+((double)interval1/(double)interval2))));
        }
        
        log.debug("//F2:"+cal3+" lcd: "+lcd.toString());
        System.out.println("//F2 Calc2:"+cal3+" lcd: "+lcd.toString());
        //return round(cal3,2);
        return cal3;
    }
    
    public static double getF3(ParameterCoupon pc, double yield){
        LocalDate sddt = pc.settlDate;
        LocalDate ncd = pc.nextCoupon;
        LocalDate pcd = pc.prevCoupon;
        
        //System.out.println("==="+sddt.toString());
        //System.out.println("==="+pcd.toString());
        long interval1 = ChronoUnit.DAYS.between(pcd, sddt);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        
        double result = (double) pc.faceValue * round(pc.rate, 5)/100/(double)pc.couponRange*(double)interval1/(double)interval2;
        
        log.debug("//F3:"+result);
        System.out.println("//F3 Calc2:"+result+" a: "+interval1+" E: "+interval2);
        //return round(result,2);
        return result;
    }
    
    public static double getF3AI(ParameterCoupon pc, double yield){
        
        LocalDate sddt = pc.settlDate;
        LocalDate ncd = pc.nextCoupon;
        LocalDate pcd = pc.prevCoupon;
        
        System.out.println("===Settle Date=== " + sddt.toString());
        System.out.println("===Previous Coupon Date====" + pcd.toString());
        System.out.println("===Next Coupon Date====" + ncd.toString());
        long interval1 = ChronoUnit.DAYS.between(pcd, sddt);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        
        System.out.println("===Interval 1====" + interval1);
        System.out.println("===Interval 2====" + interval2);
        
        double result = (double) pc.faceValue * round(pc.rate, 5) / 100.0D
        		/ (double) pc.couponRange * (double) interval1 / (double) interval2;
        
        log.debug("//F3AI:"+result);
        System.out.println("//F3AI Calc2:"+result+" a: " + interval1 +" E: "+ interval2);
        if (pc.currencyCode.equalsIgnoreCase("USD")) return roundDown(result, 4); 
        else return roundDown(result, 2);
    }
    
    public static double pricePerUnitFR(ParameterCoupon pc, double yield){
    	if (pc.currencyCode.equalsIgnoreCase("USD")) return roundDown(getF1(pc, yield) + getF2(pc, yield) - getF3(pc, yield), 4);
    	else return roundDown(getF1(pc, yield) + getF2(pc, yield) - getF3(pc, yield), 2); 
    
    }
    
    public static double pricePerUnitORI(ParameterCoupon pc, double yield){
        return roundDown((getF1(pc,yield)+getF2(pc,yield)-getF3(pc,yield)),2);
    }
    
    public static double pricePerUnitVR(ParameterCoupon pc, double yield){
    	
    	double cpu = yield / 100 * (double) pc.faceValue;
    	System.out.println("VRcpu: --++"+cpu);
    	
        return roundDown(cpu,2);
    }
    
    public static double pricePerUnitZC(ParameterCoupon pc, double yield){
        LocalDate mddt = pc.maturityDate;
        LocalDate sddt = pc.settlDate;
        
        LocalDate ncd = FunctionCalc.getNextCouponDate(pc.maturityDate, pc.settlDate, pc.couponRange);
        LocalDate pcd = FunctionCalc.getPreviousCouponDate(pc.maturityDate, pc.settlDate, pc.couponRange);
        
        long interval1 = ChronoUnit.DAYS.between(sddt, ncd);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        
        int f = getFZC(pc,mddt,ncd);
        double result = (double) pc.faceValue / (Math.pow(1+(yield/100/2),(double)f-1+((double)interval1/(double)interval2)));
        //System.out.println("=="+per1+"=="+d+"=="+E+"=="+f);
        log.debug("//ZC1:"+result+" NPU: "+pc.faceValue+" Yield: "+yield+" F: "+f+" g: "+ interval1 + " H: "+interval2+" ncd: "+ ncd.toString() + " pcd: "+pcd.toString()+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        System.out.println("//ZC1:"+result+" NPU: "+pc.faceValue+" Yield: "+yield+" F: "+f+" g: "+ interval1 + " H: "+interval2+" ncd: "+ ncd.toString() + " pcd: "+pcd.toString()+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        return roundDown(result,2);
    }
    
    public static double pricePerUnitSPN(ParameterCoupon pc, double yield){
        LocalDate mddt = pc.maturityDate;
        LocalDate sddt = pc.settlDate;
        
        long interval = ChronoUnit.DAYS.between(sddt, mddt);
        double result = (double) pc.faceValue / ((double)1+(yield/100*(double) interval /(double)365));
        //System.out.println("=="+per1+"=="+d+"=="+E+"=="+f);
        log.debug("//SPN1:"+result+" NPU: "+pc.faceValue+" Yield: "+yield+" F: "+" D: "+ interval+" ncd: "+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        System.out.println("//SPN1:"+result+" NPU: "+pc.faceValue+" Yield: "+yield+" F: "+" D: "+interval+" ncd: "+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        return roundDown(result,2);
    }
    
    public static double govPriceRounding(double d){
        if(d<=(roundDown(d,0) + round(Double.parseDouble("0.50"),2))){
            return roundDown(d,0);
        }else{
            return roundUp(d,0);
        }
    
    }
     
    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd = new BigDecimal(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
    
    public static double roundDown(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd = new BigDecimal(value);
        bd = bd.setScale(places, RoundingMode.DOWN);
        return bd.doubleValue();
    }
    
    public static double roundUp(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd = new BigDecimal(value);
        bd = bd.setScale(places, RoundingMode.UP);
        return bd.doubleValue();
    }
}
