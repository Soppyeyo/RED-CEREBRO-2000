package mx.redcerebro.jarvis;
import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;
public final class NexusSmokeRunner extends Instrumentation {
 @Override public void onCreate(Bundle args){super.onCreate(args);start();}
 private static void check(boolean value,String label){if(!value)throw new AssertionError(label);}
 @Override public void onStart(){
  Bundle result=new Bundle();MainActivity activity=null;
  try{
   Intent launch=new Intent(getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   activity=(MainActivity)startActivitySync(launch);waitForIdleSync();
   MainActivity a=activity;
   runOnMainSync(()->{a.voice=false;a.chat("12% de 12000");check(a.status.getText().toString().contains("1440"),"Cálculo en interfaz");});
   ByteArrayOutputStream pdf=new ByteArrayOutputStream();
   PdfExport.write("Prueba de PDF · México",pdf);
   byte[] pdfBytes=pdf.toByteArray();
   check(pdfBytes.length>100&&new String(pdfBytes,0,5,java.nio.charset.StandardCharsets.US_ASCII).equals("%PDF-"),"PDF en Android");
   MemoryVault vault=new MemoryVault(getTargetContext());Agenda agenda=new Agenda();agenda.add("Prueba privada");agenda.toggle(0);
   check(Agenda.decode(vault.openDraft(vault.sealDraft(agenda.encode()))).tasks().get(0).done(),"Agenda cifrada");
   check(DocumentReader.docx(new ByteArrayInputStream(OfficeExport.docx("México & texto"))).contains("México & texto"),"Lectura Word en Android");
   check(OfficeReader.xlsx(new ByteArrayInputStream(OfficeExport.xlsx("México\t125"))).contains("125"),"Lectura Excel en Android");
   try(InputStream t=getTargetContext().getAssets().open("nexus-presentation.pptx")){
    byte[] slides=SlideExport.create("Una presentación",t);
    check(slides.length>1000,"PowerPoint en Android");
    check(OfficeReader.pptx(new ByteArrayInputStream(slides)).contains("Una presentación"),"Lectura PowerPoint en Android");
   }
   File image=File.createTempFile("ocr-smoke",".png",getTargetContext().getCacheDir());
   android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(1000,300,android.graphics.Bitmap.Config.ARGB_8888);
   try{
    android.graphics.Canvas canvas=new android.graphics.Canvas(bitmap);canvas.drawColor(android.graphics.Color.WHITE);
    android.graphics.Paint paint=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);paint.setColor(android.graphics.Color.BLACK);paint.setTextSize(100);paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
    canvas.drawText("NEXUS 1234",60,180,paint);
    try(OutputStream out=new FileOutputStream(image)){check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out),"Imagen OCR de prueba");}
    String detected=LocalVision.read(getTargetContext(),android.net.Uri.fromFile(image));
    check(detected.toUpperCase(java.util.Locale.ROOT).contains("NEXUS")&&detected.contains("1234"),"OCR en Android");
   }finally{bitmap.recycle();image.delete();}
   runOnMainSync(a::finish);result.putString("stream","\nNEXUS_SMOKE_OK\n");finish(Activity.RESULT_OK,result);
  }catch(Throwable ex){result.putString("stream","\nNEXUS_SMOKE_FAIL: "+ex+"\n");finish(Activity.RESULT_CANCELED,result);}
 }
}
