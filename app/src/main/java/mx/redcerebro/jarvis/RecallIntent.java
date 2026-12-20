package mx.redcerebro.jarvis;
import java.util.regex.*;
final class RecallIntent {
 private static final Pattern P=Pattern.compile("^(?:jarvis[, ]+)?(?:recuerda (?:el procedimiento|la experiencia)(?: (?:de|para|sobre))?|(?:consulta|busca|recupera) (?:mis )?experiencias(?: (?:de|para|sobre))?|(?:cómo|como) (?:lo hice|lo hicimos) (?:antes|anteriormente)(?: (?:para|con))?)\\s*[:¿]?\\s*(.+)$",Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE);
 static String goal(String text){
 if(text==null||text.length()>6000)return null;
 Matcher m=P.matcher(text.strip());if(!m.matches())return null;
 String q=m.group(1).strip().replaceFirst("[?¿]+$","").strip();
 if(q.length()<3||q.matches("(?iu)^(de|para|sobre|con)$"))return null;
 return q;
 }
}
