package mx.redcerebro.jarvis;
public class CsvHardeningTest {
 public static void main(String[] args){
 for(String prefix:new String[]{" ","\u00a0","\ufeff","\u0001","\u2007"}){
 String result=new String(LocalDocument.csv(prefix+"=1+1"),java.nio.charset.StandardCharsets.UTF_8);
 if(!result.startsWith("\"'"))throw new AssertionError(result);
 }
 System.out.println("CsvHardening: 5 OK");
 }
}
