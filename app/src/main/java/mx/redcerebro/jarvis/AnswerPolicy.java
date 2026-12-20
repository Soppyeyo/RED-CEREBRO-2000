package mx.redcerebro.jarvis;
public final class AnswerPolicy {
 private AnswerPolicy(){}
 public static boolean useMemory(String prompt, boolean fresh){
 return !fresh && LearningPolicy.reusable(prompt) && TaskProfile.detect(prompt)!=TaskProfile.Mode.RESEARCH;
 }
 public static String unavailable(boolean fresh, boolean connected){
 return fresh && !connected ? "Señor, una respuesta nueva requiere un motor generativo configurado. No he consultado la memoria." : "No tengo una respuesta local guardada para esa pregunta.";
 }
}
