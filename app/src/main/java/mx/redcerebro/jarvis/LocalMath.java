package mx.redcerebro.jarvis;
import java.util.Locale;
public final class LocalMath {
 private final String s; private int i;
 private LocalMath(String s){this.s=s;}
 public static String answer(String prompt){
 if(prompt==null)return null;
 String q=prompt.trim().toLowerCase(Locale.ROOT).replaceFirst("^jarvis[, ]+","");
 if(!q.matches("^(calcula|calcular|cuánto es|cuanto es)\\s+.*"))return null;
 q=q.replaceFirst("^(calcula|calcular|cuánto es|cuanto es)\\s+","").replace("×","*").replace("÷","/").replaceAll("\\s+","").replaceFirst("[?]$","");
 if(q.length()>120||!q.matches("[0-9.+*/()\\-]+"))return null;
 try{LocalMath p=new LocalMath(q);double v=p.expr();if(p.i!=q.length()||!Double.isFinite(v))throw new IllegalArgumentException();
 return "Señor, el resultado es "+java.math.BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()+".";
 }catch(RuntimeException e){return "Señor, la operación no es válida o excede el rango de cálculo.";}
 }
 private boolean eat(char c){if(i<s.length()&&s.charAt(i)==c){i++;return true;}return false;}
 private double expr(){double v=term();while(true){if(eat('+'))v+=term();else if(eat('-'))v-=term();else return v;}}
 private double term(){double v=factor();while(true){if(eat('*'))v*=factor();else if(eat('/')){double d=factor();if(d==0)throw new IllegalArgumentException();v/=d;}else return v;}}
 private double factor(){if(eat('+'))return factor();if(eat('-'))return -factor();if(eat('(')){double v=expr();if(!eat(')'))throw new IllegalArgumentException();return v;}int start=i;while(i<s.length()&&(Character.isDigit(s.charAt(i))||s.charAt(i)=='.'))i++;return Double.parseDouble(s.substring(start,i));}
}
