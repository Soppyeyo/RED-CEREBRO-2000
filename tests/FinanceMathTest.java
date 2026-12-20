package mx.redcerebro.jarvis;
public class FinanceMathTest {
 public static void main(String[] args){
 String[][] cases={{"12% de 12000","Señor, el resultado es 1440."},{"Jarvis, cuánto es 59% de $13000 pesos?","Señor, el resultado es 7670."},{"0.1% de 0.1","Señor, el resultado es 0.0001."},{"0% de 100","Señor, el resultado es 0."},{"12% de 10 mañana",null},{"hola",null}};
 for(String[] c:cases)if(!java.util.Objects.equals(FinanceMath.answer(c[0]),c[1]))throw new AssertionError(c[0]);
 System.out.println("FinanceMath: 6 OK");
 }
}
