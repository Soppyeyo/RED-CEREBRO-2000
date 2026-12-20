package mx.redcerebro.jarvis;
import java.io.*;
import java.security.*;
import java.util.function.BooleanSupplier;
public final class DeviceModelPolicy {
 public static final long MAX_BYTES=1536L*1024*1024, MIN_BYTES=1024*1024, RESERVE=256L*1024*1024;
 public static boolean canRun(long file,long available,boolean normal,boolean arm64){
  return normal&&arm64&&file>=MIN_BYTES&&file<=MAX_BYTES&&available>=1536L*1024*1024&&file<=available/2;
 }
 public static String copy(InputStream in,OutputStream out,long limit,BooleanSupplier cancelled)throws IOException{
  if(limit<MIN_BYTES||limit>MAX_BYTES)throw new IOException("Límite inválido");
  try{
   MessageDigest md=MessageDigest.getInstance("SHA-256");
   byte[] buf=new byte[65536];long total=0;
   for(int n;(n=in.read(buf))!=-1;){
    if(cancelled.getAsBoolean())throw new IOException("Cancelado");
    if(n==0)continue;
    if(total>limit-n)throw new IOException("Modelo demasiado grande");
    total+=n;out.write(buf,0,n);md.update(buf,0,n);
   }
   if(total<MIN_BYTES||cancelled.getAsBoolean())throw new IOException("Modelo incompleto");
   StringBuilder hex=new StringBuilder(64);for(byte b:md.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
   return hex.toString();
  }catch(NoSuchAlgorithmException e){throw new IOException(e);}
 }
 public static String prompt(String text){
  if(text==null||text.isBlank()||text.length()>1800)throw new IllegalArgumentException("Consulta local: máximo 1800 caracteres");
  return text.trim();
 }
}
