package mx.redcerebro.jarvis;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.*;
import android.os.Bundle;
import org.json.*;
import java.util.*;
public class AgentService extends AccessibilityService {
 static AgentService instance;
 android.view.WindowManager wm; android.widget.LinearLayout panel;
 long generation=0; boolean busy=false; int steps=0; String lastAction="";
 void startSession(String expected){
 stopSession(); steps=0; lastAction=""; wm=(android.view.WindowManager)getSystemService(WINDOW_SERVICE);
 panel=new android.widget.LinearLayout(this);panel.setOrientation(1);panel.setBackgroundColor(0xff082333);
 android.widget.Button scan=new android.widget.Button(this);scan.setText("JARVIS · Leer pantalla");
 android.widget.Button stop=new android.widget.Button(this);stop.setText("Detener");
 panel.addView(scan);panel.addView(stop);
 android.widget.Button ai=new android.widget.Button(this);ai.setText("IA · Proponer acción");panel.addView(ai);ai.setOnClickListener(v->askModel(expected));
 android.widget.Button mobile=new android.widget.Button(this);mobile.setText("IA móvil · objetivo");panel.addView(mobile);mobile.setOnClickListener(v->askMobile(expected));
 stop.setOnClickListener(v->stopSession());
 scan.setOnClickListener(v->{try{
 JSONArray a=observe(expected).getJSONArray("elements");
 ArrayList<String> labels=new ArrayList<>();ArrayList<JSONObject> choices=new ArrayList<>();
 for(int i=0;i<a.length();i++){JSONObject item=a.getJSONObject(i);if(item.optBoolean("click")||item.optBoolean("edit")||item.optBoolean("scroll")){choices.add(item);labels.add(item.optString("label"));}}
 android.app.AlertDialog d=new android.app.AlertDialog.Builder(this).setTitle("Selecciona control").setItems(labels.toArray(new String[0]),(di,k)->choose(expected,choices.get(k))).setNegativeButton("Cancelar",null).create();
 d.getWindow().setType(android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.show();
 }catch(Exception e){android.widget.Toast.makeText(this,e.getMessage(),0).show();}});
 android.view.WindowManager.LayoutParams lp=new android.view.WindowManager.LayoutParams(-2,-2,android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,android.graphics.PixelFormat.TRANSLUCENT);lp.gravity=android.view.Gravity.TOP|android.view.Gravity.RIGHT;wm.addView(panel,lp);
 }
 void askMobile(String expected){
 if(busy||steps>=20||!MobilePlanner.available()){android.widget.Toast.makeText(this,"Configura IA móvil o inicia nueva sesión",0).show();return;}
 android.widget.EditText goal=new android.widget.EditText(this);goal.setHint("Objetivo autorizado");
 android.app.AlertDialog d=new android.app.AlertDialog.Builder(this).setTitle("Control con IA móvil").setMessage("Las etiquetas visibles y el objetivo se enviarán a proveedores configurados, incluso de respaldo. No uses datos privados ni pantallas sensibles. Cada acción requiere confirmación.").setView(goal).setNegativeButton("Cancelar",null).setPositiveButton("Autorizar sesión",(di,w)->{String g=goal.getText().toString().trim();if(!g.isEmpty()&&g.length()<=2000)queryNext(expected,null,null,null,g);}).create();
 d.getWindow().setType(android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.show();
 }
 void askModel(String expected){
 if(busy||steps>=20)return;
 android.widget.LinearLayout fields=new android.widget.LinearLayout(this);fields.setOrientation(1);
 android.widget.EditText url=new android.widget.EditText(this), key=new android.widget.EditText(this), model=new android.widget.EditText(this), goal=new android.widget.EditText(this);
 url.setHint("https://IP-DE-TU-MAC:8765/v1/chat/completions");key.setHint("Token:huella TLS (no se guarda)");key.setInputType(129);model.setHint("Modelo (llama3.2:3b)");model.setText("llama3.2:3b");goal.setHint("Objetivo");
 for(android.widget.EditText e:new android.widget.EditText[]{url,key,model,goal})fields.addView(e);
 android.app.AlertDialog d=new android.app.AlertDialog.Builder(this).setTitle("IA privada: servidor Mac").setMessage("Se enviarán etiquetas visibles y tu objetivo a tu servidor privado. No uses pantallas sensibles.").setView(fields).setNegativeButton("Cancelar",null).setPositiveButton("Autorizar consulta",(di,w)->{
 final String u=url.getText().toString(), k=key.getText().toString(), m=model.getText().toString(), g=goal.getText().toString();key.setText("");
 queryNext(expected,u,k,m,g);
 }).create();d.getWindow().setType(android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.show();
 }
 void queryNext(String expected,String u,String k,String m,String g){
 if(busy||steps>=20)return;
 final long token=generation;busy=true;
 new android.os.Handler(getMainLooper()).postDelayed(()->{
 if(token!=generation)return;
 try{JSONObject snapshot=observe(expected).put("previous_action",lastAction).put("step",steps);
 new Thread(()->{try{Decision result=u==null?MobilePlanner.propose(g,snapshot):ModelClient.propose(u,k,m,g,snapshot);
 new android.os.Handler(getMainLooper()).post(()->{if(token!=generation)return;busy=false;review(expected,result,snapshot,token,()->queryNext(expected,u,k,m,g));});
 }catch(Exception ex){new android.os.Handler(getMainLooper()).post(()->{if(token==generation){busy=false;android.widget.Toast.makeText(this,"Servidor no disponible o respuesta inválida",0).show();}});}}).start();
 }catch(Exception ex){busy=false;android.widget.Toast.makeText(this,"Pantalla no disponible",0).show();}
 },900);
 }
 void review(String expected,Decision result,JSONObject snapshot,long token,Runnable next){
 if(result.action().equals("done")||result.action().equals("stop")){android.widget.Toast.makeText(this,"IA propone finalizar; verifica el resultado",0).show();return;}
 try{JSONArray a=snapshot.getJSONArray("elements");JSONObject item=null;for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);if(x.getInt("id")==result.id())item=x;}
 if(item==null)return;
 final JSONObject chosen=item;
 android.app.AlertDialog d=new android.app.AlertDialog.Builder(this).setTitle("Confirmar propuesta IA").setMessage(result.action()+" · "+chosen.optString("label")+"\\n"+result.text()).setNegativeButton("Cancelar",null).setPositiveButton("Ejecutar",(di,w)->{
 if(token!=generation||steps>=20)return;
 try{JSONObject fresh=observe(expected);JSONArray list=fresh.getJSONArray("elements");boolean same=false;for(int i=0;i<list.length();i++){JSONObject x=list.getJSONObject(i);if(x.toString().equals(chosen.toString()))same=true;}
 if(!same)throw new IllegalStateException("Pantalla cambió");
 boolean ok=act(expected,new JSONObject().put("action",result.action()).put("id",result.id()).put("text",result.text()),steps++);android.widget.Toast.makeText(this,ok?"Acción aceptada; comprobando pantalla":"Acción rechazada",0).show();if(ok){lastAction=result.action()+" · "+chosen.optString("label");if(steps<20)next.run();}
 }catch(Exception ex){android.widget.Toast.makeText(this,"Acción no ejecutada",0).show();}
 }).create();d.getWindow().setType(android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.show();
 }catch(Exception ex){android.widget.Toast.makeText(this,"Propuesta inválida",0).show();}
 }
 void choose(String expected,JSONObject item){
 final long token=generation;
 android.widget.EditText edit=new android.widget.EditText(this);
 boolean typing=item.optBoolean("edit");
 android.app.AlertDialog.Builder b=new android.app.AlertDialog.Builder(this).setTitle("Autorizar acción").setMessage(item.optString("label"));
 if(typing)b.setView(edit);
 android.app.AlertDialog d=b.setPositiveButton("Ejecutar",(di,w)->{try{if(token!=generation||steps>=20)return;JSONObject a=new JSONObject().put("id",item.getInt("id")).put("action",typing?"type":item.optBoolean("click")?"click":"scroll").put("text",edit.getText().toString());boolean ok=act(expected,a,steps++);android.widget.Toast.makeText(this,ok?"Acción aceptada; verifica resultado":"Acción rechazada",0).show();}catch(Exception e){android.widget.Toast.makeText(this,"Error de acción",0).show();}}).setNegativeButton("Cancelar",null).create();
 d.getWindow().setType(android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);d.show();
 }
 void stopSession(){generation++;busy=false;clear();if(panel!=null){wm.removeView(panel);panel=null;}}

 private final ArrayList<AccessibilityNodeInfo> nodes=new ArrayList<>();
 private String pkg="";
 @Override protected void onServiceConnected(){instance=this;}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){stopSession();}
 @Override public void onDestroy(){stopSession();instance=null;super.onDestroy();}
 void clear(){for(AccessibilityNodeInfo n:nodes)n.recycle();nodes.clear();}
 JSONObject observe(String expected)throws JSONException{
 clear(); AccessibilityNodeInfo root=getRootInActiveWindow();
 if(root==null)throw new IllegalStateException("Pantalla no disponible");
 pkg=String.valueOf(root.getPackageName());
 if(!pkg.equals(expected)){root.recycle();throw new IllegalStateException("Aplicación fuera de autorización");}
 JSONArray items=new JSONArray(); walk(root,items,0);
 return new JSONObject().put("package",pkg).put("elements",items);
 }
 void walk(AccessibilityNodeInfo n,JSONArray a,int depth)throws JSONException{
 if(depth>25||nodes.size()>=100||n.isPassword()){n.recycle();return;}
 int id=nodes.size();nodes.add(n);
 if(n.isVisibleToUser()){
 String label=(n.isEditable()?"[campo editable]":String.valueOf(n.getText()))+" "+String.valueOf(n.getContentDescription());
 a.put(new JSONObject().put("id",id).put("label",label.substring(0,Math.min(300,label.length()))).put("click",n.isClickable()).put("edit",n.isEditable()).put("scroll",n.isScrollable()));
 }
 for(int i=0;i<n.getChildCount()&&nodes.size()<100;i++){AccessibilityNodeInfo c=n.getChild(i);if(c!=null)walk(c,a,depth+1);}
 }
 boolean act(String expected,JSONObject a,int step)throws JSONException{
 AccessibilityNodeInfo root=getRootInActiveWindow();if(root==null)return false;
 String actual=String.valueOf(root.getPackageName());root.recycle();
 String action=a.getString("action");
 if(!AgentPolicy.allowed(expected,actual,action,step)||!expected.equals(pkg))return false;
 int id=a.getInt("id");if(id<0||id>=nodes.size())return false;
 AccessibilityNodeInfo n=nodes.get(id);if(!n.refresh()||!n.isVisibleToUser()||n.isPassword()||!expected.equals(String.valueOf(n.getPackageName())))return false;
 if(action.equals("click")&&n.isClickable())return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);
 if(action.equals("scroll")&&n.isScrollable())return n.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
 if(action.equals("type")&&n.isEditable()){String text=a.getString("text");if(text.length()>2000)return false;Bundle b=new Bundle();b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,text);return n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,b);}
 return false;
 }
}