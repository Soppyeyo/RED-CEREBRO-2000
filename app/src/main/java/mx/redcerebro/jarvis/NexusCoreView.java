package mx.redcerebro.jarvis;
import android.content.Context;
import android.graphics.*;
import android.view.View;
public final class NexusCoreView extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 public NexusCoreView(Context c){super(c);setContentDescription("Emblema visual JARVIS");}
 @Override protected void onDraw(Canvas c){super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y)*.78f;
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*.018f);
 for(int i=0;i<4;i++){p.setColor(i%2==0?0xff67e8f9:0xff24566a);float a=r*(1-i*.16f);c.drawCircle(x,y,a,p);}
 p.setStrokeWidth(r*.035f);p.setColor(0xff67e8f9);
 for(int i=0;i<8;i++){float a=r*1.12f;c.drawArc(x-a,y-a,x+a,y+a,i*45+4,24,false,p);}
 p.setStyle(Paint.Style.FILL);p.setColor(0xff86efac);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextSize(r*.23f);c.drawText("NEXUS",x,y+r*.08f,p);
 }
}