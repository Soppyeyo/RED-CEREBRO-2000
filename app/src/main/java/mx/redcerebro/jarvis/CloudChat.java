package mx.redcerebro.jarvis;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public final class CloudChat {
 public static final class HttpFailure extends IOException { public final int status; HttpFailure(int status){super("HTTP "+status);this.status=status;} }
 public static String ask(String provider,String key,String model,String prompt)throws Exception{
 return ask(provider,key,model,prompt,TaskProfile.Mode.GENERAL);
 }
 public static String ask(String provider,String key,String model,String prompt,TaskProfile.Mode mode)throws Exception{
 return request(provider,key,model,prompt,TaskProfile.instruction(mode),8000);
 }
 static String request(String provider,String key,String model,String prompt,String instruction,int limit)throws Exception{
 if(key.isBlank()||key.length()>512||key.contains("\n")||key.contains("\r")||!FreePolicy.allowed(provider,model)||prompt.isBlank()||prompt.length()>limit)throw new IllegalArgumentException("Configuración inválida");
 boolean gemini=provider.equals("Gemini");
 if(!FreePolicy.allowed(provider,model))throw new IllegalArgumentException("Proveedor bloqueado por presupuesto cero");
 String url=gemini?"https://generativelanguage.googleapis.com/v1beta/models/"+model+":generateContent":provider.equals("Groq")?"https://api.groq.com/openai/v1/chat/completions":provider.equals("OpenRouter")?"https://openrouter.ai/api/v1/chat/completions":"https://api.mistral.ai/v1/chat/completions";

 JSONObject p=gemini?new JSONObject().put("systemInstruction",new JSONObject().put("parts",new JSONArray().put(new JSONObject().put("text",instruction)))).put("contents",new JSONArray().put(new JSONObject().put("parts",new JSONArray().put(new JSONObject().put("text",prompt))))).put("generationConfig",new JSONObject().put("maxOutputTokens",1536)):
 new JSONObject().put("model",model).put("max_tokens",1536).put("messages",new JSONArray().put(new JSONObject().put("role","system").put("content",instruction)).put(new JSONObject().put("role","user").put("content",prompt)));
 javax.net.ssl.HttpsURLConnection c=(javax.net.ssl.HttpsURLConnection)new URL(url).openConnection();
 try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(10000);c.setReadTimeout(30000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty(gemini?"x-goog-api-key":"Authorization",gemini?key:"Bearer "+key);
 try(OutputStream o=c.getOutputStream()){o.write(p.toString().getBytes(StandardCharsets.UTF_8));}
 int code=c.getResponseCode();if(code!=200)throw new HttpFailure(code);
 ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>65536)throw new IOException("Respuesta extensa");out.write(b,0,n);}}
 JSONObject r=new JSONObject(out.toString("UTF-8"));
 return gemini?r.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text"):r.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
 }finally{c.disconnect();}
 }
}
