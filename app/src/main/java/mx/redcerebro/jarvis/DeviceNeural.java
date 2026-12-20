package mx.redcerebro.jarvis;
import android.app.ActivityManager;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import java.io.*;
import java.nio.file.*;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;
final class DeviceNeural {
 private static final AtomicBoolean busy=new AtomicBoolean();
 static boolean available(){return DeviceBackend.available()&&Arrays.asList(Build.SUPPORTED_64_BIT_ABIS).contains("arm64-v8a");}
 static File file(Context c){return new File(c.getNoBackupFilesDir(),"nexus-model.litertlm");}
 static boolean installed(Context c){long n=file(c).length();return n>=DeviceModelPolicy.MIN_BYTES&&n<=DeviceModelPolicy.MAX_BYTES;}
 static String importModel(Context c,Uri uri,BooleanSupplier cancel)throws Exception{
  if(!available()||!busy.compareAndSet(false,true))throw new IOException("Motor no disponible u ocupado");
  File tmp=new File(c.getNoBackupFilesDir(),"nexus-model.part");
  try{
   long max=Math.min(DeviceModelPolicy.MAX_BYTES,c.getNoBackupFilesDir().getUsableSpace()-DeviceModelPolicy.RESERVE);
   String digest;
   try(InputStream in=c.getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(tmp)){
    if(in==null)throw new IOException("Archivo no disponible");
    digest=DeviceModelPolicy.copy(in,out,max,cancel);out.getFD().sync();
   }
   if(cancel.getAsBoolean())throw new IOException("Cancelado");
   Files.move(tmp.toPath(),file(c).toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
   return digest;
  }finally{tmp.delete();busy.set(false);}
 }
 static void remove(Context c)throws IOException{
  if(!busy.compareAndSet(false,true))throw new IOException("Motor ocupado");
  try{Files.deleteIfExists(file(c).toPath());}finally{busy.set(false);}
 }
 static String answer(Context c,String question,String instruction)throws Exception{
  String prompt=DeviceModelPolicy.prompt(question);
  if(!available()||!busy.compareAndSet(false,true))throw new IOException("Motor no disponible u ocupado");
  try{
   ActivityManager am=(ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE);
   ActivityManager.MemoryInfo info=new ActivityManager.MemoryInfo();if(am==null)throw new IOException("RAM desconocida");am.getMemoryInfo(info);
   if(!DeviceModelPolicy.canRun(file(c).length(),info.availMem,ResourceMonitor.mode(c)==ResourcePolicy.Mode.NORMAL,true))throw new IOException("Recursos insuficientes o modelo ausente");
   String result=DeviceBackend.generate(file(c).getAbsolutePath(),instruction,prompt);
   if(result==null||result.isBlank())throw new IOException("Respuesta vacía");
   return ConversationContext.clip(result.trim(),12000);
  }finally{busy.set(false);}
 }
}
