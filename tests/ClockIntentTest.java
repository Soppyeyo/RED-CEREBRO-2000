package mx.redcerebro.jarvis;
public class ClockIntentTest {
 public static void main(String[] args){
 String[][] cases={{"Jarvis, ¿qué hora es?","time"},{"¿Qué día es hoy?","date"},{"dime la hora","time"},{"Explica qué hora es en Tokio",null},{"No me digas la hora",null},{"fecha de hoy en Japón",null},{null,null}};
 for(String[] c:cases)if(!java.util.Objects.equals(LocalAssistant.clockIntent(c[0]),c[1]))throw new AssertionError(java.util.Arrays.toString(c));
 System.out.println("ClockIntentTest: 7 OK");
 }
}
