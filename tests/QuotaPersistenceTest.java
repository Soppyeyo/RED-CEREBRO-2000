import mx.redcerebro.jarvis.Quota;
public class QuotaPersistenceTest {
 static class S implements Quota.Store {String value="";boolean ok=true;public String read(){return value;}public boolean write(String v){if(!ok)return false;value=v;return true;}}
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){S s=new S();Quota q=new Quota();q.attach(s);long t=86400000L*100;for(int i=0;i<30;i++)check(q.reserve("Gemini",t));Quota r=new Quota();r.attach(s);check(!r.reserve("Gemini",t));check(r.reserve("Groq",t));r.failure("Groq",429,t);Quota a=new Quota();a.attach(s);check(!a.reserve("Groq",t+1));check(a.reserve("Gemini",t+86400000L));check(!a.reserve("Gemini",t));s.ok=false;check(!a.reserve("Groq",t+86400000L));check(!a.reserve("Mistral",t+86400000L));System.out.println("Quota persistence OK");}
}
