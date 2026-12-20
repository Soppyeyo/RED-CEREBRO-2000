package mx.redcerebro.jarvis;
import android.content.Intent;
import android.os.*;
import android.speech.*;
import java.util.*;
import java.util.function.Consumer;
final class ForegroundVoice {
 private final MainActivity activity; private final Consumer<String> command; private final Consumer<String> status;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private SpeechRecognizer recognizer; private boolean active; private boolean conversational; private int failures;
 ForegroundVoice(MainActivity a,Consumer<String> c,Consumer<String> s){activity=a;command=c;status=s;}
 boolean active(){return active;}
 void start(){start(false);}
 void start(boolean conversation){
 if(active)return; conversational=conversation;
 if(Build.VERSION.SDK_INT<31||!SpeechRecognizer.isOnDeviceRecognitionAvailable(activity)){status.accept("Reconocimiento local continuo no disponible en este dispositivo.");return;}
 try{recognizer=SpeechRecognizer.createOnDeviceSpeechRecognizer(activity);active=true;failures=0;
 recognizer.setRecognitionListener(new RecognitionListener(){
 public void onReadyForSpeech(Bundle b){status.accept(conversational?"Escuchando su siguiente instrucción…":"Escuchando: di Jarvis seguido de tu orden.");}
 public void onBeginningOfSpeech(){} public void onRmsChanged(float f){} public void onBufferReceived(byte[] b){} public void onEndOfSpeech(){}
 public void onPartialResults(Bundle b){} public void onEvent(int t,Bundle b){}
 public void onError(int e){if(!active)return;if(++failures>=5){stop();status.accept("Escucha detenida tras varios errores.");}else handler.postDelayed(()->listen(),1200);}
 public void onResults(Bundle b){if(!active)return;failures=0;ArrayList<String> words=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
 String text=words==null||words.isEmpty()?null:(conversational?words.get(0).trim():WakePhrase.command(words.get(0)));
 if(text!=null){stop();if(text.isEmpty())status.accept("Di Jarvis seguido de la orden en una sola frase. Reactiva la escucha.");else command.accept(text);}
 else handler.postDelayed(()->listen(),500);}
 });listen();}catch(Exception e){stop();status.accept("No se pudo iniciar el reconocimiento local.");}
 }
 private void listen(){if(!active||recognizer==null)return;try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"es-MX");i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);recognizer.startListening(i);}catch(Exception e){stop();status.accept("Escucha no disponible.");}}
 void stop(){active=false;handler.removeCallbacksAndMessages(null);if(recognizer!=null){recognizer.destroy();recognizer=null;}}
}
