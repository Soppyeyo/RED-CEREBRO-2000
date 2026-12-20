import mx.redcerebro.jarvis.LearningPolicy;
public class LearningPolicyTest {
 public static void main(String[] args){
 String[] blocked={"precio hoy","continúa","qué clima hace","explica eso","noticias recientes","mañana"};
 for(String q:blocked)if(LearningPolicy.reusable(q))throw new AssertionError(q);
 if(!LearningPolicy.reusable("Qué es una AFORE"))throw new AssertionError();
 if(LearningPolicy.canSave("Qué es una AFORE",""))throw new AssertionError();
 if(!LearningPolicy.canSave("Qué es una AFORE","Una administradora"))throw new AssertionError();
 System.out.println("9 checks passed");
 }
}