package mx.redcerebro.jarvis;
import java.io.*;
import java.nio.*;
import java.nio.charset.*;
import java.util.zip.*;
import javax.xml.parsers.SAXParserFactory;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;
/** Read only selected UTF-8 text and DOCX body, no external resources. */
public final class DocumentReader {
 private static final int MAX=100000, ZIP_MAX=2000000;
 private static byte[] bounded(InputStream in,int limit)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(b.size()+n>limit)throw new IOException("Archivo demasiado grande");b.write(buf,0,n);}return b.toByteArray();}
 public static String text(InputStream in)throws IOException{byte[] b=bounded(in,400000);String s=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(b)).toString();if(s.startsWith("\ufeff"))s=s.substring(1);return check(s);}
 private static String check(String s)throws IOException{if(s.trim().isEmpty()||s.length()>MAX||s.indexOf('\0')>=0)throw new IOException("Texto vacío, binario o demasiado largo");return s;}
 public static String docx(InputStream in)throws Exception{
  byte[] xml=null;int total=0,count=0;
  try(ZipInputStream z=new ZipInputStream(in)){ZipEntry e;while((e=z.getNextEntry())!=null){if(++count>128)throw new IOException("Demasiadas partes");byte[] b=bounded(z,ZIP_MAX-total);total+=b.length;if("word/document.xml".equals(e.getName())){if(xml!=null)throw new IOException("Parte duplicada");xml=b;}}}
  if(xml==null)throw new IOException("Documento no compatible");
  String source=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(xml)).toString();
  if(source.startsWith("\ufeff"))source=source.substring(1);
  if(source.indexOf('\0')>=0||source.contains("<!DOCTYPE")||source.contains("<!ENTITY"))throw new IOException("DTD prohibida");
  SAXParserFactory f=SAXParserFactory.newInstance();f.setNamespaceAware(true);
  for(String feature:new String[]{"http://apache.org/xml/features/disallow-doctype-decl","http://xml.org/sax/features/external-general-entities","http://xml.org/sax/features/external-parameter-entities"}){try{f.setFeature(feature,feature.endsWith("disallow-doctype-decl"));}catch(SAXNotRecognizedException|SAXNotSupportedException ignored){/* DTD rejected before parsing; resolver rejects external resources. */}}
  XMLReader reader=f.newSAXParser().getXMLReader();StringBuilder out=new StringBuilder();
  reader.setEntityResolver((publicId,systemId)->{throw new SAXException("Entidad externa prohibida");});
  reader.setContentHandler(new DefaultHandler(){boolean text=false;final String W="http://schemas.openxmlformats.org/wordprocessingml/2006/main";
   void append(String s)throws SAXException{if(out.length()+s.length()>MAX)throw new SAXException("Texto demasiado largo");out.append(s);}
   public void startElement(String uri,String local,String q,Attributes a)throws SAXException{if(W.equals(uri)){if("t".equals(local))text=true;else if("tab".equals(local))append("\t");else if("br".equals(local))append("\n");}}
   public void endElement(String uri,String local,String q)throws SAXException{if(W.equals(uri)){if("t".equals(local))text=false;else if("p".equals(local))append("\n");}}
   public void characters(char[] ch,int start,int len)throws SAXException{if(text)append(new String(ch,start,len));}
  });reader.parse(new InputSource(new StringReader(source)));return check(out.toString());
 }
}
