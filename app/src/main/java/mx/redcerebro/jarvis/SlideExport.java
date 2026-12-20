package mx.redcerebro.jarvis;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;
/** Builds editable slides from a bundled, trusted, single-slide template. */
public final class SlideExport {
 private static final String REL="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide";
 private static final String CT="application/vnd.openxmlformats-officedocument.presentationml.slide+xml";
 private static final String SLIDE="ppt/slides/slide1.xml", SR="ppt/slides/_rels/slide1.xml.rels";
 private static String xml(String s){StringBuilder b=new StringBuilder();s.codePoints().forEach(c->{if(c==38)b.append("&amp;");else if(c==60)b.append("&lt;");else if(c==62)b.append("&gt;");else if(c>=32&&c<=0xd7ff||c>=0xe000&&c<=0xfffd||c>=0x10000&&c<=0x10ffff)b.appendCodePoint(c);});return b.toString();}
 static List<List<String>> pages(String text){LocalDocument.encode(text);List<String> lines=new ArrayList<>();
 for(String line:text.split("\\R",-1)){
  String s=line.replace("\t","    ");
  while(s.codePointCount(0,s.length())>68){int cut=s.offsetByCodePoints(0,68);int space=s.lastIndexOf(' ',cut-1);if(space>25)cut=space;lines.add(s.substring(0,cut));s=s.substring(cut);if(s.startsWith(" "))s=s.substring(1);}
  lines.add(s);
 }
 if(lines.size()>600)throw new IllegalArgumentException("Máximo 60 diapositivas");
 List<List<String>> pages=new ArrayList<>();for(int i=0;i<lines.size();i+=10)pages.add(new ArrayList<>(lines.subList(i,Math.min(i+10,lines.size()))));return pages;}
 private static String replace(String s,String from,String to)throws IOException{if(!s.contains(from))throw new IOException("Plantilla incompatible: "+from);return s.replace(from,to);}
 private static void put(ZipOutputStream z,String name,byte[] data)throws IOException{z.putNextEntry(new ZipEntry(name));z.write(data);z.closeEntry();}
 private static void put(ZipOutputStream z,String name,String text)throws IOException{put(z,name,text.getBytes(StandardCharsets.UTF_8));}
 public static byte[] create(String text,InputStream template)throws IOException{
  List<List<String>> pages=pages(text);Map<String,byte[]> parts=new LinkedHashMap<>();int total=0;
  try(ZipInputStream in=new ZipInputStream(template)){ZipEntry e;byte[] buf=new byte[8192];while((e=in.getNextEntry())!=null){if(e.isDirectory())continue;ByteArrayOutputStream b=new ByteArrayOutputStream();int n;while((n=in.read(buf))!=-1){total+=n;if(total>4000000)throw new IOException("Plantilla demasiado grande");b.write(buf,0,n);}if(parts.put(e.getName(),b.toByteArray())!=null)throw new IOException("Duplicado");}}
  String slide=take(parts,SLIDE), rel=take(parts,SR), pres=take(parts,"ppt/presentation.xml"), rels=take(parts,"ppt/_rels/presentation.xml.rels"), types=take(parts,"[Content_Types].xml");
  StringBuilder ids=new StringBuilder(), rr=new StringBuilder(), tt=new StringBuilder();
  for(int i=1;i<=pages.size();i++){ids.append("<p:sldId id=\"").append(255+i).append("\" r:id=\"rId").append(6+i).append("\"/>");if(i>1){rr.append("<Relationship Id=\"rId").append(6+i).append("\" Type=\"").append(REL).append("\" Target=\"slides/slide").append(i).append(".xml\"/>");tt.append("<Override PartName=\"/ppt/slides/slide").append(i).append(".xml\" ContentType=\"").append(CT).append("\"/>");}}
  pres=replace(pres,"<p:sldId id=\"256\" r:id=\"rId7\"/>",ids.toString()).replace("type=\"screen4x3\"","type=\"screen16x9\"");
  rels=replace(rels,"</Relationships>",rr+"</Relationships>");types=replace(types,"</Types>",tt+"</Types>");
  ByteArrayOutputStream out=new ByteArrayOutputStream();try(ZipOutputStream z=new ZipOutputStream(out)){for(Map.Entry<String,byte[]> e:parts.entrySet())put(z,e.getKey(),e.getValue());put(z,"ppt/presentation.xml",pres);put(z,"ppt/_rels/presentation.xml.rels",rels);put(z,"[Content_Types].xml",types);
  for(int i=0;i<pages.size();i++){StringJoiner body=new StringJoiner("</a:t></a:r><a:br/><a:r><a:t>");for(String line:pages.get(i))body.add(xml(line));String page=replace(slide,"__JARVIS_PAGE__","JARVIS  |  "+(i+1)+" / "+pages.size());page=replace(page,"__JARVIS_BODY__",body.toString());put(z,"ppt/slides/slide"+(i+1)+".xml",page);put(z,"ppt/slides/_rels/slide"+(i+1)+".xml.rels",rel);}}
  return out.toByteArray();
 }
 private static String take(Map<String,byte[]> parts,String key)throws IOException{byte[] b=parts.remove(key);if(b==null)throw new IOException("Falta "+key);return new String(b,StandardCharsets.UTF_8);}
}
