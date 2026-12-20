package mx.redcerebro.jarvis;
public final class DeviceConversationTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  DeviceConversation d=new DeviceConversation();
  check(d.prompt(" Hola ",false).equals("Hola"));
  d.remember("Me llamo Alfredo","Entendido");
  check(d.prompt("¿Cómo me llamo?",false).contains("Me llamo Alfredo"));
  check(d.prompt("Nueva pregunta",true).equals("Nueva pregunta"));
  d.remember("Segundo turno","Respuesta");d.remember("Tercer turno","Respuesta");
  check(!d.display().contains("Me llamo Alfredo"));
  check(d.display().contains("Segundo turno")&&d.display().contains("Tercer turno"));
  check(d.prompt("x".repeat(1800),false).equals("x".repeat(1800)));
  d.remember("q".repeat(1000),"a".repeat(1000));
  check(d.prompt("hola",false).length()<=1800);
  d.remember(null,"x");check(!d.display().contains("null"));
  d.clear();check(d.display().isEmpty());check(d.prompt("otra",false).equals("otra"));
  System.out.println("DeviceConversation: 10 checks OK");
 }
}
