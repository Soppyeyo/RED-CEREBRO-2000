package mx.redcerebro.jarvis;
public class SemanticRecallTest {
 public static void main(String[] args){
  check(KnowledgeIndex.related("guardar archivo celular","almacenar fichero movil")==1);
  check(!KnowledgeIndex.exact("guardar archivo celular","almacenar fichero movil"));
  check(KnowledgeIndex.related("guardar archivo 12","almacenar fichero 13")==0);
  check(KnowledgeIndex.related("no borrar archivo","eliminar fichero")==0);
  check(KnowledgeIndex.related("telefono","celular")==0);
  check(ExperienceRank.score("guardar archivo celular","almacenar fichero movil")>=.7);
  System.out.println("SemanticRecallTest OK");
 }
 static void check(boolean b){if(!b)throw new AssertionError();}
}
