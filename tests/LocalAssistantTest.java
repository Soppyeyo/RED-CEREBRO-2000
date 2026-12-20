import mx.redcerebro.jarvis.LocalAssistant;
public class LocalAssistantTest {
 public static void main(String[] args){
 if(LocalAssistant.timer("Jarvis, pon un temporizador de 5 minutos").seconds()!=300)throw new AssertionError();
 if(LocalAssistant.timer("crea un temporizador de 2 horas").seconds()!=7200)throw new AssertionError();
 if(LocalAssistant.timer("pon un temporizador de 0 segundos")!=null)throw new AssertionError();
 if(LocalAssistant.timer("pon un temporizador de 25 horas")!=null)throw new AssertionError();
 if(!LocalAssistant.retryable(429)||!LocalAssistant.retryable(503)||LocalAssistant.retryable(401)||LocalAssistant.retryable(402))throw new AssertionError();
 System.out.println("5 grupos de pruebas OK");
 }}
