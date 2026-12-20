package mx.redcerebro.jarvis;
import android.content.Context;
import android.graphics.*;
import android.media.ExifInterface;
import android.net.Uri;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.io.*;
/** Called on a worker; no image or OCR text is sent to a conversational provider. */
final class LocalVision {
 static String read(Context c,Uri uri)throws Exception{
  byte[] data;
  try(InputStream in=c.getContentResolver().openInputStream(uri)){
   if(in==null)throw new IOException("Imagen inaccesible");data=VisionLimits.read(in);
  }
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
  BitmapFactory.decodeByteArray(data,0,data.length,o);
  o.inSampleSize=VisionLimits.sample(o.outWidth,o.outHeight);o.inJustDecodeBounds=false;o.inPreferredConfig=Bitmap.Config.ARGB_8888;
  Bitmap bitmap=BitmapFactory.decodeByteArray(data,0,data.length,o);
  if(bitmap==null)throw new IOException("Imagen no compatible");
  Bitmap oriented=bitmap;
  try{
   int orientation=1;
   try{orientation=new ExifInterface(new ByteArrayInputStream(data)).getAttributeInt(ExifInterface.TAG_ORIENTATION,1);}catch(IOException ignored){}
   Matrix matrix=new Matrix();
   switch(orientation){
    case 2:matrix.setScale(-1,1);break;
    case 3:matrix.setRotate(180);break;
    case 4:matrix.setScale(1,-1);break;
    case 5:matrix.setRotate(90);matrix.postScale(-1,1);break;
    case 6:matrix.setRotate(90);break;
    case 7:matrix.setRotate(-90);matrix.postScale(-1,1);break;
    case 8:matrix.setRotate(-90);break;
   }
   if(!matrix.isIdentity())oriented=Bitmap.createBitmap(bitmap,0,0,bitmap.getWidth(),bitmap.getHeight(),matrix,true);
   if((long)oriented.getWidth()*oriented.getHeight()>VisionLimits.MAX_PIXELS)throw new IOException("Imagen demasiado grande");
   TextRecognizer recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
   try{
    String text=Tasks.await(recognizer.process(InputImage.fromBitmap(oriented,0))).getText();
    if(text.length()>100000)throw new IOException("Texto demasiado largo");
    return text;
   }finally{recognizer.close();}
  }finally{if(oriented!=bitmap)oriented.recycle();bitmap.recycle();}
 }
}
