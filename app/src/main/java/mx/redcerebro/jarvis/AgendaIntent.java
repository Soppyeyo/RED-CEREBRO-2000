package mx.redcerebro.jarvis;
import java.util.regex.*;
public final class AgendaIntent {
 public record Action(String kind,String title){}
 private static final Pattern ADD=Pattern.compile("(?iu)^(?:agrega|añade|anota|registra|crea) (?:una )?(?:tarea|pendiente)[: ]+(.{1,300})$");
 private static final Pattern LIST=Pattern.compile("(?iu)^(?:mu[eé]strame|consulta|abre|ver|lista) (?:mi |mis |la )?(?:agenda|tareas|pendientes)[.!]?$");
 public static Action parse(String raw){
  if(raw==null||raw.length()>350)return null;
  String s=raw.strip().replaceFirst("(?iu)^jarvis[, ]+","");
  Matcher m=ADD.matcher(s);
  if(m.matches()&&!m.group(1).strip().isEmpty())return new Action("add",m.group(1).strip());
  if(LIST.matcher(s).matches())return new Action("list","");
  return null;
 }
}
