import mx.redcerebro.jarvis.FreePolicy;
public class FreePolicyTest { public static void main(String[] args){
 String[] p={"Gemini","Groq","OpenRouter","Mistral"};
 for(String x:p)if(!FreePolicy.allowed(x,FreePolicy.defaultModel(x)))throw new AssertionError(x);
 if(FreePolicy.allowed("OpenRouter","openai/gpt-5")||FreePolicy.allowed("Grok","grok")||FreePolicy.allowed("Gemini","gemini-paid")||FreePolicy.allowed("OpenRouter","x:free/paid"))throw new AssertionError("paid");
 if(!FreePolicy.fallback(429)||!FreePolicy.fallback(503)||FreePolicy.fallback(400))throw new AssertionError("fallback");
 System.out.println("FreePolicy OK");
 }}