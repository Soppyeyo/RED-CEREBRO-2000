package mx.redcerebro.jarvis;
import java.io.*;
/** Bounded compressed images and decoded pixel count. */
public final class VisionLimits {
 public static final int MAX_BYTES=12*1024*1024, MAX_PIXELS=3000000, MAX_SIDE=2400;
 public static int sample(int w,int h){
  if(w<=0||h<=0||w>100000||h>100000)throw new IllegalArgumentException("Dimensiones inválidas");
  int n=1;
  while(((long)w+n-1)/n*((h+(long)n-1)/n)>MAX_PIXELS||((long)Math.max(w,h)+n-1)/n>MAX_SIDE)n*=2;
  return n;
 }
 public static byte[] read(InputStream in)throws IOException{
  ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
  while((n=in.read(buf))!=-1){if(n>MAX_BYTES-out.size())throw new IOException("Imagen demasiado grande");out.write(buf,0,n);}
  if(out.size()==0)throw new IOException("Imagen vacía");return out.toByteArray();
 }
}
