package mx.redcerebro.jarvis;
import java.util.*;
public final class Quota {
 public interface Store { String read(); boolean write(String value); }
 private final Map<String,Integer> counts=new HashMap<>();
 private final Map<String,Long> blocked=new HashMap<>();
 private long day=-1; private Store store; private boolean healthy=true;
 public synchronized void attach(Store s){if(store!=null)return;store=s;try{String raw=s.read();if(raw==null||raw.isEmpty())return;String[] lines=raw.split("\\n");day=Long.parseLong(lines[0]);for(int i=1;i<lines.length;i++){String[] a=lines[i].split(",");counts.put(a[0],Integer.parseInt(a[1]));blocked.put(a[0],Long.parseLong(a[2]));}}catch(Exception e){healthy=false;}}
 private boolean save(){if(store==null)return true;StringBuilder b=new StringBuilder().append(day);Set<String> keys=new HashSet<>(counts.keySet());keys.addAll(blocked.keySet());for(String p:keys)b.append("\n").append(p).append(",").append(counts.getOrDefault(p,0)).append(",").append(blocked.getOrDefault(p,0L));try{return store.write(b.toString());}catch(Exception e){return false;}}
 public synchronized boolean reserve(String p,long now){
 if(!healthy||!p.matches("[A-Za-z]+"))return false;
 long d=now/86400000L;if(d<day)return false;if(d!=day){counts.clear();day=d;}
 if(now<blocked.getOrDefault(p,0L)||counts.getOrDefault(p,0)>=30)return false;
 counts.put(p,counts.getOrDefault(p,0)+1);healthy=save();return healthy;
 }
 public synchronized void failure(String p,int status,long now){if(status==429)blocked.put(p,now+3600000L);else if(status>=500)blocked.put(p,now+60000L);healthy=healthy&&save();}
 public synchronized String summary(long now){StringBuilder b=new StringBuilder();for(String p:new String[]{"Gemini","Groq","OpenRouter","Mistral"})b.append(p).append(": ").append(now/86400000L==day?counts.getOrDefault(p,0):0).append("/30").append(now<blocked.getOrDefault(p,0L)?" (pausa)":"").append("\n");return b.append(healthy?"":"Registro no disponible: consultas bloqueadas").toString();}
}
