import mx.redcerebro.jarvis.ConversationContext;
public class ConversationClipTest {public static void main(String[] args){
if(!ConversationContext.clip("abc",2).equals("ab"))throw new AssertionError();
if(!ConversationContext.clip("a😀b",2).equals("a"))throw new AssertionError();
if(!ConversationContext.clip("a😀b",3).equals("a😀"))throw new AssertionError();
if(!ConversationContext.clip("abc",5).equals("abc"))throw new AssertionError();
System.out.println("4 pruebas de recorte Unicode OK");
}}