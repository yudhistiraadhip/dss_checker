package id.go.bi.helper;


import java.math.BigDecimal;
import java.math.RoundingMode;

//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
import java.time.LocalDate;

public class FunctionCalc {
//	private static final Logger log = LoggerFactory.getLogger(FunctionCalc.class);
	
    public static LocalDate getNextCouponDate(LocalDate mddt, LocalDate sddt, int couponRange){
        
        while(mddt.isAfter(sddt)){
            mddt = mddt.minusMonths(12/couponRange);
             //System.out.println(mddt.toString());
        }
        
        return mddt.plusMonths(12/couponRange);
    }
    
    public static LocalDate getPreviousCouponDate(LocalDate mddt, LocalDate sddt, int couponRange){
        
        while(mddt.isAfter(sddt)){
            mddt = mddt.minusMonths(12/couponRange);
             //System.out.println(mddt.toString());
        }
        
        return mddt;
    }
    
    public static double govPriceRounding(double d){
        if(d<=(roundDown(d,0) + round(Double.parseDouble("0.50"),2))){
            return roundDown(d,0);
        }else{
            return roundUp(d,0);
        }
    }
    
    public static double govPriceRoundingUSD(double d) {
        if (d <= roundDown(d, 2) + round(Double.parseDouble("0.0050"), 4))
          return roundDown(d, 2); 
        return roundUp(d, 2);
      }
     
    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        BigDecimal bd = new BigDecimal(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
    
    public static double round(BigDecimal bd, int places) {
        if (places < 0) throw new IllegalArgumentException();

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
    
    /*
    public static int getCouponRemaining(String maturityDate, String settlementDate, int couponRange){
        int i = 0;
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDateTime mddt = dtf.parse(maturityDate);
        LocalDateTime sddt = dtf.parse(settlementDate);
        
        while(mddt.isAfter(sddt)){
            i = i+1;
            mddt = mddt.minusMonths(12/couponRange);
        }
        return i;
    }
    
    
    public static LocalDateTime getLastCouponDate(String maturityDate, String settlementDate, int couponRange){
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDateTime mddt = dtf.parse(maturityDate);
        LocalDateTime sddt = dtf.parse(settlementDate);
        
        while(mddt.isAfter(sddt)){
            mddt = mddt.minusMonths(12/couponRange);
        }
        
        return mddt;
    }
    */
    
    /* Not in use: Use FunctionCalc2
    public static int getF(String maturityDate, String settlementDate, int couponRange, String couponType){
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDateTime mddt = dtf.parse(maturityDate);
        LocalDateTime sddt = dtf.parse(settlementDate);
        int ret;
        
        if(couponType.equalsIgnoreCase("FR")){
            ret = (mddt.getYear() - sddt.getYear())*couponRange;
        }
        else{
            ret = getCouponRemaining(maturityDate, settlementDate, couponRange);
        }
        
        //System.out.println("Ret: "+ret);
        return ret;
        
        
    
    }
    
    public static double getF1(long nominalPerUnit, double yield, String maturityDate, String settlementDate, int couponRange, String couponType){
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        
        LocalDateTime mddt = dtf.parse(maturityDate);
        LocalDateTime sddt = dtf.parse(settlementDate);
        LocalDateTime ncd = getNextCouponDate(maturityDate, settlementDate, couponRange);
        LocalDateTime pcd = getPreviousCouponDate(maturityDate, settlementDate, couponRange);
        
        long interval1 = ChronoUnit.DAYS.between(sddt, ncd);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        int f = getF(maturityDate, settlementDate, couponRange, couponType);
        long d = interval1.getDays();
        long E = interval2.getDays();
        double result = (double)nominalPerUnit/(Math.pow(1+(yield/100/couponRange),(double)f-1+((double)d/(double)E)));
        double per1 = round((double)d/(double)E,9);
        //System.out.println("=="+per1+"=="+d+"=="+E+"=="+f);
        log.debug("++1:"+result+" NPU: "+nominalPerUnit+" Yield: "+yield+" F: "+f+" d: "+ d + " E: "+E+" ncd: "+ ncd.toString() + " pcd: "+pcd.toString()+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        System.out.println("++1:"+result+" NPU: "+nominalPerUnit+" Yield: "+yield+" F: "+f+" d: "+ d + " E: "+E+" ncd: "+ ncd.toString() + " pcd: "+pcd.toString()+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        return round(result,2);
    }
    
    public static double getF2(long nominalPerUnit, double yield, String maturityDate, String settlementDate, int couponRange, double couponRate){
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDateTime mddt = dtf.parse(maturityDate);
        LocalDateTime sddt = dtf.parse(settlementDate);
        LocalDateTime ncd = getNextCouponDate(maturityDate, settlementDate, couponRange);
        LocalDateTime lcd = getLastCouponDate(maturityDate, settlementDate, couponRange);
        
        long interval1 = ChronoUnit.DAYS.between(sddt, ncd);
        long interval2 = ChronoUnit.DAYS.between(lcd, ncd);
        
        int cr = getCouponRemaining(maturityDate, settlementDate, couponRange);
        double cal1 = (double)nominalPerUnit*couponRate/100/(double)couponRange;
        double cal2 = 1 + (yield/100/(double)couponRange);
        double cal3 = Double.parseDouble("0");
        
        long d = interval1.getDays();
        long E = interval2.getDays();
        
        for(int i = 0;i < cr;i++){
            cal3 = cal3 + cal1 / (Math.pow(cal2,(i+((double)d/(double)E))));
        }
        
        log.debug("++2:"+cal3+" lcd: "+lcd.toString());
        System.out.println("++2:"+cal3+" lcd: "+lcd.toString());
        return round(cal3,2);
    }
    
    public static double getF3(long nominalPerUnit, double yield, String maturityDate, String settlementDate, int couponRange, double couponRate){
    
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDateTime mddt = dtf.parse(maturityDate);
        LocalDateTime sddt = dtf.parse(settlementDate);
        LocalDateTime ncd = getNextCouponDate(maturityDate, settlementDate, couponRange);
        LocalDateTime pcd = getPreviousCouponDate(maturityDate, settlementDate, couponRange);
        
        //System.out.println("==="+sddt.toString());
        //System.out.println("==="+pcd.toString());
        long interval1 = ChronoUnit.DAYS.between(pcd, sddt);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        
        
        long a = interval1.getDays();
        long E = interval2.getDays();
        
        double result = (double)nominalPerUnit*couponRate/100/(double)couponRange*(double)a/(double)E;
        
        log.debug("++3:"+result);
        System.out.println("++3 Calc1:"+result+" a: "+a+" E: "+E);
        return round(result,2);
    }
    
    public static double getF3(ParameterCoupon pc, double yield){
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDateTime mddt = dtf.parse(pc.maturityDate);
        LocalDateTime sddt = dtf.parse(pc.settleDate);
        LocalDateTime ncd = FunctionCalc2.getNextCouponDate(pc);
        LocalDateTime pcd = FunctionCalc2.getPreviousCouponDate(pc);
        
        //System.out.println("==="+sddt.toString());
        //System.out.println("==="+pcd.toString());
        long interval1 = ChronoUnit.DAYS.between(pcd, sddt);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        
        
        long a = interval1.getDays();
        long E = interval2.getDays();
        
        double result = (double)Long.parseLong(pc.nominalPerUnit)*round(Double.parseDouble(pc.rate),5)/100/(double)pc.couponRange*(double)a/(double)E;
        
        log.debug("//3:"+result);
        System.out.println("++3 Calc1 Renew:"+result+" a: "+a+" E: "+E);
        return round(result,2);
    }
    
    */
    /* Not in use: use in FunctionCalc2
    public static double pricePerUnitFR(long nominalPerUnit, double yield, String maturityDate, String settlementDate, int couponRange, double couponRate){
        return getF1(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, "FR")+getF2(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, couponRate)-getF3(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, couponRate);
    
    }
    
    public static double pricePerUnitORI(long nominalPerUnit, double yield, String maturityDate, String settlementDate, int couponRange, double couponRate){
        return getF1(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, "ORI")+getF2(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, couponRate)-getF3(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, couponRate);
    
    }
    
    public static double pricePerUnitVR(long nominalPerUnit, double yield, String maturityDate, String settlementDate, int couponRange, double couponRate){
        return getF1(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, "VR")+getF2(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, couponRate)-getF3(nominalPerUnit, yield, maturityDate, settlementDate, couponRange, couponRate);
    
    }
    */
    
    /* Not in use: use in FunctionCalc2
    public static double pricePerUnitZC(long nominalPerUnit, double yield, String maturityDate, String settlementDate, int couponRange){
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDateTime mddt = dtf.parse(maturityDate);
        LocalDateTime sddt = dtf.parse(settlementDate);
        LocalDateTime ncd = getNextCouponDate(maturityDate, settlementDate, couponRange);
        LocalDateTime pcd = getPreviousCouponDate(maturityDate, settlementDate, couponRange);
        
        long interval1 = ChronoUnit.DAYS.between(sddt, ncd);
        long interval2 = ChronoUnit.DAYS.between(pcd, ncd);
        long g = interval1.getDays();
        long H = interval2.getDays();
        int f = getF(maturityDate, settlementDate, couponRange, "ZC");
        double result = (double)nominalPerUnit/(Math.pow(1+(yield/100/2),(double)f-1+((double)g/(double)H)));
        //System.out.println("=="+per1+"=="+d+"=="+E+"=="+f);
        log.debug("++1:"+result+" NPU: "+nominalPerUnit+" Yield: "+yield+" F: "+f+" g: "+ g + " H: "+H+" ncd: "+ ncd.toString() + " pcd: "+pcd.toString()+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        return round(result,2);
    }
    */
    
    /* Not in use: use in FunctionCalc2
    public static double pricePerUnitSPN(long nominalPerUnit, double yield, String maturityDate, String settlementDate){
        
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("ddMMyyyy");
        LocalDateTime mddt = dtf.parse(maturityDate);
        LocalDateTime sddt = dtf.parse(settlementDate);
        
        long interval1 = ChronoUnit.DAYS.between(sddt, mddt);
        long D = interval1.getDays();
        double result = (double)nominalPerUnit/(double)1+(yield/100*D/(double)365);
        //System.out.println("=="+per1+"=="+d+"=="+E+"=="+f);
        log.debug("++1:"+result+" NPU: "+nominalPerUnit+" Yield: "+yield+" F: "+" D: "+D+" ncd: "+ " mddt: "+mddt.toString()+ " sddt: "+sddt.toString());
        return round(result,2);
    }
    */
}
