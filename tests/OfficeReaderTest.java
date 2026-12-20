package mx.redcerebro.jarvis;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;
public class OfficeReaderTest{
 static void check(boolean v){if(!v)throw new AssertionError();}
 static byte[] pack(String... parts)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();try(ZipOutputStream z=new ZipOutputStream(b)){for(int i=0;i<parts.length;i+=2){z.putNextEntry(new ZipEntry(parts[i]));z.write(parts[i+1].getBytes(StandardCharsets.UTF_8));z.closeEntry();}}return b.toByteArray();}
 public static void main(String[] a)throws Exception{
 String x=OfficeReader.xlsx(new ByteArrayInputStream(OfficeExport.xlsx("México\t125\nTotal\t=1+1")));
 check(x.contains("México")&&x.contains("125")&&x.contains("=1+1")&&!x.contains("[valor guardado]"));
 String ns="http://schemas.openxmlformats.org/spreadsheetml/2006/main";
 String sheet="<worksheet xmlns='"+ns+"'><sheetData><row><c r='A1' t='s'><v>0</v></c><c r='B1'><f>2+2</f><v>4</v></c></row></sheetData></worksheet>";
 String shared="<sst xmlns='"+ns+"'><si><t>Hola</t></si></sst>";
 String result=OfficeReader.xlsx(new ByteArrayInputStream(pack("xl/worksheets/sheet1.xml",sheet,"xl/sharedStrings.xml",shared)));
 check(result.contains("A1: Hola")&&result.contains("B1: 4 [valor guardado]"));
 String slide="<p:sld xmlns:p='http://schemas.openxmlformats.org/presentationml/2006/main' xmlns:a='http://schemas.openxmlformats.org/drawingml/2006/main'><a:p><a:r><a:t>Texto &amp; México</a:t></a:r></a:p></p:sld>";
 String ppt=OfficeReader.pptx(new ByteArrayInputStream(pack("ppt/slides/slide10.xml",slide,"ppt/slides/slide2.xml",slide)));
 check(ppt.indexOf("interna 2")<ppt.indexOf("interna 10")&&ppt.contains("Texto & México"));
 try{OfficeReader.xlsx(new ByteArrayInputStream(pack("xl/worksheets/sheet1.xml","<!DOCTYPE x [<!ENTITY x SYSTEM 'file:///etc/passwd'>]><x>&x;</x>")));throw new AssertionError();}catch(IOException expected){}
 try{OfficeReader.pptx(new ByteArrayInputStream(pack("ppt/slides/slide1.xml","a".repeat(2000001))));throw new AssertionError();}catch(IOException expected){}
 try(InputStream template=new FileInputStream("app/src/main/assets/nexus-presentation.pptx")){
  check(OfficeReader.pptx(new ByteArrayInputStream(SlideExport.create("Presentación real México",template))).contains("Presentación real México"));
 }
 System.out.println("OfficeReader OK");
 }
}
