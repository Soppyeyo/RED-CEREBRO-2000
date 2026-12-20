package mx.redcerebro.jarvis;
public class RecallIntentTest {
 public static void main(String[] args){
 String[][] cases={{"Jarvis, recuerda el procedimiento para instalar Python","instalar Python"},{"Consulta mis experiencias sobre ventas","ventas"},{"cómo lo hice antes para abrir cámara?","abrir cámara"},{"Busca experiencias: clientes","clientes"},{"qué es una experiencia",null},{"recuerda el procedimiento",null},{"consulta experiencias de",null},{null,null}};
 for(String[] c:cases)if(!java.util.Objects.equals(RecallIntent.goal(c[0]),c[1]))throw new AssertionError(java.util.Arrays.toString(c)+" got "+RecallIntent.goal(c[0]));
 System.out.println("RecallIntent: 8 OK");
 }
}
