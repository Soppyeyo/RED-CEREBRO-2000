package mx.redcerebro.jarvis;
import java.io.*;
import java.nio.*;
import java.nio.charset.*;
import java.util.*;
import java.util.zip.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import org.xml.sax.InputSource;
/** Bounded OOXML text preview. Does not execute formulas, scripts or external links. */
public final class OfficeReader {
 private static final int MAX=100000, ZIP_MAX=8000000, PART_MAX=2000000;
 private static final String S="http://schemas.openxmlformats.org/spreadsheetml/2006/main", A="http://schemas.openxmlformats.org/drawingml/2006/main";
 private static Map<String,byte[]> parts(InputStream in,boolean sheet)throws IOException{
  Map<String,byte[]> result=new HashMap<>();int total=0,count=0;
  try(ZipInputStream z=new ZipInputStream(in)){ZipEntry e;byte[] buf=new byte[8192];
   while((e=z.getNextEntry())!=null){
    if(++count>512)throw new IOException("Demasiadas partes");
    String n=e.getName();boolean keep=sheet?(n.equals("xl/sharedStrings.xml")||n.matches("xl/worksheets/sheet[1-9][0-9]{0,5}\\.xml")):n.matches("ppt/slides/slide[1-9][0-9]{0,5}\\.xml");
    ByteArrayOutputStream b=keep?new ByteArrayOutputStream():null;int k;
    while((k=z.read(buf))!=-1){if(k>ZIP_MAX-total)throw new IOException("Archivo demasiado grande");total+=k;if(keep){if(k>PART_MAX-b.size())throw new IOException("Parte demasiado grande");b.write(buf,0,k);}}
    if(keep&&result.put(n,b.toByteArray())!=null)throw new IOException("Parte duplicada");
   }
  }return result;
 }
 private static Document parse(byte[] bytes)throws Exception{
  String text=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
  if(text.startsWith("\ufeff"))text=text.substring(1);
  if(text.indexOf('\0')>=0||text.contains("<!DOCTYPE")||text.contains("<!ENTITY"))throw new IOException("DTD prohibida");
  DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();f.setNamespaceAware(true);
  for(String feature:new String[]{"http://apache.org/xml/features/disallow-doctype-decl","http://xml.org/sax/features/external-general-entities","http://xml.org/sax/features/external-parameter-entities"}){
   try{f.setFeature(feature,feature.endsWith("disallow-doctype-decl"));}catch(javax.xml.parsers.ParserConfigurationException ignored){}
  }
  f.setExpandEntityReferences(false);
  javax.xml.parsers.DocumentBuilder b=f.newDocumentBuilder();
  b.setEntityResolver((pub,sys)->{throw new org.xml.sax.SAXException("Entidad externa prohibida");});
  return b.parse(new InputSource(new StringReader(text)));
 }
 private static void add(StringBuilder b,String s)throws IOException{if(s.length()>MAX-b.length())throw new IOException("Texto demasiado largo");b.append(s);}
 private static String first(Element e,String ns,String tag){NodeList nodes=e.getElementsByTagNameNS(ns,tag);return nodes.getLength()==0?"":nodes.item(0).getTextContent();}
 private static String all(Element e,String ns,String tag)throws IOException{StringBuilder b=new StringBuilder();NodeList nodes=e.getElementsByTagNameNS(ns,tag);for(int i=0;i<nodes.getLength();i++)add(b,nodes.item(i).getTextContent());return b.toString();}
 private static List<String> ordered(Map<String,byte[]> p,String prefix){
  List<String> names=new ArrayList<>();for(String n:p.keySet())if(n.startsWith(prefix))names.add(n);
  names.sort(Comparator.comparingInt(n->Integer.parseInt(n.substring(prefix.length(),n.length()-4))));return names;
 }
 public static String xlsx(InputStream in)throws Exception{
  Map<String,byte[]> p=parts(in,true);List<String> names=ordered(p,"xl/worksheets/sheet");if(names.isEmpty())throw new IOException("Sin hojas compatibles");
  List<String> shared=new ArrayList<>();int sharedChars=0;
  if(p.containsKey("xl/sharedStrings.xml")){
   NodeList si=parse(p.get("xl/sharedStrings.xml")).getElementsByTagNameNS(S,"si");
   if(si.getLength()>20000)throw new IOException("Demasiadas cadenas");
   for(int i=0;i<si.getLength();i++){String v=all((Element)si.item(i),S,"t");sharedChars+=v.length();if(sharedChars>MAX)throw new IOException("Cadenas demasiado largas");shared.add(v);}
  }
  StringBuilder out=new StringBuilder();
  for(String n:names){
   add(out,"Hoja interna "+n.substring("xl/worksheets/sheet".length(),n.length()-4)+"\n");
   NodeList rows=parse(p.get(n)).getElementsByTagNameNS(S,"row");
   for(int i=0;i<rows.getLength();i++){
    NodeList cells=((Element)rows.item(i)).getElementsByTagNameNS(S,"c");
    for(int j=0;j<cells.getLength();j++){
     Element cell=(Element)cells.item(j);String v=first(cell,S,"v"),type=cell.getAttribute("t");
     if("inlineStr".equals(type))v=all(cell,S,"t");
     else if("s".equals(type)){int idx;try{idx=Integer.parseInt(v);}catch(NumberFormatException e){throw new IOException("Índice inválido",e);}if(idx<0||idx>=shared.size())throw new IOException("Índice inválido");v=shared.get(idx);}
     else if("b".equals(type))v="1".equals(v)?"VERDADERO":"FALSO";
     if(cell.getElementsByTagNameNS(S,"f").getLength()>0)v=v.isEmpty()?"[Fórmula sin valor guardado]":v+" [valor guardado]";
     if(j>0)add(out,"\t");String ref=cell.getAttribute("r");if(!ref.isEmpty())add(out,ref+": ");add(out,v);
    }add(out,"\n");
   }add(out,"\n");
  }return out.toString();
 }
 public static String pptx(InputStream in)throws Exception{
  Map<String,byte[]> p=parts(in,false);List<String> names=ordered(p,"ppt/slides/slide");if(names.isEmpty())throw new IOException("Sin diapositivas compatibles");
  StringBuilder out=new StringBuilder();
  for(String n:names){
   add(out,"Diapositiva interna "+n.substring("ppt/slides/slide".length(),n.length()-4)+"\n");
   NodeList paragraphs=parse(p.get(n)).getElementsByTagNameNS(A,"p");
   for(int i=0;i<paragraphs.getLength();i++){String v=all((Element)paragraphs.item(i),A,"t");if(!v.isEmpty()){add(out,v);add(out,"\n");}}
   add(out,"\n");
  }return out.toString();
 }
}
