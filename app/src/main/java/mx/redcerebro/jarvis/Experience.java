package mx.redcerebro.jarvis;
import java.util.Locale;
public record Experience(String goal,String steps,String outcome,boolean success) {
 public Experience {
  goal=clean(goal,300);steps=clean(steps,8000);outcome=clean(outcome,2000);
 }
 private static String clean(String s,int max){if(s==null||s.trim().isEmpty()||s.length()>max)throw new IllegalArgumentException("Campo inválido");return s.trim();}
 public boolean matches(String q){return q!=null&&goal.toLowerCase(Locale.ROOT).equals(q.trim().toLowerCase(Locale.ROOT));}
 public String display(){return (success?"Éxito reportado":"Fallo reportado")+" — "+goal+"\nProcedimiento: "+steps+"\nResultado: "+outcome;}
}
