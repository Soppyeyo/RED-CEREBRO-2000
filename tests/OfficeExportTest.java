package mx.redcerebro.jarvis;
import java.io.*;import java.util.zip.*;import java.nio.charset.StandardCharsets;
public class OfficeExportTest{
 public static void main(String[] args)throws Exception{
 String text="México & <texto>\n=1+1\tHola";
 for(boolean sheet:new boolean[]{false,true}){
 byte[] data=sheet?OfficeExport.xlsx(text):OfficeExport.docx(text);
 boolean found=false;
 try(ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(data))){for(ZipEntry e;(e=z.getNextEntry())!=null;){byte[] b=z.readAllBytes();javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new ByteArrayInputStream(b));if(e.getName().equals(sheet?"xl/worksheets/sheet1.xml":"word/document.xml")){String x=new String(b,StandardCharsets.UTF_8);if(!x.contains("México &amp; &lt;texto&gt;")||!x.contains("=1+1")||(sheet&&(!x.contains("B2")||x.contains("<f>"))))throw new AssertionError(x);found=true;}}}
 if(!found)throw new AssertionError("missing document");
 }
 System.out.println("OfficeExport OK");
 }
}
