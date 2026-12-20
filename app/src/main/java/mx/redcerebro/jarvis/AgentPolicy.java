package mx.redcerebro.jarvis;
public final class AgentPolicy {
 public static boolean allowed(String expected,String actual,String action,int steps){
 return expected!=null && !expected.isBlank() && expected.equals(actual) && steps>=0 && steps<20 && ("click".equals(action)||"type".equals(action)||"scroll".equals(action)||"done".equals(action));
 }
}