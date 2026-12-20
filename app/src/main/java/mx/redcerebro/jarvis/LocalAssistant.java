package mx.redcerebro.jarvis;
import java.util.regex.*;
import java.text.Normalizer;
import java.util.Locale;
public final class LocalAssistant {
 public record Alarm(int hour,int minute) {}
 public static Alarm alarm(String raw){
 String s=Normalizer.normalize(raw.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}","");
 Matcher m=Pattern.compile("^(?:jarvis[, ]+)?(?:pon|crea|programa) (?:una )?alarma a las (\\d{1,2}):(\\d{2})$").matcher(s.trim());
 if(!m.matches())return null;
 int h=Integer.parseInt(m.group(1)),n=Integer.parseInt(m.group(2));return h<24&&n<60?new Alarm(h,n):null;
 }
 public record Timer(int seconds) {}
 public static Timer timer(String raw) {
 String s=Normalizer.normalize(raw.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}","");
 Matcher m=Pattern.compile("^(?:jarvis[, ]+)?(?:pon|crea|inicia|programa) (?:un )?(?:temporizador|cuenta regresiva) (?:de|por) (\\d{1,4}) (segundos?|minutos?|horas?)$").matcher(s.trim());
 if(!m.matches())return null;
 long n=Long.parseLong(m.group(1))*(m.group(2).startsWith("hora")?3600L:m.group(2).startsWith("minuto")?60L:1L);
 return n>=1&&n<=86400?new Timer((int)n):null;
 }
 public static String clockIntent(String raw){
 if(raw==null)return null;
 String s=Normalizer.normalize(raw.toLowerCase(Locale.ROOT),Normalizer.Form.NFD).replaceAll("\\p{M}","").trim();
 s=s.replaceFirst("^jarvis[, ]+","").replaceFirst("^¿","").replaceFirst("[?!.]+$","").trim();
 if(s.matches("que hora es|dime la hora|hora actual|que hora tenemos"))return "time";
 if(s.matches("que dia es|que dia es hoy|fecha de hoy|dime la fecha|cual es la fecha de hoy"))return "date";
 return null;
 }
 public static boolean retryable(int status){return status==429||status==408||status>=500&&status<=599;}
}
