package mx.redcerebro.jarvis;
public class AnswerPolicyTest {
 public static void main(String[] args){
 if(!AnswerPolicy.useMemory("Explica la gravedad",false))throw new AssertionError();
 if(AnswerPolicy.useMemory("Explica la gravedad",true))throw new AssertionError();
 if(AnswerPolicy.useMemory("Investiga la gravedad",false))throw new AssertionError();
 if(AnswerPolicy.useMemory("Noticias de hoy",false))throw new AssertionError();
 if(AnswerPolicy.useMemory(null,false))throw new AssertionError();
 if(!AnswerPolicy.unavailable(true,false).contains("motor generativo"))throw new AssertionError();
 System.out.println("AnswerPolicyTest OK");
 }
}
