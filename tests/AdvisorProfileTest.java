import mx.redcerebro.jarvis.*;
public class AdvisorProfileTest {
 public static void main(String[] args){
 for(String q:new String[]{"¿Qué me sugieres?", "Jarvis, dame un consejo", "Ayúdame a decidir", "¿Qué me recomiendas para aprender Python?"}) check(TaskProfile.detect(q)==TaskProfile.Mode.ADVISOR);
 check(TaskProfile.detect("Hola")==TaskProfile.Mode.GENERAL);
 check(TaskProfile.instruction(TaskProfile.Mode.ADVISOR).contains("incertidumbres"));
 check(TaskProfile.instruction(TaskProfile.Mode.GENERAL).contains("no solicitado"));
 System.out.println("7 pruebas OK");
 }
 static void check(boolean x){if(!x)throw new AssertionError();}
}