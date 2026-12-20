package mx.redcerebro.jarvis;
import java.math.*;
import java.util.regex.*;
public final class FinanceMath {
 private static final Pattern P=Pattern.compile("(?iu)^(?:jarvis[, ]+)?(?:calcula |cu[aá]nto es )?([0-9]{1,15}(?:\\.[0-9]{1,8})?)\\s*%\\s+de\\s+\\$?([0-9]{1,15}(?:\\.[0-9]{1,8})?)\\s*(?:pesos|mxn)?\\s*\\??$");
 private static final Pattern COMPOUND=Pattern.compile("(?iu)^(?:jarvis[, ]+)?(?:calcula )?inter[eé]s compuesto(?: anual)? de \\$?([0-9]{1,12}(?:\\.[0-9]{1,2})?)\\s*(?:pesos|mxn)?\\s+al\\s+([0-9]{1,3}(?:\\.[0-9]{1,4})?)\\s*%\\s*(?:anual)?\\s+durante\\s+([0-9]{1,2})\\s+a[nñ]os?\\s*\\??$");
 public static String answer(String input){
 if(input==null||input.length()>200)return null;
 Matcher c=COMPOUND.matcher(input.trim());
 if(c.matches()){
 BigDecimal principal=new BigDecimal(c.group(1)), rate=new BigDecimal(c.group(2)).movePointLeft(2);
 int years=Integer.parseInt(c.group(3));
 if(years<1||years>50||rate.compareTo(BigDecimal.ONE)>0)return "Señor, admite de 1 a 50 años y tasas anuales de 0 a 100%.";
 BigDecimal total=principal.multiply(BigDecimal.ONE.add(rate).pow(years)).setScale(2,RoundingMode.HALF_UP);
 return "Señor, capital final: $"+total.toPlainString()+" MXN; rendimiento: $"+total.subtract(principal).toPlainString()+" MXN. Capitalización anual, sin aportaciones, impuestos ni comisiones.";
 }
 Matcher m=P.matcher(input.trim());if(!m.matches())return null;
 BigDecimal result=new BigDecimal(m.group(1)).multiply(new BigDecimal(m.group(2))).movePointLeft(2);
 return "Señor, el resultado es "+result.stripTrailingZeros().toPlainString()+".";
 }
}
