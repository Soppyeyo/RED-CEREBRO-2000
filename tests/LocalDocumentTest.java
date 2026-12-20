package mx.redcerebro.jarvis;
public class LocalDocumentTest {
 public static void main(String[] args){
 if(!new String(LocalDocument.encode("México 😀"),java.nio.charset.StandardCharsets.UTF_8).equals("México 😀"))throw new AssertionError();
 if(!LocalDocument.searchUrl("a & b").equals("https://www.google.com/search?q=a+%26+b"))throw new AssertionError();
 try{LocalDocument.encode(" ");throw new AssertionError();}catch(IllegalArgumentException expected){}
 try{LocalDocument.searchUrl("");throw new AssertionError();}catch(IllegalArgumentException expected){}
 System.out.println("LocalDocument: 4 OK");
 }
}
