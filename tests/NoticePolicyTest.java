package mx.redcerebro.jarvis;
public class NoticePolicyTest {
 public static void main(String[] args){
 if(!NoticePolicy.allowed(true,false,true,false,false,false))throw new AssertionError();
 if(NoticePolicy.allowed(true,true,true,false,false,false))throw new AssertionError();
 if(!NoticePolicy.sensitive("Tu clave\n123456"))throw new AssertionError();
 if(!NoticePolicy.sensitive("verification code"))throw new AssertionError();
 if(NoticePolicy.sensitive("Hola, nos vemos"))throw new AssertionError();
 if(NoticePolicy.clean("x".repeat(400)).length()!=300)throw new AssertionError();
 System.out.println("6 pruebas NoticePolicy OK");
 }
}