package mx.redcerebro.jarvis;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;
public class DocumentReaderTest{
 static void check(boolean v){if(!v)throw new AssertionError();}
 static byte[] pack(String xml)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();try(ZipOutputStream z=new ZipOutputStream(b)){z.putNextEntry(new ZipEntry("word/document.xml"));z.write(xml.getBytes(StandardCharsets.UTF_8));z.closeEntry();}return b.toByteArray();}
 public static void main(String[] args)throws Exception{
 check(DocumentReader.text(new ByteArrayInputStream("\ufeffMéxico\t123".getBytes(StandardCharsets.UTF_8))).equals("México\t123"));
 check(DocumentReader.docx(new ByteArrayInputStream(OfficeExport.docx("México & <texto>\nSegunda línea"))).equals("México & <texto>\nSegunda línea\n"));
 try{DocumentReader.text(new ByteArrayInputStream(new byte[]{(byte)0xff}));throw new AssertionError();}catch(IOException expected){}
 try{DocumentReader.text(new ByteArrayInputStream(new byte[400001]));throw new AssertionError();}catch(IOException expected){}
 try{DocumentReader.docx(new ByteArrayInputStream(pack("<!DOCTYPE x [<!ENTITY e SYSTEM 'file:///etc/passwd'>]><x>&e;</x>")));throw new AssertionError();}catch(IOException expected){}
 try{DocumentReader.docx(new ByteArrayInputStream(pack("a".repeat(2000001))));throw new AssertionError();}catch(IOException expected){}
 System.out.println("DocumentReader OK");
 }
}
