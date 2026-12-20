import mx.redcerebro.jarvis.*;
import java.util.*;
public class TaskProfileTest {
 public static void main(String[] a){
 check(TaskProfile.detect("Escribe código Python")==TaskProfile.Mode.CODER);
 check(TaskProfile.detect("Investiga las fuentes")==TaskProfile.Mode.RESEARCH);
 check(TaskProfile.detect("Organiza mi semana")==TaskProfile.Mode.PLANNER);
 check(TaskProfile.detect("Hola")==TaskProfile.Mode.GENERAL);
 check(TaskProfile.order(List.of("Gemini","Groq"),TaskProfile.Mode.CODER).equals(List.of("Groq","Gemini")));
 check(TaskProfile.order(List.of("Gemini"),TaskProfile.Mode.CODER).equals(List.of("Gemini")));
 check(TaskProfile.instruction(TaskProfile.Mode.RESEARCH).contains("No inventes fuentes"));
 System.out.println("7 pruebas OK");
 }
 static void check(boolean x){if(!x)throw new AssertionError();}
}
