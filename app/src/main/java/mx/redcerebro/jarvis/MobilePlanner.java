package mx.redcerebro.jarvis;
import java.util.*;
import org.json.*;
final class MobilePlanner {
 static final Quota quota=new Quota();
 private static final Map<String,String[]> configs=new LinkedHashMap<>();
 private static long generation;
 static synchronized void configure(String p,String k,String m){if(!FreePolicy.allowed(p,m))throw new IllegalArgumentException();configs.put(p,new String[]{k,m});}
 static synchronized void clear(){configs.clear();generation++;}
 static synchronized boolean available(){return !configs.isEmpty();}
 static Decision propose(String goal,JSONObject screen)throws Exception{
 Map<String,String[]> copy;long token;
 synchronized(MobilePlanner.class){copy=new LinkedHashMap<>(configs);token=generation;}
 String prompt=new JSONObject().put("goal",goal).put("screen",screen).toString();
 if(prompt.length()>24000)throw new IllegalArgumentException("Pantalla demasiado extensa");
 for(String p:NexusReasoning.rank(copy.keySet(),true)){
 synchronized(MobilePlanner.class){if(token!=generation)throw new IllegalStateException("Cancelado");}
 if(!quota.reserve(p,System.currentTimeMillis()))continue;
 String[] c=copy.get(p);
 try{
 String answer=CloudChat.request(p,c[0],c[1],prompt,Decision.instruction(),24000);
 JSONObject d=new JSONObject(answer.trim());
 synchronized(MobilePlanner.class){if(token!=generation)throw new IllegalStateException("Cancelado");}
 Decision decision=new Decision(d.getString("action"),d.getInt("id"),d.getString("text"));
 if(NexusReasoning.terminal(decision))return decision;
 JSONArray elements=screen.getJSONArray("elements");
 for(int i=0;i<elements.length();i++){JSONObject e=elements.getJSONObject(i);
 if(NexusReasoning.valid(decision,e.getInt("id"),e.optBoolean("click"),e.optBoolean("edit"),e.optBoolean("scroll")))return decision;}
 continue;
 }catch(CloudChat.HttpFailure e){quota.failure(p,e.status,System.currentTimeMillis());if(!FreePolicy.fallback(e.status))throw e;}
 catch(java.net.SocketTimeoutException|java.net.ConnectException|JSONException|IllegalArgumentException e){continue;}
 }
 throw new java.io.IOException("Sin proveedor disponible");
 }
}
