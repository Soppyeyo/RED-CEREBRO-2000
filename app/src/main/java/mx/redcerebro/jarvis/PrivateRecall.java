package mx.redcerebro.jarvis;
import java.util.regex.*;
public final class PrivateRecall {
 private static final Pattern REQUEST=Pattern.compile("(?iu)^\\s*(?:jarvis[, ]+)?(?:consulta|muestra|abre|lee)\\s+(?:mi\\s+|la\\s+)?nota\\s+privada(?:\\s*:\\s*|\\s+)(.+?)\\s*$");
 public static String name(String text){
 if(text==null)return null;
 Matcher m=REQUEST.matcher(text);
 if(!m.matches())return null;
 String n=m.group(1).trim();
 return n.length()>80?"":n;
 }
}
