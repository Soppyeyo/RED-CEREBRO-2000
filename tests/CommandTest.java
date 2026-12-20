import mx.redcerebro.jarvis.Command;
public class CommandTest {
 public static void main(String[] args){
 String[][] cases={{"Jarvis, abre Cámara","open","Cámara",""},{"manda SMS a Ana: Hola","sms","Ana","Hola"},{"envía un sms a +521234567890: Hola","sms","+521234567890","Hola"},{"no abras Cámara","unknown","",""},{"manda SMS a Ana","unknown","",""},{"","unknown","",""}};
 for(String[] c:cases){Command x=Command.parse(c[0]);if(!x.type().equals(c[1])||!x.target().equals(c[2])||!x.body().equals(c[3]))throw new AssertionError(c[0]);}
 System.out.println("6 pruebas correctas");
 }
}
