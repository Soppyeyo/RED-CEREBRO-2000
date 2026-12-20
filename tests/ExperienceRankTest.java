package mx.redcerebro.jarvis;
import java.util.*;
public class ExperienceRankTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
 check(ExperienceRank.score("Configurar micrófono","configurar microfono")==2);
 check(ExperienceRank.score("configurar microfono android","configurar microfono")>0);
 check(ExperienceRank.score("configurar correo","configurar microfono")==0);
 check(ExperienceRank.score(null,"a")==0);
 List<ExperienceRank.Match> m=new ArrayList<>();
 for(int i=0;i<5;i++)ExperienceRank.offer(m,new Experience("configurar microfono android","pasos","falló",false),"configurar microfono");
 check(m.size()==3);
 ExperienceRank.offer(m,new Experience("configurar microfono","pasos","funcionó",true),"configurar microfono");
 check(m.get(0).score()==2);
 check(ExperienceRank.render(m).contains("Fallo reportado"));
 check(ExperienceRank.render(new ArrayList<>())==null);
 System.out.println("8 pruebas OK");
 }
}
