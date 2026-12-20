package mx.redcerebro.jarvis;
import java.util.*;
import java.nio.charset.StandardCharsets;
public final class PrivateMemory {
 public record Note(String name,String value){}
 private final LinkedHashMap<String,String> notes=new LinkedHashMap<>();
 static String key(String name){return name.trim().toLowerCase(Locale.ROOT);}
 public boolean save(String name,String value){String k=key(name);if(k.isEmpty()||k.length()>80||value.trim().isEmpty()||value.length()>2000||(!notes.containsKey(k)&&notes.size()>=50))return false;notes.put(k,value.trim());return true;}
 public String get(String name){return notes.get(key(name));}
 public boolean remove(String name){return notes.remove(key(name))!=null;}
 public List<Note> list(){ArrayList<Note> out=new ArrayList<>();notes.forEach((k,v)->out.add(new Note(k,v)));return out;}
 public String encode(){StringBuilder b=new StringBuilder();for(Note n:list())b.append(enc(n.name())).append(":").append(enc(n.value())).append("\n");return b.toString();}
 static String enc(String s){return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8));}
 static String dec(String s){return new String(Base64.getDecoder().decode(s),StandardCharsets.UTF_8);}
 public static PrivateMemory decode(String data){PrivateMemory m=new PrivateMemory();if(data.length()>300000)throw new IllegalArgumentException("size");for(String line:data.split("\n")){if(line.isEmpty())continue;String[] p=line.split(":",-1);if(p.length!=2||!m.save(dec(p[0]),dec(p[1])))throw new IllegalArgumentException("format");}return m;}
}
