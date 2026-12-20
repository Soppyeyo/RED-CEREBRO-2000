package mx.redcerebro.jarvis;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.database.Cursor;
import android.provider.ContactsContract;
import android.net.Uri;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.graphics.Color;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
 String lanEndpoint="",lanCredentials=""; String exportDraft=""; String lastQuestion="",lastAnswer=""; String lastDisplayedAnswer=""; ForegroundVoice wakeVoice; EditText input; TextView status; TextToSpeech tts; boolean voice=true; boolean control=false; Command pending; String cloudKey="", cloudModel="gemini-2.5-flash-lite", cloudProvider="Gemini"; boolean chatting=false; boolean freshAnswer=false; boolean continuous=false; boolean foreground=false; long speechSequence=0; String pendingSpeechId=""; volatile long chatGeneration=0; final Map<String,String[]> providers=new LinkedHashMap<>(); final ArrayDeque<String> history=new ArrayDeque<>(),lanHistory=new ArrayDeque<>();
 final java.util.concurrent.ThreadPoolExecutor chatWorker=new java.util.concurrent.ThreadPoolExecutor(1,1,0L,java.util.concurrent.TimeUnit.MILLISECONDS,new java.util.concurrent.LinkedBlockingQueue<Runnable>());
 boolean readingFile=false; boolean deviceMode=false;
 final DeviceConversation deviceConversation=new DeviceConversation();
 final int CYAN=0xff67e8f9;
 @Override public void onCreate(Bundle b){super.onCreate(b);
 if(b!=null){try{String sealed=b.getString("export_sealed","");if(!sealed.isEmpty())exportDraft=new MemoryVault(this).openDraft(sealed);}catch(Exception ignored){exportDraft="";}}
 android.content.SharedPreferences quotaPrefs=getSharedPreferences("quota_v1",MODE_PRIVATE);
 MobilePlanner.quota.attach(new Quota.Store(){public String read(){return quotaPrefs.getString("state","");}public boolean write(String value){return quotaPrefs.edit().putString("state",value).commit();}});
 LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(dp(20),dp(24),dp(20),dp(24)); l.setBackgroundColor(0xff040c15);
 ScrollView scroll=new ScrollView(this); scroll.addView(l); setContentView(scroll); scroll.setOnApplyWindowInsetsListener((v,insets)->{v.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());return insets;}); scroll.requestApplyInsets();
 TextView title=new TextView(this); title.setText("RED CEREBRO 2000\nJ A R V I S   /   NEXUS"); title.setTextColor(CYAN); title.setTextSize(24); title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0)); title.setLetterSpacing(.06f); l.addView(title);
 l.addView(new NexusCoreView(this),new LinearLayout.LayoutParams(-1,dp(190)));
 sectionLabel(l,"RESPUESTA DE JARVIS","Estado y respuesta actual");
 status=new TextView(this); status.setTextColor(0xff86efac); status.setTextSize(16); status.setPadding(dp(14),dp(12),dp(14),dp(12)); status.setBackground(panelStyle(0xff0b202c,0xff24566a)); status.setAccessibilityLiveRegion(android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE); status.setTextIsSelectable(true); status.setText("Sistema listo. Introduce una orden."); l.addView(status);
 sectionLabel(l,"CENTRO DE COMANDO","Escribe una pregunta o una orden");
 input=new EditText(this); input.setHint("Jarvis, abre Cámara"); input.setTextColor(Color.WHITE); input.setHintTextColor(0xff94a3b8); input.setPadding(dp(16),dp(12),dp(16),dp(12)); input.setBackground(panelStyle(0xff10202c,0xff24566a)); input.setMinHeight(dp(56)); LinearLayout.LayoutParams inputLp=new LinearLayout.LayoutParams(-1,-2);inputLp.topMargin=dp(16);l.addView(input,inputLp);
 button(l,"Ejecutar orden",()->execute(Command.parse(input.getText().toString())));
 button(l,"Conversar con JARVIS",()->chat(input.getText().toString()));
 Switch fresh=new Switch(this);fresh.setText("Respuesta nueva (sin reutilizar conocimientos)");fresh.setTextColor(CYAN);fresh.setOnCheckedChangeListener((v,checked)->freshAnswer=checked);l.addView(fresh);
 button(l,"Hablar con JARVIS",()->{stopContinuous();if(tts!=null)tts.stop();try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"es-MX");startActivityForResult(i,10);}catch(Exception e){say("Reconocimiento de voz no disponible.");}});
 button(l,"Conversación continua local (activar / detener)",()->{
 if(continuous){stopContinuous();status.setText("Conversación continua detenida.");return;}
 if(android.os.Build.VERSION.SDK_INT<31||!android.speech.SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){say("Reconocimiento local no disponible.");return;}
 if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},22);return;}
 startContinuous();
 });
 button(l,"Copiar respuesta",()->{android.content.ClipboardManager clipboard=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);clipboard.setPrimaryClip(ClipData.newPlainText("JARVIS",lastDisplayedAnswer.isEmpty()?status.getText():lastDisplayedAnswer));Toast.makeText(this,"Texto copiado",Toast.LENGTH_SHORT).show();});
 button(l,"Ver conversación",()->{
  String recent=deviceMode?deviceConversation.display():android.text.TextUtils.join("\n\n",lanEndpoint.isEmpty()?history:lanHistory);
  secureDialog(new AlertDialog.Builder(this).setTitle("Conversación reciente").setMessage(recent.isEmpty()?"Sin conversación reciente.":recent).setPositiveButton("Cerrar",null).create());
 });
 button(l,"Cancelar respuesta / voz",()->{stopContinuous();chatGeneration++;chatWorker.getQueue().clear();chatting=false;lastQuestion="";lastAnswer="";if(tts!=null)tts.stop();status.setText("Respuesta cancelada. Una consulta ya enviada puede consumir cuota.");});
 wakeVoice=new ForegroundVoice(this,cmd->{input.setText(cmd);execute(Command.parse(cmd));},msg->{status.setText(msg);if(msg.startsWith("Escucha detenida")||msg.startsWith("Escucha no disponible")||msg.startsWith("No se pudo iniciar")||msg.startsWith("Reconocimiento local continuo no disponible"))continuous=false;});
 button(l,"Escuchar palabra Jarvis (local)",()->{if(continuous){stopContinuous();status.setText("Conversación continua detenida.");return;}if(wakeVoice.active()){wakeVoice.stop();status.setText("Escucha detenida.");return;}if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},21);return;}if(tts!=null)tts.stop();wakeVoice.start();});
 LinearLayout main=l;
 sectionLabel(main,"CENTRO DE HERRAMIENTAS","Funciones disponibles · abre una categoría");
 l=toolSection(main,"01 · Productividad","Exportar respuestas, investigar y compartir archivos");
 button(l,"Exportar respuesta a archivo TXT",()->{
 String text=lastDisplayedAnswer;
 try{LocalDocument.encode(text);exportDraft=text;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/plain");i.putExtra(Intent.EXTRA_TITLE,"JARVIS-respuesta.txt");startActivityForResult(i,31);}catch(Exception e){exportDraft="";say("No hay respuesta exportable o no se pudo abrir el selector.");}
 });
 button(l,"Exportar respuesta a PDF",()->{
 String text=lastDisplayedAnswer;
 try{LocalDocument.encode(text);exportDraft=text;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/pdf");i.putExtra(Intent.EXTRA_TITLE,"JARVIS-respuesta.pdf");startActivityForResult(i,32);}catch(Exception e){exportDraft="";say("No hay respuesta exportable o no se pudo abrir el selector.");}
 });
 button(l,"Exportar respuesta a CSV (columnas separadas por tabulador)",()->{
 String text=lastDisplayedAnswer;
 try{LocalDocument.csv(text);exportDraft=text;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,"JARVIS-respuesta.csv");startActivityForResult(i,33);}catch(Exception e){exportDraft="";say("No hay respuesta exportable o no se pudo abrir el selector.");}
 });
 button(l,"Exportar respuesta a DOCX",()->{try{LocalDocument.encode(lastDisplayedAnswer);exportDraft=lastDisplayedAnswer;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");i.putExtra(Intent.EXTRA_TITLE,"JARVIS-respuesta.docx");startActivityForResult(i,34);}catch(Exception e){exportDraft="";say("No hay respuesta exportable o no se pudo abrir el selector.");}});
 button(l,"Exportar respuesta a XLSX",()->{try{LocalDocument.encode(lastDisplayedAnswer);exportDraft=lastDisplayedAnswer;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");i.putExtra(Intent.EXTRA_TITLE,"JARVIS-respuesta.xlsx");startActivityForResult(i,35);}catch(Exception e){exportDraft="";say("No hay respuesta exportable o no se pudo abrir el selector.");}});
 button(l,"Exportar respuesta a PowerPoint",()->{try{SlideExport.pages(lastDisplayedAnswer);exportDraft=lastDisplayedAnswer;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/vnd.openxmlformats-officedocument.presentationml.presentation");i.putExtra(Intent.EXTRA_TITLE,"JARVIS-presentacion.pptx");startActivityForResult(i,36);}catch(Exception e){exportDraft="";say("No hay respuesta exportable, supera el límite o no se pudo abrir el selector.");}});
 button(l,"Leer archivo TXT, CSV, Word, Excel o PowerPoint",()->{stopContinuous();if(tts!=null)tts.stop();Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"text/plain","text/csv","application/vnd.openxmlformats-officedocument.wordprocessingml.document","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet","application/vnd.openxmlformats-officedocument.presentationml.presentation"});try{startActivityForResult(i,37);}catch(Exception e){say("Selector de archivos no disponible.");}});
 button(l,"Escanear texto de imagen (OCR local)",()->{
 if(readingFile){status.setText("Ya hay un archivo en proceso.");return;}
 stopContinuous();if(tts!=null)tts.stop();
 if(ResourceMonitor.mode(this)==ResourcePolicy.Mode.DEFER){status.setText("OCR aplazado: temperatura, batería o memoria insuficiente.");return;}
 Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");
 try{startActivityForResult(i,38);}catch(Exception e){status.setText("Selector de imágenes no disponible.");}
 });
 button(l,"Buscar en internet (navegador)",()->{
 try{String url=LocalDocument.searchUrl(input.getText().toString());new AlertDialog.Builder(this).setTitle("Buscar fuera de JARVIS").setMessage("La consulta se enviará al buscador mediante tu navegador.").setPositiveButton("Buscar",(d,w)->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){say("Navegador no disponible.");}}).setNegativeButton("Cancelar",null).show();}catch(Exception e){say("Escribe una consulta válida.");}
 });
 button(l,"Compartir video",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("video/*");i.addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(i,11);}catch(Exception e){say("Selector de archivos no disponible.");}});
 l=toolSection(main,"02 · Aprendizaje y asesoría","Enseñar, consultar y revisar conocimientos");
 button(l,"Aprender última respuesta (revisada)",()->{if(!LearningPolicy.canSave(lastQuestion,lastAnswer)){say("No hay respuesta reutilizable para guardar; las consultas temporales o contextuales no se archivan.");return;}final String q=lastQuestion,a=lastAnswer;new AlertDialog.Builder(this).setTitle("Guardar conocimiento revisado").setMessage(q+"\n\n"+a).setPositiveButton("Guardar",(d,w)->new Thread(()->{try(KnowledgeStore k=new KnowledgeStore(this)){k.save(q,a);runOnUiThread(()->say("Conocimiento guardado localmente."));}catch(Exception e){runOnUiThread(()->say("No se pudo guardar."));}}).start()).setNegativeButton("Cancelar",null).show();});
 button(l,"Enseñar procedimiento",()->experienceDialog());
 button(l,"Consultar experiencias relacionadas",()->{String q=input.getText().toString();new Thread(()->{try(ExperienceStore e=new ExperienceStore(this)){String a=e.find(q);runOnUiThread(()->{if(!isDestroyed())status.setText(a==null?"Sin experiencias para ese objetivo.":a);});}catch(Exception ex){runOnUiThread(()->{if(!isDestroyed())status.setText("Experiencias no disponibles.");});}}).start();});
 button(l,"Buscar conocimiento local",()->{String q=input.getText().toString();new Thread(()->{try(KnowledgeStore k=new KnowledgeStore(this)){String a=k.find(q,false);runOnUiThread(()->say(a==null?"No hay conocimiento relacionado.":a));}catch(Exception e){runOnUiThread(()->say("Memoria no disponible."));}}).start();});
 button(l,"Pedir consejo a JARVIS",()->{String q=input.getText().toString().trim();if(q.isEmpty()){say("Señor, describa la situación primero.");return;}chat("Señor solicita asesoramiento explícito. Responde en español, comienza con Señor, sugiero, compara alternativas, riesgos, beneficios e incertidumbres. No ejecutes acciones. Situación: "+q);});
 button(l,"Borrar experiencias",()->new AlertDialog.Builder(this).setTitle("Eliminar todas las experiencias").setPositiveButton("Borrar",(d,w)->new Thread(()->{try(ExperienceStore e=new ExperienceStore(this)){e.clear();runOnUiThread(()->{if(!isDestroyed())say("Experiencias eliminadas.");});}catch(Exception ex){runOnUiThread(()->{if(!isDestroyed())say("No se pudo borrar.");});}}).start()).setNegativeButton("Cancelar",null).show());
 button(l,"Borrar conocimiento aprendido",()->new AlertDialog.Builder(this).setTitle("Borrar conocimiento local").setPositiveButton("Borrar",(d,w)->{try(KnowledgeStore k=new KnowledgeStore(this)){k.clear();say("Conocimiento eliminado.");}catch(Exception e){say("No se pudo borrar.");}}).setNegativeButton("Cancelar",null).show());
 l=toolSection(main,"03 · Voz y notificaciones","Configurar escucha y lectura de avisos");
 button(l,"Hablar sin conexión (si disponible)",()->{stopContinuous();if(tts!=null)tts.stop();try{Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"es-MX");i.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);startActivityForResult(i,10);}catch(Exception e){say("Reconocimiento no disponible.");}});
 button(l,"Activar o desactivar voz",()->{voice=!voice;say(voice?"Voz activada":"Voz desactivada");});
 button(l,"Autorizar lectura de notificaciones",()->startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
 button(l,"Configurar lectura de notificaciones",()->noticeSettings());
 l=toolSection(main,"04 · Aplicaciones y control","Abrir aplicaciones y configurar permisos");
 button(l,"Aplicaciones instaladas",()->chooseApps(""));
 button(l,"Autorizar control de pantalla",()->startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 button(l,"Control de pantalla: activar para próxima apertura",()->{control=true;chooseApps("");});
 l=toolSection(main,"05 · Inteligencia y conexiones","Elegir motor y revisar consumo");
 if(DeviceNeural.available()){
 button(l,"Importar modelo neuronal local (.litertlm)",()->selectDeviceModel());
 button(l,"Activar IA neuronal del teléfono",()->activateDeviceMode());
 button(l,"Eliminar modelo neuronal local",()->new AlertDialog.Builder(this).setTitle("Eliminar modelo del teléfono").setMessage("Se eliminará el archivo importado. No se borrarán las notas ni la agenda.").setPositiveButton("Eliminar",(d,w)->{try{DeviceNeural.remove(this);deviceMode=false;deviceConversation.clear();status.setText("Modelo local eliminado.");}catch(Exception e){status.setText("Motor ocupado o archivo no disponible.");}}).setNegativeButton("Cancelar",null).show());
 }
 button(l,"Configurar IA móvil gratuita",()->configureCloud());
 button(l,"Conectar inteligencia privada (Ollama LAN)",()->configureLan());
 button(l,"Consultar consumo de IA",()->status.setText(MobilePlanner.quota.summary(System.currentTimeMillis())));
 button(l,"Modo privado: solo conocimiento local",()->{chatGeneration++;chatWorker.getQueue().clear();chatting=false;deviceMode=false;deviceConversation.clear();providers.clear();lanEndpoint="";lanCredentials="";MobilePlanner.clear();cloudKey="";history.clear();lanHistory.clear();lastQuestion="";lastAnswer="";say("Modo local activo. No se enviarán nuevas consultas de IA.");});
 button(l,"Desactivar todas las APIs",()->{chatGeneration++;chatWorker.getQueue().clear();chatting=false;deviceMode=false;deviceConversation.clear();providers.clear();lanEndpoint="";lanCredentials="";MobilePlanner.clear();cloudKey="";history.clear();lanHistory.clear();lastQuestion="";lastAnswer="";say("APIs desactivadas para nuevas consultas.");});
 l=toolSection(main,"06 · Privacidad y memoria","Gestionar notas cifradas e historial");
 button(l,"Memoria privada cifrada",()->memoryDialog());
 button(l,"Revisar permisos de una aplicación",()->permissionReviewDialog());

 button(l,"Borrar memoria de conversación",()->{chatGeneration++;chatWorker.getQueue().clear();chatting=false;deviceConversation.clear();history.clear();lanHistory.clear();lastQuestion="";lastAnswer="";lastDisplayedAnswer="";say("Conversación borrada. Las notas privadas se conservan.");});
 l=toolSection(main,"07 · Agenda personal","Tareas privadas, citas y organización");
 button(l,"Mi agenda privada",()->agendaDialog());
 button(l,"Preparar cita en calendario",()->{try{Intent i=new Intent(Intent.ACTION_INSERT,android.provider.CalendarContract.Events.CONTENT_URI);String titleText=input.getText().toString().trim();if(!titleText.isEmpty())i.putExtra(android.provider.CalendarContract.Events.TITLE,ConversationContext.clip(titleText,300));startActivity(i);status.setText("Configura fecha y hora y guarda la cita en Calendario.");}catch(Exception e){say("Calendario no disponible.");}});
 tts=new TextToSpeech(this,s->{if(s==TextToSpeech.SUCCESS && tts!=null)tts.setLanguage(new Locale("es","MX"));});
 tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener(){
 public void onStart(String id){}
 public void onDone(String id){runOnUiThread(()->{if(id!=null&&id.equals(pendingSpeechId))resumeContinuous();});}
 public void onError(String id){runOnUiThread(()->{if(id!=null&&id.equals(pendingSpeechId))resumeContinuous();});}
 });
 }
 void agendaDialog(){
 stopContinuous();if(tts!=null)tts.stop();
 try{
  android.content.SharedPreferences prefs=getSharedPreferences("agenda_v1",MODE_PRIVATE);
  MemoryVault vault=new MemoryVault(this);
  String sealed=prefs.getString("tasks","");
  Agenda agenda=sealed.isEmpty()?new Agenda():Agenda.decode(vault.openDraft(sealed));
  agendaList(agenda);
 }catch(Exception e){status.setText("No se pudo abrir la agenda cifrada. No se sobrescribieron los datos.");}
 }
 void saveAgenda(Agenda agenda)throws Exception{
  String sealed=new MemoryVault(this).sealDraft(agenda.encode());
  if(!getSharedPreferences("agenda_v1",MODE_PRIVATE).edit().putString("tasks",sealed).commit())throw new java.io.IOException("No se guardó");
 }
 void secureDialog(AlertDialog dialog){dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);dialog.show();}
 void agendaList(Agenda agenda){
  java.util.List<Agenda.Task> tasks=agenda.tasks();
  String[] labels=new String[tasks.size()];for(int i=0;i<labels.length;i++)labels[i]=(tasks.get(i).done()?"✓  ":"○  ")+tasks.get(i).title();
  AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle("Agenda privada · "+tasks.size()+" tareas").setPositiveButton("Nueva tarea",(d,w)->agendaAdd(agenda)).setNegativeButton("Cerrar",null);
  if(labels.length==0)builder.setMessage("Sin tareas. Agrega una para comenzar.");else builder.setItems(labels,(d,i)->agendaTask(agenda,i));
  secureDialog(builder.create());
 }
 void agendaAdd(Agenda agenda){
  EditText field=new EditText(this);field.setHint("Describe la tarea");field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(300)});
  secureDialog(new AlertDialog.Builder(this).setTitle("Nueva tarea").setView(field).setPositiveButton("Guardar",(d,w)->{try{agenda.add(field.getText().toString());saveAgenda(agenda);}catch(Exception e){status.setText("Tarea inválida o no se pudo guardar.");}agendaDialog();}).setNegativeButton("Volver",(d,w)->agendaDialog()).create());
 }
 void agendaTask(Agenda agenda,int index){
  Agenda.Task t=agenda.tasks().get(index);
  secureDialog(new AlertDialog.Builder(this).setTitle("Gestionar tarea").setMessage(t.title()).setPositiveButton(t.done()?"Reabrir":"Completar",(d,w)->{try{agenda.toggle(index);saveAgenda(agenda);}catch(Exception e){status.setText("No se pudo actualizar.");}agendaDialog();}).setNeutralButton("Eliminar",(d,w)->secureDialog(new AlertDialog.Builder(this).setTitle("¿Eliminar esta tarea?").setPositiveButton("Eliminar",(dd,ww)->{try{agenda.remove(index);saveAgenda(agenda);}catch(Exception e){status.setText("No se pudo eliminar.");}agendaDialog();}).setNegativeButton("Cancelar",(dd,ww)->agendaDialog()).create())).setNegativeButton("Volver",(d,w)->agendaDialog()).create());
 }
 void permissionReviewDialog(){
  Intent launch=new Intent(Intent.ACTION_MAIN);launch.addCategory(Intent.CATEGORY_LAUNCHER);
  java.util.TreeMap<String,String> apps=new java.util.TreeMap<>();
  try{for(ResolveInfo info:getPackageManager().queryIntentActivities(launch,0)){
   String pkg=info.activityInfo.packageName;apps.put(info.loadLabel(getPackageManager()).toString()+" ("+pkg+")",pkg);
  }}catch(Exception e){status.setText("No se pudo consultar aplicaciones visibles.");return;}
  if(apps.isEmpty()){status.setText("No hay aplicaciones visibles.");return;}
  String[] labels=apps.keySet().toArray(new String[0]);
  new AlertDialog.Builder(this).setTitle("Revisar permisos declarados").setItems(labels,(d,i)->{
   String pkg=apps.get(labels[i]);
   try{
    PackageInfo info=getPackageManager().getPackageInfo(pkg,PackageManager.GET_PERMISSIONS);
    String report=PermissionReview.report(info.requestedPermissions,info.requestedPermissionsFlags,PackageInfo.REQUESTED_PERMISSION_GRANTED);
    secureDialog(new AlertDialog.Builder(this).setTitle(labels[i]).setMessage(report).setPositiveButton("Abrir ajustes",(dd,w)->{
     try{startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+pkg)));}catch(Exception e){status.setText("Ajustes no disponibles.");}
    }).setNegativeButton("Cerrar",null).create());
   }catch(Exception e){status.setText("No se pudo leer la información de permisos.");}
  }).setNegativeButton("Cancelar",null).show();
 }
 void showReadResult(String result,String title){
  if(result.trim().isEmpty()){status.setText("No se encontró texto legible.");return;}
  status.setText("Lectura local completada. No se envió el contenido a una IA.");
  AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle(title).setMessage(result).setNegativeButton("Cerrar",null);
  if(result.length()<=6000)dialog.setPositiveButton("Pasar al campo de texto",(d,w)->{input.setText(result);status.setText("Texto cargado. Revísalo antes de enviarlo a un motor de IA.");});
  secureDialog(dialog.create());
 }
 void previewImage(Uri uri){
  if(readingFile){status.setText("Ya hay un archivo en proceso.");return;}
  if(ResourceMonitor.mode(this)==ResourcePolicy.Mode.DEFER){status.setText("OCR aplazado por recursos insuficientes.");return;}
  readingFile=true;final long generation=chatGeneration;status.setText("Reconociendo texto en el dispositivo…");
  new Thread(()->{
   try{String result=LocalVision.read(getApplicationContext(),uri);runOnUiThread(()->{if(!isDestroyed()&&generation==chatGeneration)showReadResult(result,"Texto de imagen · privado");});}
   catch(Exception|LinkageError|OutOfMemoryError e){runOnUiThread(()->{if(!isDestroyed()&&generation==chatGeneration)status.setText("OCR no disponible o imagen incompatible. No se envió a la nube.");});}
   finally{runOnUiThread(()->readingFile=false);}
  },"nexus-ocr").start();
 }
 void previewDocument(Uri uri){
  if(readingFile){status.setText("Ya hay un archivo en proceso.");return;}
  if(ResourceMonitor.mode(this)==ResourcePolicy.Mode.DEFER){status.setText("Lectura aplazada por recursos insuficientes.");return;}
  readingFile=true;status.setText("Leyendo archivo local…");final long generation=chatGeneration;
  new Thread(()->{try{
   String mime=getContentResolver().getType(uri);String text;
   try(java.io.InputStream stream=getContentResolver().openInputStream(uri)){
    if(stream==null)throw new java.io.IOException();
    if("application/vnd.openxmlformats-officedocument.wordprocessingml.document".equals(mime))text=DocumentReader.docx(stream);
    else if("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(mime))text=OfficeReader.xlsx(stream);
    else if("application/vnd.openxmlformats-officedocument.presentationml.presentation".equals(mime))text=OfficeReader.pptx(stream);
    else if("text/plain".equals(mime)||"text/csv".equals(mime)||"text/comma-separated-values".equals(mime))text=DocumentReader.text(stream);
    else throw new java.io.IOException("Formato no compatible");
   }
   final String result=text;runOnUiThread(()->{if(!isDestroyed()&&generation==chatGeneration)showReadResult(result,"Vista privada del archivo");});
  }catch(Exception|OutOfMemoryError e){runOnUiThread(()->{if(!isDestroyed()&&generation==chatGeneration)status.setText("No se pudo leer: formato, tamaño o codificación no compatible.");});}
  finally{runOnUiThread(()->readingFile=false);}
  },"nexus-document").start();
 }
 void experienceDialog(){
 LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);
 EditText goal=new EditText(this);goal.setHint("Objetivo");goal.setText(input.getText());panel.addView(goal);
 EditText steps=new EditText(this);steps.setHint("Pasos realizados");panel.addView(steps);
 EditText outcome=new EditText(this);outcome.setHint("Resultado observado");panel.addView(outcome);
 CheckBox success=new CheckBox(this);success.setText("Confirmo que el procedimiento funcionó");panel.addView(success);
 new AlertDialog.Builder(this).setTitle("Aprendizaje local revisado").setMessage("No se ejecutan ni envían estos pasos. Sin marcar, se registra como fallo reportado.").setView(panel).setPositiveButton("Guardar",(d,w)->{
 final Experience entry;try{entry=new Experience(goal.getText().toString(),steps.getText().toString(),outcome.getText().toString(),success.isChecked());}catch(IllegalArgumentException ex){say("Campos inválidos o demasiado largos.");return;}
 new Thread(()->{try(ExperienceStore e=new ExperienceStore(this)){e.save(entry);runOnUiThread(()->{if(!isDestroyed())say("Experiencia guardada localmente.");});}catch(Exception ex){runOnUiThread(()->{if(!isDestroyed())say("No se pudo guardar.");});}}).start();
 }).setNegativeButton("Cancelar",null).show();
 }
 void noticeSettings(){
 android.content.SharedPreferences p=getSharedPreferences("notice_reader",MODE_PRIVATE);
 Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);
 java.util.LinkedHashMap<String,String> apps=new java.util.LinkedHashMap<>();
 for(ResolveInfo r:getPackageManager().queryIntentActivities(i,0))if(!r.activityInfo.packageName.equals(getPackageName()))apps.put(r.activityInfo.packageName,r.loadLabel(getPackageManager()).toString());
 String[] ids=apps.keySet().toArray(new String[0]);String[] labels=apps.values().toArray(new String[0]);
 java.util.Set<String> selected=new java.util.HashSet<>(p.getStringSet("apps",java.util.Collections.emptySet()));
 boolean[] checked=new boolean[ids.length];for(int j=0;j<ids.length;j++)checked[j]=selected.contains(ids[j]);
 new AlertDialog.Builder(this).setTitle("Lectura local: elige aplicaciones").setMultiChoiceItems(labels,checked,(dialog,j,on)->{if(on)selected.add(ids[j]);else selected.remove(ids[j]);})
 .setPositiveButton("Activar lectura",(dialog,w)->{p.edit().putStringSet("apps",selected).putBoolean("enabled",true).apply();say("Lectura activada. Autoriza el acceso en Ajustes. Solo con dispositivo desbloqueado.");})
 .setNeutralButton("Desactivar",(dialog,w)->{p.edit().putBoolean("enabled",false).apply();if(NoticeReader.instance!=null)NoticeReader.instance.stopReading();say("Lectura desactivada.");})
 .setNegativeButton("Cancelar",null).show();
 }
 void memoryDialog(){
 try{MemoryVault vault=new MemoryVault(this);PrivateMemory m=vault.load();
 LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);
 EditText name=new EditText(this);name.setHint("Nombre de la nota");panel.addView(name);
 EditText value=new EditText(this);value.setHint("Contenido");panel.addView(value);
 String[] names=m.list().stream().map(PrivateMemory.Note::name).toArray(String[]::new);
 Spinner picker=new Spinner(this);picker.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));panel.addView(picker);
 button(panel,"Consultar seleccionada",()->{Object n=picker.getSelectedItem();if(n!=null){name.setText(n.toString());value.setText(m.get(n.toString()));}});
 secureDialog(new AlertDialog.Builder(this).setTitle("Memoria local cifrada").setView(panel).setPositiveButton("Guardar",(d,w)->{try{if(!m.save(name.getText().toString(),value.getText().toString())){say("Nota inválida o memoria llena.");return;}vault.save(m);say("Nota cifrada guardada.");}catch(Exception e){say("No se pudo guardar la memoria.");}}).setNeutralButton("Eliminar",(d,w)->{try{Object n=picker.getSelectedItem();if(n!=null){m.remove(n.toString());vault.save(m);say("Nota eliminada.");}}catch(Exception e){say("No se pudo eliminar.");}}).setNegativeButton("Cerrar",null).create());
 }catch(Exception e){say("Memoria cifrada no disponible.");}}
 void sectionLabel(LinearLayout parent,String title,String detail){
 TextView h=new TextView(this);h.setText(title);h.setTextColor(CYAN);h.setTextSize(18);h.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);h.setPadding(0,dp(20),0,dp(4));parent.addView(h);
 TextView d=new TextView(this);d.setText(detail);d.setTextColor(0xff94a3b8);d.setTextSize(13);parent.addView(d);
 }
 LinearLayout toolSection(LinearLayout parent,String title,String detail){
 LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(10),dp(4),dp(10),dp(12));panel.setBackground(panelStyle(0xff0b202c,0xff24566a));
 Button header=new Button(this);header.setAllCaps(false);header.setTextColor(CYAN);header.setTextSize(16);header.setMinHeight(dp(56));header.setGravity(android.view.Gravity.START|android.view.Gravity.CENTER_VERTICAL);header.setPadding(dp(12),dp(8),dp(12),dp(8));header.setBackground(panelStyle(0xff102838,0xff24566a));header.setText(title+"  +");
 LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=dp(12);parent.addView(header,hp);
 TextView description=new TextView(this);description.setText(detail);description.setTextColor(0xff94a3b8);description.setTextSize(13);description.setPadding(dp(8),dp(6),dp(8),0);parent.addView(description);
 parent.addView(panel);panel.setVisibility(android.view.View.GONE);
 header.setContentDescription(title+", contraído");
 header.setOnClickListener(v->{boolean open=panel.getVisibility()!=android.view.View.VISIBLE;panel.setVisibility(open?android.view.View.VISIBLE:android.view.View.GONE);header.setText(title+(open?"  −":"  +"));header.setContentDescription(title+(open?", expandido":", contraído"));});
 return panel;
 }
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable panelStyle(int color,int stroke){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));d.setStroke(dp(1),stroke);return d;}
 void button(LinearLayout l,String label,Runnable action){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextColor(label.equals("Ejecutar orden")?0xff041a15:CYAN);b.setTextSize(16);b.setMinHeight(dp(48));android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(label.equals("Ejecutar orden")?0xff86efac:0xff102838);bg.setCornerRadius(dp(14));bg.setStroke(dp(1),0xff24566a);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x4467e8f9),bg,null));b.setOnClickListener(v->action.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(8);l.addView(b,lp);}
 void startContinuous(){if(chatting){status.setText("Espere a que termine la respuesta.");return;}if(wakeVoice!=null)wakeVoice.stop();continuous=true;if(tts!=null)tts.stop();pendingSpeechId="";resumeContinuous();}
 void stopContinuous(){continuous=false;pendingSpeechId="";if(wakeVoice!=null)wakeVoice.stop();}
 void resumeContinuous(){if(continuous&&ResourceMonitor.mode(this)==ResourcePolicy.Mode.DEFER){stopContinuous();status.setText("Escucha suspendida por protección del dispositivo.");return;}if(continuous&&foreground&&!chatting&&!isDestroyed()&&wakeVoice!=null)wakeVoice.start(true);}
 void say(String s){lastDisplayedAnswer=s;status.setText(s);
 if(continuous&&wakeVoice!=null)wakeVoice.stop();
 if(voice&&tts!=null){pendingSpeechId="jarvis-"+(++speechSequence);int result=tts.speak(s.length()>3500?ConversationContext.clip(s,3500)+"… El texto completo está en pantalla.":s,TextToSpeech.QUEUE_FLUSH,null,pendingSpeechId);if(result==TextToSpeech.ERROR)resumeContinuous();}
 else resumeContinuous();}
 void execute(Command c){if(AgendaIntent.parse(input.getText().toString())!=null){chat(input.getText().toString());return;}switch(c.type()){case "open":chooseApps(c.target());break;case "sms":sms(c);break;default:chat(input.getText().toString());}}
 void configureLan(){
 LinearLayout form=new LinearLayout(this);form.setOrientation(1);EditText url=new EditText(this);url.setHint("https://192.168.1.2:8765/v1/jarvis/chat");url.setText(lanEndpoint);form.addView(url);EditText key=new EditText(this);key.setHint("Token:huella del servidor");key.setInputType(129);form.addView(key);
 new AlertDialog.Builder(this).setTitle("Servidor privado Ollama").setMessage("Envía preguntas a tu propio servidor LAN con certificado fijado. No usa nube como respaldo mientras esté activo. Credenciales solo en memoria.").setView(form).setPositiveButton("Activar",(d,w)->{chatGeneration++;chatWorker.getQueue().clear();chatting=false;deviceMode=false;deviceConversation.clear();lanEndpoint=url.getText().toString().trim();lanCredentials=key.getText().toString().trim();history.clear();lanHistory.clear();say("Servidor privado configurado; conexión aún no verificada.");}).setNegativeButton("Cancelar",null).setNeutralButton("Desconectar",(d,w)->{chatGeneration++;chatWorker.getQueue().clear();chatting=false;deviceMode=false;deviceConversation.clear();lanEndpoint="";lanCredentials="";history.clear();lanHistory.clear();say("Servidor privado desconectado.");}).show();
 }
 void configureCloud(){
 LinearLayout l=new LinearLayout(this);l.setOrientation(1);
 Spinner provider=new Spinner(this);provider.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Gemini","Groq","OpenRouter","Mistral"}));l.addView(provider);
 EditText key=new EditText(this);key.setHint("Clave API (solo en memoria)");key.setInputType(129);l.addView(key);
 EditText model=new EditText(this);model.setHint("Modelo gratuito de tu cuenta");l.addView(model);
 CheckBox free=new CheckBox(this);free.setText("Confirmo que mi cuenta no tiene facturación habilitada y el modelo es gratuito");l.addView(free);
 new AlertDialog.Builder(this).setTitle("IA móvil").setMessage("Se envía el texto y hasta seis turnos previos al proveedor activo o de respaldo. No se envía la pantalla ni contactos. Grok de xAI está bloqueado por costo.").setView(l).setNegativeButton("Cancelar",null).setPositiveButton("Activar",(d,w)->{if(!free.isChecked()||key.getText().toString().trim().isEmpty()){say("Configuración no activada.");return;}cloudProvider=provider.getSelectedItem().toString();cloudKey=key.getText().toString().trim();cloudModel=model.getText().toString().trim();if(cloudModel.isEmpty())cloudModel=FreePolicy.defaultModel(cloudProvider);if(!FreePolicy.allowed(cloudProvider,cloudModel)){cloudKey="";say("Modelo no autorizado por política de costo cero.");return;}chatGeneration++;chatWorker.getQueue().clear();chatting=false;deviceMode=false;deviceConversation.clear();history.clear();lastQuestion="";lastAnswer="";providers.put(cloudProvider,new String[]{cloudKey,cloudModel});MobilePlanner.configure(cloudProvider,cloudKey,cloudModel);key.setText("");say("IA móvil configurada. Proveedores activos: "+providers.size());}).show();
 }
 void selectDeviceModel(){
  if(readingFile||chatting){status.setText("Espera a que termine la operación actual.");return;}
  if(!DeviceNeural.available()){status.setText("Motor neuronal no incluido o Android no compatible.");return;}
  new AlertDialog.Builder(this).setTitle("Importar modelo neuronal")
   .setMessage("Elige un archivo .litertlm de una fuente confiable y licencia compatible, de hasta 1.5 GiB. Se copiará al almacenamiento privado. El archivo no se ejecuta durante la importación ni se envía a internet. Un modelo desconocido puede ser incompatible.")
   .setPositiveButton("Elegir archivo",(d,w)->{try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");startActivityForResult(i,39);}catch(Exception e){status.setText("Selector no disponible.");}})
   .setNegativeButton("Cancelar",null).show();
 }
 void importDeviceModel(Uri uri){
  if(readingFile||chatting){status.setText("Hay otra operación en proceso.");return;}
  readingFile=true;status.setText("Importando modelo al almacenamiento privado…");
  final long generation=chatGeneration;
  new Thread(()->{
   try{String digest=DeviceNeural.importModel(getApplicationContext(),uri,()->generation!=chatGeneration||Thread.currentThread().isInterrupted());
    runOnUiThread(()->{if(!isDestroyed()&&generation==chatGeneration){deviceConversation.clear();status.setText("Archivo importado. Compatibilidad aún no comprobada. SHA-256: "+digest);}});
   }catch(Exception|LinkageError e){runOnUiThread(()->{if(!isDestroyed()&&generation==chatGeneration)status.setText("No se pudo importar el archivo. Comprueba tamaño y espacio.");});}
   finally{runOnUiThread(()->readingFile=false);}
  },"nexus-model-import").start();
 }
 void activateDeviceMode(){
  if(!DeviceNeural.available()||!DeviceNeural.installed(this)||readingFile){status.setText("Primero importa un modelo compatible y espera a que termine.");return;}
  chatGeneration++;chatWorker.getQueue().clear();chatting=false;providers.clear();cloudKey="";lanEndpoint="";lanCredentials="";MobilePlanner.clear();
  if(AgentService.instance!=null){try{AgentService.instance.stopSession();}catch(RuntimeException ignored){}}
  deviceConversation.clear();history.clear();lanHistory.clear();lastQuestion="";lastAnswer="";lastDisplayedAnswer="";
  deviceMode=true;
  status.setText("Modo neuronal local activo. Recuerda hasta dos turnos en RAM, sin enviar el chat a la nube. Se requiere RAM suficiente; una consulta larga puede ser lenta.");
 }
 void chat(String prompt){
 if(chatting){status.setText("Estoy procesando tu solicitud. Puedes cancelar la respuesta.");return;}
 if(prompt==null||prompt.isBlank())return;
 lastQuestion="";lastAnswer="";
 if(prompt.length()>6000){say("La solicitud supera 6000 caracteres. Divídela en partes.");return;}
 String privateName=PrivateRecall.name(prompt);
 if(privateName!=null){
 final long token=++chatGeneration;chatting=true;status.setText("Consultando nota privada…");
 chatWorker.execute(()->{if(token!=chatGeneration)return;String result;
 try{String value=new MemoryVault(this).load().get(privateName);result=value==null?"Nota privada no encontrada.":value;}
 catch(Exception e){result="Memoria privada no disponible.";}
 final String answer=result;runOnUiThread(()->{if(isDestroyed()||token!=chatGeneration)return;chatting=false;stopContinuous();status.setText("Consulta privada finalizada.");AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Nota privada").setMessage(answer).setPositiveButton("Cerrar",null).create();dialog.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);dialog.show();});});return;
 }
 String recall=RecallIntent.goal(prompt);
 if(recall!=null){
 final long token=++chatGeneration;chatting=true;status.setText("Consultando experiencias privadas…");
 chatWorker.execute(()->{if(token!=chatGeneration)return;String result;
 try(ExperienceStore store=new ExperienceStore(this)){String found=store.find(recall);result=found==null?"Señor, no encontré experiencias relacionadas.":found;}
 catch(Exception e){result="Señor, no pude consultar las experiencias privadas.";}
 final String answer=result;runOnUiThread(()->{if(isDestroyed()||token!=chatGeneration)return;chatting=false;say(answer);});});return;
 }
 String calculation=FinanceMath.answer(prompt);if(calculation==null)calculation=LocalMath.answer(prompt);if(calculation!=null){say(calculation);return;}
 AgendaIntent.Action agendaAction=AgendaIntent.parse(prompt);
 if(agendaAction!=null){
  if("list".equals(agendaAction.kind())){agendaDialog();return;}
  stopContinuous();if(tts!=null)tts.stop();
  secureDialog(new AlertDialog.Builder(this).setTitle("Guardar tarea privada").setMessage(agendaAction.title())
   .setPositiveButton("Guardar",(d,w)->{try{
    String sealed=getSharedPreferences("agenda_v1",MODE_PRIVATE).getString("tasks","");
    Agenda agenda=sealed.isEmpty()?new Agenda():Agenda.decode(new MemoryVault(this).openDraft(sealed));
    agenda.add(agendaAction.title());saveAgenda(agenda);status.setText("Tarea guardada en agenda cifrada.");
   }catch(Exception e){status.setText("No se pudo guardar la tarea.");}})
   .setNegativeButton("Cancelar",null).create());return;
 }
 LocalAssistant.Alarm alarm=LocalAssistant.alarm(prompt);
 if(alarm!=null){try{Intent i=new Intent(android.provider.AlarmClock.ACTION_SET_ALARM);i.putExtra(android.provider.AlarmClock.EXTRA_HOUR,alarm.hour());i.putExtra(android.provider.AlarmClock.EXTRA_MINUTES,alarm.minute());i.putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI,false);startActivity(i);say("Alarma preparada. Confirma en Reloj.");}catch(Exception e){say("Reloj no disponible.");}return;}
 LocalAssistant.Timer timer=LocalAssistant.timer(prompt);
 if(timer!=null){try{Intent i=new Intent(android.provider.AlarmClock.ACTION_SET_TIMER);i.putExtra(android.provider.AlarmClock.EXTRA_LENGTH,timer.seconds());i.putExtra(android.provider.AlarmClock.EXTRA_MESSAGE,"JARVIS");i.putExtra(android.provider.AlarmClock.EXTRA_SKIP_UI,false);startActivity(i);say("Temporizador preparado en Reloj. Confirma allí.");}catch(Exception e){say("No hay aplicación de reloj compatible.");}return;}
 String clock=LocalAssistant.clockIntent(prompt);
 if("time".equals(clock)){say(new java.text.SimpleDateFormat("HH:mm",new Locale("es","MX")).format(new Date()));return;}
 if("date".equals(clock)){say(new java.text.SimpleDateFormat("EEEE d MMMM yyyy",new Locale("es","MX")).format(new Date()));return;}
 if(deviceMode){
  if(readingFile){status.setText("Hay una operación de archivos en curso.");return;}
  final String question;
  try{question=DeviceModelPolicy.prompt(prompt);}catch(IllegalArgumentException e){say(e.getMessage());return;}
  final String localPrompt=deviceConversation.prompt(question,freshAnswer);
  final long token=++chatGeneration;chatting=true;status.setText("JARVIS · motor neuronal del teléfono · Procesando…");
  chatWorker.execute(()->{
   if(token!=chatGeneration)return;
   String response=null;
   try{response=DeviceNeural.answer(getApplicationContext(),localPrompt,TaskProfile.instruction(TaskProfile.detect(question)));}
   catch(Exception|LinkageError|OutOfMemoryError ignored){}
   final String result=response;
   runOnUiThread(()->{if(isDestroyed()||token!=chatGeneration)return;chatting=false;
    if(result==null){say("Señor, no pude generar la respuesta local. Comprueba el modelo, la memoria y la temperatura. No se utilizó la nube.");return;}
    deviceConversation.remember(question,result);lastQuestion=question;lastAnswer=result;say(result);
   });
  });return;
 }
 final boolean useMemory=AnswerPolicy.useMemory(prompt,freshAnswer); final boolean freshRequested=freshAnswer;
 if(providers.isEmpty()&&lanEndpoint.isEmpty()){final long localToken=++chatGeneration;chatting=true;chatWorker.execute(()->{if(localToken!=chatGeneration)return;String a;try(KnowledgeStore k=new KnowledgeStore(this)){a=useMemory?k.find(prompt,true):null;if(a==null)a=AnswerPolicy.unavailable(freshRequested,false);}catch(Exception e){a="Memoria local no disponible.";}final String result=a;runOnUiThread(()->{if(localToken==chatGeneration)chatting=false;if(!isDestroyed()&&localToken==chatGeneration){lastQuestion="";lastAnswer="";say(result);}});});return;}
 if(prompt.trim().isEmpty())return;
 final Map<String,String[]> options=new LinkedHashMap<>(providers); final String lan=lanEndpoint,credentials=lanCredentials;
 final TaskProfile.Mode profile=TaskProfile.detect(prompt);
 final String request=ConversationContext.build(lan.isEmpty()?history:lanHistory,prompt);
 final long token=++chatGeneration;chatting=true;status.setText("JARVIS · "+profile.name()+" · Procesando…");
 chatWorker.execute(()->{
 if(token!=chatGeneration)return;
 String answer=null;
 try(KnowledgeStore k=new KnowledgeStore(this)){answer=useMemory?k.find(prompt,true):null;}catch(Exception ignored){}
 final boolean fromLocal=answer!=null;
 boolean privateReply=false;
 if(answer==null&&!lan.isEmpty()&&token==chatGeneration&&ResourceMonitor.mode(this)!=ResourcePolicy.Mode.DEFER){try{answer=ModelClient.chat(lan,credentials,"llama3.2:3b",request,TaskProfile.instruction(profile));if(answer!=null&&!answer.isBlank())privateReply=true;else answer=null;}catch(Exception ignored){}}
 final boolean keepPrivate=privateReply;
 List<String> order=TaskProfile.order(options.keySet(),profile);
 int attempts=0; for(String name:order){if(answer!=null||token!=chatGeneration||!lan.isEmpty())break; if(attempts>=ResourcePolicy.attempts(ResourceMonitor.mode(this)))break;String[] cfg=options.get(name);if(cfg==null)continue;
 if(!MobilePlanner.quota.reserve(name,System.currentTimeMillis()))continue;
 attempts++; try{answer=CloudChat.ask(name,cfg[0],cfg[1],request,profile);if(answer!=null&&!answer.isBlank())break;answer=null;}
 catch(CloudChat.HttpFailure e){MobilePlanner.quota.failure(name,e.status,System.currentTimeMillis());if(!FreePolicy.fallback(e.status))break;}
 catch(java.net.SocketTimeoutException|java.net.ConnectException e){continue;}
 catch(Exception e){break;}}
 final String result=answer;
 runOnUiThread(()->{if(isDestroyed()||token!=chatGeneration)return;chatting=false;if(result==null||result.isBlank()){say(ResourceMonitor.mode(this)==ResourcePolicy.Mode.DEFER?"Señor, he aplazado la consulta por el estado del dispositivo. Intente más tarde.":!lan.isEmpty()?"Servidor privado no disponible. Revisa Ollama, IP y huella. No se usó la nube.":"IA no disponible. Revisa configuración o cuota.");return;}
 if(!fromLocal&&!keepPrivate)history.addLast("Usuario: "+ConversationContext.clip(prompt,1200)+"\nJARVIS: "+ConversationContext.clip(result,1800));
 if(keepPrivate)lanHistory.addLast("Usuario: "+ConversationContext.clip(prompt,1200)+"\nJARVIS: "+ConversationContext.clip(result,1800));while(lanHistory.size()>6)lanHistory.removeFirst();while(history.size()>6)history.removeFirst();if(!fromLocal){lastQuestion=prompt;lastAnswer=result;}say(result);});
 });
 }
 void chooseApps(String q){final boolean requestedControl=control;control=false;Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(Intent.CATEGORY_LAUNCHER);
 List<ResolveInfo> matches=new ArrayList<>();List<String> labels=new ArrayList<>();
 for(ResolveInfo a:getPackageManager().queryIntentActivities(i,0)){String label=a.loadLabel(getPackageManager()).toString();if(label.toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))){matches.add(a);labels.add(label+" · "+a.activityInfo.packageName);}}
 if(matches.isEmpty()){control=false;say("No encontré una aplicación compatible.");return;}
 new AlertDialog.Builder(this).setTitle("Abrir aplicación").setItems(labels.toArray(new String[0]),(d,n)->{ResolveInfo a=matches.get(n);try{Intent launch=new Intent(Intent.ACTION_MAIN);launch.addCategory(Intent.CATEGORY_LAUNCHER);launch.setComponent(new ComponentName(a.activityInfo.packageName,a.activityInfo.name));startActivity(launch);if(requestedControl){if(AgentService.instance!=null)AgentService.instance.startSession(a.activityInfo.packageName);else say("Activa el servicio de accesibilidad primero.");}say("Solicitud de apertura enviada.");}catch(Exception e){say("No pude abrir la aplicación.");}}).setNegativeButton("Cancelar",null).show();}
 void sms(Command c){if(c.target().matches("\\+?[0-9]{7,15}")){confirmSms(c.target(),c.target(),c.body());return;}
 if(checkSelfPermission(android.Manifest.permission.READ_CONTACTS)!=PackageManager.PERMISSION_GRANTED){pending=c;requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS},20);return;}
 List<String> labels=new ArrayList<>(),numbers=new ArrayList<>();Uri u=ContactsContract.CommonDataKinds.Phone.CONTENT_URI;
 try(Cursor cur=getContentResolver().query(u,new String[]{"display_name","data1"},"display_name = ? COLLATE NOCASE",new String[]{c.target()},null)){if(cur!=null)while(cur.moveToNext()&&labels.size()<100){labels.add(cur.getString(0)+" · "+cur.getString(1));numbers.add(cur.getString(1));}}catch(Exception e){say("No pude consultar contactos.");return;}
 if(labels.isEmpty()){say("No encontré ese contacto exacto. Usa su nombre completo o número.");return;}
 new AlertDialog.Builder(this).setTitle("Selecciona destinatario").setItems(labels.toArray(new String[0]),(d,n)->confirmSms(labels.get(n),numbers.get(n),c.body())).setNegativeButton("Cancelar",null).show();}
 void confirmSms(String label,String number,String body){new AlertDialog.Builder(this).setTitle("Preparar SMS").setMessage(label+"\n\n"+body).setPositiveButton("Abrir SMS",(d,w)->{try{Intent i=new Intent(Intent.ACTION_SENDTO,Uri.fromParts("smsto",number,null));i.putExtra("sms_body",body);startActivity(i);say("Borrador abierto. Confirma el envío en Mensajes.");}catch(Exception e){say("No hay aplicación SMS disponible.");}}).setNegativeButton("Cancelar",null).show();}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==22){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)startContinuous();else status.setText("Permiso de micrófono denegado.");return;}if(r==21){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED){if(tts!=null)tts.stop();wakeVoice.start();}else status.setText("Permiso de micrófono denegado.");return;}if(r==20){Command c=pending;pending=null;if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED&&c!=null)sms(c);else say("Permiso denegado. Puedes usar un número.");}}
 @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);
 if(r==39){if(result==RESULT_OK&&data!=null&&data.getData()!=null)importDeviceModel(data.getData());return;}
 if(r==38){if(result==RESULT_OK&&data!=null&&data.getData()!=null)previewImage(data.getData());return;}
 if(r==37){if(result==RESULT_OK&&data!=null&&data.getData()!=null)previewDocument(data.getData());return;}
 if(r==31||r==32||r==33||r==34||r==35||r==36){String draft=exportDraft;exportDraft="";if(result!=RESULT_OK||data==null||data.getData()==null)return;if(draft.isEmpty()){say("El borrador ya no está disponible. Genera la exportación nuevamente.");return;}Uri dest=data.getData();new Thread(()->{try(java.io.OutputStream out=getContentResolver().openOutputStream(dest,"wt")){if(out==null)throw new java.io.IOException();if(r==32)PdfExport.write(draft,out);else if(r==34)out.write(OfficeExport.docx(draft));else if(r==35)out.write(OfficeExport.xlsx(draft));else if(r==36){try(java.io.InputStream template=getAssets().open("nexus-presentation.pptx")){out.write(SlideExport.create(draft,template));}}else if(r==33)out.write(LocalDocument.csv(draft));else out.write(LocalDocument.encode(draft));}catch(Exception e){runOnUiThread(()->{if(!isDestroyed())say("No se pudo guardar el archivo.");});return;}runOnUiThread(()->{if(!isDestroyed())status.setText(r==36?"Presentación PowerPoint guardada.":r==34?"Archivo Word guardado.":r==35?"Archivo Excel guardado.":r==32?"Archivo PDF guardado.":r==33?"Archivo CSV guardado.":"Archivo TXT guardado.");});}).start();return;}
 if(result!=RESULT_OK||data==null)return;if(r==10){ArrayList<String> words=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);if(words!=null&&!words.isEmpty()){input.setText(words.get(0));execute(Command.parse(words.get(0)));}}if(r==11&&data.getData()!=null){Uri u=data.getData();new AlertDialog.Builder(this).setTitle("Compartir video").setMessage("Elige la aplicación de destino y confirma la publicación allí.").setPositiveButton("Continuar",(d,w)->{try{Intent i=new Intent(Intent.ACTION_SEND);i.setType("video/*");i.putExtra(Intent.EXTRA_STREAM,u);i.setClipData(ClipData.newRawUri("video",u));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(i,"Compartir video"));say("Selector abierto. Publicación no verificada.");}catch(Exception e){say("No pude compartir el video.");}}).setNegativeButton("Cancelar",null).show();}}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);if(!exportDraft.isEmpty()){try{b.putString("export_sealed",new MemoryVault(this).sealDraft(exportDraft));}catch(Exception ignored){}}}
 @Override protected void onResume(){super.onResume();foreground=true;}
 @Override protected void onPause(){foreground=false;stopContinuous();super.onPause();}
 @Override protected void onDestroy(){chatGeneration++;chatWorker.shutdownNow();if(wakeVoice!=null)wakeVoice.stop();if(tts!=null)tts.shutdown();super.onDestroy();}
}
