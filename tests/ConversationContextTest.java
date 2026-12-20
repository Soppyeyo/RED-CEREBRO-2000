import mx.redcerebro.jarvis.ConversationContext;
import java.util.*;
public class ConversationContextTest {
 public static void main(String[] args){
 if(!ConversationContext.build(List.of(),"hola").equals("hola"))throw new AssertionError();
 String s=ConversationContext.build(List.of("viejo","reciente"),"ahora");
 if(!s.contains("viejo")||!s.endsWith("Usuario: ahora"))throw new AssertionError();
 s=ConversationContext.build(List.of("x".repeat(8000),"reciente"),"ahora");
 if(s.length()>8000||!s.contains("reciente"))throw new AssertionError();
 System.out.println("3 pruebas OK");
 }
}
