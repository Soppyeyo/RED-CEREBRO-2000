package mx.redcerebro.jarvis;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.text.*;
import java.io.*;
public final class PdfExport {
 public static void write(String text, OutputStream out) throws IOException {
  LocalDocument.encode(text);
  TextPaint paint=new TextPaint(Paint.ANTI_ALIAS_FLAG);
  paint.setColor(Color.BLACK); paint.setTextSize(12);
  StaticLayout layout=StaticLayout.Builder.obtain(text,0,text.length(),paint,515).setIncludePad(false).setBreakStrategy(0).build();
  PdfDocument doc=new PdfDocument();
  try {
   int line=0,page=1;
   while(line<layout.getLineCount()){
    int top=layout.getLineTop(line),end=line+1;
    while(end<layout.getLineCount() && layout.getLineTop(end+1)-top<=740)end++;
    PdfDocument.Page pg=doc.startPage(new PdfDocument.PageInfo.Builder(595,842,page).create());
    Canvas c=pg.getCanvas();
    Paint header=new Paint(Paint.ANTI_ALIAS_FLAG);header.setColor(Color.DKGRAY);header.setTextSize(10);
    c.drawText("RED CEREBRO 2000 | JARVIS",40,25,header);
    c.drawText("Página "+page,40,817,header);
    c.save();c.clipRect(40,45,555,45+layout.getLineTop(end)-top);c.translate(40,45-top);layout.draw(c);c.restore();
    doc.finishPage(pg);line=end;page++;
   }
   doc.writeTo(out);
  } finally {
   doc.close();
  }
 }
}
