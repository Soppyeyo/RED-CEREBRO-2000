package mx.redcerebro.jarvis;
public class PrivateRecallTest {
 public static void main(String[] args){
 check("objetivos",PrivateRecall.name("Jarvis, consulta mi nota privada objetivos"));
 check("trabajo",PrivateRecall.name("Muestra la nota privada: trabajo"));
 check(null,PrivateRecall.name("Qué sabes de mis objetivos"));
 check(null,PrivateRecall.name("consulta mi nota pública trabajo"));
 check("",PrivateRecall.name("lee nota privada "+"x".repeat(81)));
 System.out.println("PrivateRecall: 5 pruebas OK");
 }
 static void check(String expected,String actual){if(!java.util.Objects.equals(expected,actual))throw new AssertionError(actual);}
}
