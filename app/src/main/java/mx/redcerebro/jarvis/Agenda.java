package mx.redcerebro.jarvis;
import java.util.*;
import java.nio.charset.StandardCharsets;
/** Small local task list. Storage encryption is handled by the Android caller. */
public final class Agenda {
 public record Task(String title,boolean done){}
 private final List<Task> tasks=new ArrayList<>();
 public List<Task> tasks(){return Collections.unmodifiableList(new ArrayList<>(tasks));}
 public void add(String title){if(title==null||title.trim().isEmpty()||title.length()>300||tasks.size()>=100)throw new IllegalArgumentException("Tarea inválida o agenda llena");tasks.add(new Task(title.trim(),false));}
 public void toggle(int index){Task t=tasks.get(index);tasks.set(index,new Task(t.title(),!t.done()));}
 public void remove(int index){tasks.remove(index);}
 public String encode(){StringBuilder out=new StringBuilder();for(Task t:tasks)out.append(t.done()?"1:":"0:").append(Base64.getEncoder().encodeToString(t.title().getBytes(StandardCharsets.UTF_8))).append('\n');return out.toString();}
 public static Agenda decode(String data){Agenda a=new Agenda();if(data==null||data.isEmpty())return a;if(data.length()>150000)throw new IllegalArgumentException("Agenda inválida");for(String line:data.split("\n")){if(!line.startsWith("0:")&&!line.startsWith("1:"))throw new IllegalArgumentException("Agenda inválida");a.add(new String(Base64.getDecoder().decode(line.substring(2)),StandardCharsets.UTF_8));if(line.startsWith("1:"))a.toggle(a.tasks.size()-1);}return a;}
}
