package mx.redcerebro.jarvis;
import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
public final class ModelClient {
 public static Decision propose(String endpoint,String key,String model,String goal,JSONObject screen)throws Exception{
 return (Decision)exchange(endpoint,key,model,goal,screen,null); }
 public static String chat(String endpoint,String key,String model,String prompt,String instruction)throws Exception{ return (String)exchange(endpoint,key,model,prompt,null,instruction); }
 private static Object exchange(String endpoint,String key,String model,String goal,JSONObject screen,String instruction)throws Exception{
 URI uri=new URI(endpoint);
 if(!"https".equals(uri.getScheme())||uri.getHost()==null||uri.getUserInfo()!=null)throw new IllegalArgumentException("Se requiere HTTPS");
 if(!(instruction==null?"/v1/chat/completions":"/v1/jarvis/chat").equals(uri.getPath())||uri.getPort()!=8765||!uri.getHost().matches("192\\.168\\.[0-9]{1,3}\\.[0-9]{1,3}|10\\.[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}|172\\.(1[6-9]|2[0-9]|3[01])\\.[0-9]{1,3}\\.[0-9]{1,3}"))throw new IllegalArgumentException("Solo servidor LAN privado");
 String[] credentials=key.split(":",-1);if(credentials.length!=2||!credentials[0].matches("[a-f0-9]{64}")||!credentials[1].matches("[a-f0-9]{64}"))throw new IllegalArgumentException("Token y huella requeridos");
 if(goal.isBlank()||goal.length()>(instruction==null?2000:8000)||model.isBlank())throw new IllegalArgumentException("Configuración inválida");
 JSONObject payload=new JSONObject().put("model",model).put("temperature",0).put("max_tokens",instruction==null?300:1024).put("messages",new JSONArray()
 .put(new JSONObject().put("role","system").put("content",instruction==null?Decision.instruction():instruction))
 .put(new JSONObject().put("role","user").put("content",instruction==null?new JSONObject().put("goal",goal).put("screen",screen).toString():goal)));
 javax.net.ssl.HttpsURLConnection c=(javax.net.ssl.HttpsURLConnection)uri.toURL().openConnection();
 javax.net.ssl.SSLContext tls=javax.net.ssl.SSLContext.getInstance("TLS");
 tls.init(null,new javax.net.ssl.TrustManager[]{new javax.net.ssl.X509TrustManager(){
 public java.security.cert.X509Certificate[] getAcceptedIssuers(){return new java.security.cert.X509Certificate[0];}
 public void checkClientTrusted(java.security.cert.X509Certificate[] chain,String auth)throws java.security.cert.CertificateException{throw new java.security.cert.CertificateException();}
 public void checkServerTrusted(java.security.cert.X509Certificate[] chain,String auth)throws java.security.cert.CertificateException{
 try{chain[0].checkValidity();byte[] hash=java.security.MessageDigest.getInstance("SHA-256").digest(chain[0].getEncoded());StringBuilder hex=new StringBuilder();for(byte b:hash)hex.append(String.format(java.util.Locale.ROOT,"%02x",b&255));if(!hex.toString().equals(credentials[1]))throw new java.security.cert.CertificateException("Huella incorrecta");}catch(Exception e){throw new java.security.cert.CertificateException(e);}
 }}},null);
 c.setSSLSocketFactory(tls.getSocketFactory());
 // El certificado se identifica exclusivamente por la huella introducida por el usuario.
 c.setHostnameVerifier((host,session)->host.equals(uri.getHost()));
 try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(10000);c.setReadTimeout(120000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Authorization","Bearer "+credentials[0]);
 try(OutputStream o=c.getOutputStream()){o.write(payload.toString().getBytes(StandardCharsets.UTF_8));}
 if(c.getResponseCode()!=200)throw new IOException("Proveedor HTTP "+c.getResponseCode());
 ByteArrayOutputStream out=new ByteArrayOutputStream();try(InputStream in=c.getInputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>65536)throw new IOException("Respuesta demasiado grande");out.write(b,0,n);}}
 JSONObject reply=new JSONObject(out.toString("UTF-8"));String content=reply.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content"); if(instruction!=null){if(content.isBlank())throw new IOException("Respuesta vacía");return content;} JSONObject d=new JSONObject(content);
 return new Decision(d.getString("action"),d.getInt("id"),d.getString("text"));
 }finally{c.disconnect();}
 }
}
