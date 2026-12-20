package mx.redcerebro.jarvis;
public final class FreePolicy {
 public static boolean allowed(String provider,String model){
 if(model==null)return false;
 switch(provider){
 case "Gemini": return model.equals("gemini-2.5-flash-lite")||model.equals("gemini-2.5-flash");
 case "Groq": return model.equals("openai/gpt-oss-20b")||model.equals("openai/gpt-oss-120b");
 case "OpenRouter": return model.matches("[A-Za-z0-9._/-]{1,90}:free")||model.equals("openrouter/free");
 case "Mistral": return model.equals("mistral-small-latest");
 default:return false;
 }}
 public static String defaultModel(String p){switch(p){case "Gemini":return "gemini-2.5-flash-lite";case "Groq":return "openai/gpt-oss-20b";case "OpenRouter":return "openrouter/free";case "Mistral":return "mistral-small-latest";default:throw new IllegalArgumentException();}}
 public static boolean fallback(int status){return status==401||status==403||status==404||status==408||status==429||status>=500&&status<=599;}
}
