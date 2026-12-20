import mx.redcerebro.jarvis.WakePhrase;
public class WakePhraseTest {public static void main(String[] args){
 String[][] cases={{"Jarvis, abre cámara","abre cámara"},{"JARVIS dime la hora","dime la hora"},{"jarvis",""},{"jarvisito abre",null},{"hola Jarvis abre",null},{"jarvis: alarma","alarma"},{null,null}};
 for(String[] c:cases)if(!java.util.Objects.equals(WakePhrase.command(c[0]),c[1]))throw new AssertionError(java.util.Arrays.toString(c));
 System.out.println("7 casos correctos");}}
