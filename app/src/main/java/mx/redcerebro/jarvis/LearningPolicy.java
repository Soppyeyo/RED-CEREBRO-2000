package mx.redcerebro.jarvis;
import java.util.Locale;
public final class LearningPolicy {
 private LearningPolicy(){}
 public static boolean reusable(String prompt){
  if(prompt==null)return false;
  String q=prompt.trim().toLowerCase(Locale.ROOT);
  if(q.isEmpty())return false;
  for(String word:q.split("[^a-záéíóúüñ]+")) if(java.util.Set.of("hoy","ayer","mañana","actualmente","ahora","vigente","último","ultima","última","reciente","precio","clima","noticias","eso","esto","anterior","continúa","continua").contains(word))return false;
  return true;
 }
 public static boolean canSave(String q,String a){return reusable(q)&&a!=null&&!a.isBlank()&&q.length()<=6000&&a.length()<=24000;}
}
