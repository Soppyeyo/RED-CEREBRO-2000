import mx.redcerebro.jarvis.LocalMath;
public class LocalMathTest {
 public static void main(String[] args){
 String[][] cases={{"calcula 2+3*4","14."},{"calcula (2+3)*4","20."},{"Jarvis, cuánto es -2*3","-6."},{"calcula 1/0","no es válida"},{"calcula 2..3","no es válida"},{"calcula 0.5+0.25","0.75."}};
 for(String[] c:cases)if(!LocalMath.answer(c[0]).contains(c[1]))throw new AssertionError(c[0]);
 if(LocalMath.answer("calcula mi pensión")!=null||LocalMath.answer("hola")!=null)throw new AssertionError();
 System.out.println("8 pruebas OK");
 }
}
