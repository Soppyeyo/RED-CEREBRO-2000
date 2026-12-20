package mx.redcerebro.jarvis;
import java.util.regex.*;
public record Command(String type,String target,String body) {
 public static Command parse(String raw) {
 if(raw==null || raw.length()>2000) return new Command("unknown","","");
 String s=raw.trim().replaceFirst("(?i)^jarvis[, ]+","");
 Matcher m=Pattern.compile("(?iu)^(?:manda|envía|envia|enviar) (?:un )?sms a (.{1,100}):\\s*(.{1,1500})$").matcher(s);
 if(m.matches()) return new Command("sms",m.group(1).trim(),m.group(2));
 m=Pattern.compile("(?iu)^(?:abre|abrir) (.{1,100})$").matcher(s);
 if(m.matches()) return new Command("open",m.group(1).trim(),"");
 return new Command("unknown","","");
 }
}
