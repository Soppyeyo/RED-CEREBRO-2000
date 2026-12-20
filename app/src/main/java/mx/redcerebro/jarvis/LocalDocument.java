package mx.redcerebro.jarvis;
import java.nio.charset.StandardCharsets;
public final class LocalDocument {
 public static byte[] encode(String text){
 if(text==null||text.trim().isEmpty()||text.length()>100000)throw new IllegalArgumentException("Texto inválido");
 return text.getBytes(StandardCharsets.UTF_8);
 }
 public static byte[] csv(String text){
 encode(text);
 StringBuilder out=new StringBuilder();
 for(String line:text.split("\\R",-1)){
  String[] cells=line.split("\\t",-1);
  for(int i=0;i<cells.length;i++){
   if(i>0)out.append(',');
   String cell=cells[i];
   int start=0;while(start<cell.length()&&(Character.isWhitespace(cell.charAt(start))||Character.isSpaceChar(cell.charAt(start))||Character.isISOControl(cell.charAt(start))||cell.charAt(start)==0xfeff))start++;
   String trimmed=cell.substring(start);
   if(!trimmed.isEmpty() && "=+-@".indexOf(trimmed.charAt(0))>=0)cell="'"+cell;
   out.append('"').append(cell.replace("\"","\"\"")).append('"');
  }
  out.append("\r\n");
 }
 return out.toString().getBytes(StandardCharsets.UTF_8);
 }
 public static String searchUrl(String query){
 if(query==null||query.trim().isEmpty()||query.length()>1000)throw new IllegalArgumentException("Consulta inválida");
 return "https://www.google.com/search?q="+java.net.URLEncoder.encode(query.trim(),StandardCharsets.UTF_8);
 }
}
