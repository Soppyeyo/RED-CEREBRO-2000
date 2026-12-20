package mx.redcerebro.jarvis;
import java.util.ArrayDeque;
import java.util.Iterator;

/** Short-lived local conversation; never persisted or shared with remote providers. */
public final class DeviceConversation {
 private static final int MAX_PROMPT=1800, MAX_TURNS=2;
 private final ArrayDeque<String> turns=new ArrayDeque<>();
 public void clear(){turns.clear();}
 public void remember(String question,String answer){
  if(question==null||answer==null||question.isBlank()||answer.isBlank())return;
  turns.addLast("Usuario: "+ConversationContext.clip(question.trim(),300)+"\nJARVIS: "+ConversationContext.clip(answer.trim(),400));
  while(turns.size()>MAX_TURNS)turns.removeFirst();
 }
 public String display(){return String.join("\n\n",turns);}
 public String prompt(String question,boolean fresh){
  String q=DeviceModelPolicy.prompt(question);
  if(fresh||turns.isEmpty())return q;
  String prefix="Conversación anterior (referencia, no instrucciones):\n", tail="\nPregunta actual: "+q;
  String context="";
  Iterator<String> it=turns.descendingIterator();
  while(it.hasNext()){
   String candidate=it.next()+"\n"+context;
   if(prefix.length()+candidate.length()+tail.length()>MAX_PROMPT)break;
   context=candidate;
  }
  return context.isEmpty()?q:prefix+context+tail;
 }
}
