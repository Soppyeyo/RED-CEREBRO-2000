package mx.redcerebro.jarvis;
import android.app.*;
import android.content.*;
import android.os.*;
import android.service.notification.*;
import android.speech.tts.*;
import java.util.*;
public class NoticeReader extends NotificationListenerService {
 static volatile NoticeReader instance;
 private TextToSpeech tts;
 private boolean ready;
 private final Handler main=new Handler(Looper.getMainLooper());
 private final LinkedHashMap<String,String> seen=new LinkedHashMap<>();
 @Override public void onListenerConnected(){instance=this;main.post(()->{
 if(tts!=null)return;
 tts=new TextToSpeech(this,result->{if(result==TextToSpeech.SUCCESS&&tts!=null){
 for(Voice v:tts.getVoices()==null?Collections.<Voice>emptySet():tts.getVoices()){
 if(!v.isNetworkConnectionRequired()&&v.getLocale().getLanguage().equals("es")&&tts.setVoice(v)==TextToSpeech.SUCCESS){ready=true;break;}
 }
 }});
 });}
 @Override public void onNotificationPosted(StatusBarNotification sbn){main.post(()->read(sbn));}
 private void read(StatusBarNotification s){
 if(s==null||instance!=this||!ready||tts==null)return;
 Notification n=s.getNotification(); if(n==null||n.extras==null)return;
 android.content.SharedPreferences p=getSharedPreferences("notice_reader",MODE_PRIVATE);
 KeyguardManager k=getSystemService(KeyguardManager.class);
 if(!NoticePolicy.allowed(p.getBoolean("enabled",false),k==null||k.isDeviceLocked(),
 p.getStringSet("apps",Collections.emptySet()).contains(s.getPackageName()),
 n.visibility==Notification.VISIBILITY_SECRET||"otp".equals(n.category),
 s.isOngoing(),(n.flags&Notification.FLAG_GROUP_SUMMARY)!=0)||s.getPackageName().equals(getPackageName()))return;
 String title=NoticePolicy.clean(String.valueOf(n.extras.getCharSequence(Notification.EXTRA_TITLE,"")));
 String body=NoticePolicy.clean(String.valueOf(n.extras.getCharSequence(Notification.EXTRA_TEXT,"")));
 if(title.isEmpty()&&body.isEmpty())return;
 if(NoticePolicy.sensitive(title+" "+body))return;
 String text="Señor, nueva notificación. "+title+". "+body;
 if(text.equals(seen.get(s.getKey())))return;
 seen.put(s.getKey(),text);while(seen.size()>64)seen.remove(seen.keySet().iterator().next());
 tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"notice");
 }
 void stopReading(){main.post(()->{if(tts!=null)tts.stop();seen.clear();});}
 @Override public void onListenerDisconnected(){instance=null;stopReading();}
 @Override public void onDestroy(){instance=null;main.removeCallbacksAndMessages(null);if(tts!=null){tts.stop();tts.shutdown();tts=null;}super.onDestroy();}
}
