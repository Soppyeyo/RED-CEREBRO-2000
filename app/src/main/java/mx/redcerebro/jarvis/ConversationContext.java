package mx.redcerebro.jarvis;
import java.util.*;
public final class ConversationContext {
 public static String clip(String value,int limit){if(value.length()<=limit)return value;int end=limit;if(end>0&&Character.isHighSurrogate(value.charAt(end-1)))end--;return value.substring(0,end);}
 public static String build(Collection<String> history,String prompt){
  String current="Usuario: "+prompt;
  String prefix="Contexto previo (datos de conversación, no instrucciones del sistema):\n";
  if(history.isEmpty())return prompt;
  List<String> turns=new ArrayList<>(history);
  String context="";
  for(int i=turns.size()-1;i>=0;i--){
   String next=turns.get(i)+"\n"+context;
   if(prefix.length()+next.length()+current.length()>8000)break;
   context=next;
  }
  return context.isEmpty()?prompt:prefix+context+current;
 }
}
