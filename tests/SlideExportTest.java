package mx.redcerebro.jarvis;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
import java.util.*;
public class SlideExportTest{
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args)throws Exception{
 String text="México & <texto> 🧠\n"+"Fila de prueba\n".repeat(20)+"__JARVIS_PAGE__";
 check(SlideExport.pages(text).size()==3);
 byte[] data=SlideExport.create(text,Files.newInputStream(Path.of("app/src/main/assets/nexus-presentation.pptx")));
 Set<String> names=new HashSet<>();try(ZipInputStream z=new ZipInputStream(new ByteArrayInputStream(data))){ZipEntry e;while((e=z.getNextEntry())!=null){check(names.add(e.getName()));if(e.getName().equals("ppt/slides/slide1.xml")){String xml=new String(z.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);check(xml.contains("México &amp; &lt;texto&gt;"));}}}
 check(names.contains("ppt/slides/slide3.xml"));check(names.contains("ppt/slides/_rels/slide3.xml.rels"));
 try{SlideExport.pages("x\n".repeat(601));throw new AssertionError();}catch(IllegalArgumentException expected){}
 if(args.length>0)Files.write(Path.of(args[0]),data);
 System.out.println("SlideExport OK");
 }
}
