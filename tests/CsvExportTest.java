package mx.redcerebro.jarvis;
import java.nio.charset.StandardCharsets;
public class CsvExportTest {
 static void eq(String input,String expected){
 String actual=new String(LocalDocument.csv(input),StandardCharsets.UTF_8);
 if(!actual.equals(expected))throw new AssertionError(actual);
 }
 public static void main(String[] args){
 eq("a\tb","\"a\",\"b\"\r\n");
 eq("a\"b","\"a\"\"b\"\r\n");
 eq("=1+1\t @SUM(1)","\"'=1+1\",\"' @SUM(1)\"\r\n");
 eq("México\n2","\"México\"\r\n\"2\"\r\n");
 eq("a\t","\"a\",\"\"\r\n");
 System.out.println("CsvExportTest OK");
 }
}
