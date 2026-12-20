package mx.redcerebro.jarvis;
public class KnowledgeSafetyTest {
 public static void main(String[] args){
  check(!KnowledgeIndex.exact("tasa 1.5","tasa 1,5"));
  check(!KnowledgeIndex.exact("saldo -100","saldo 100"));
  check(KnowledgeIndex.score("pension modalidad 40","pension modalidad 41")==0);
  check(KnowledgeIndex.score("activar copia de seguridad","no activar copia de seguridad")==0);
  check(KnowledgeIndex.score("pension sin semanas","pension con semanas")==0);
  check(KnowledgeIndex.exact("¿Qué es AFORE?","que es afore"));
  System.out.println("6 tests OK");
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
}
