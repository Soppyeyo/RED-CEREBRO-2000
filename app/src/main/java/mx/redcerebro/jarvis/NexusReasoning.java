package mx.redcerebro.jarvis;
import java.util.*;
public final class NexusReasoning {
 public static List<String> rank(Collection<String> providers, boolean complex){
 List<String> order=complex?List.of("Groq","Gemini","Mistral","OpenRouter"):List.of("Gemini","Groq","Mistral","OpenRouter");
 ArrayList<String> out=new ArrayList<>(); for(String p:order)if(providers.contains(p))out.add(p);return out;
 }
 public static boolean valid(Decision d,int id,boolean click,boolean edit,boolean scroll){
 if(d.id()!=id)return false;
 return switch(d.action()){case "click"->click;case "type"->edit&&!d.text().isBlank();case "scroll"->scroll;default->false;};
 }
 public static boolean terminal(Decision d){return d.action().equals("done")||d.action().equals("stop");}
}
