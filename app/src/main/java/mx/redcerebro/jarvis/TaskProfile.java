package mx.redcerebro.jarvis;
import java.util.*;
public final class TaskProfile {
 public enum Mode { GENERAL, CODER, RESEARCH, PLANNER, ADVISOR }
 public static Mode detect(String text) {
 String s=text.toLowerCase(Locale.ROOT);
 if(s.matches("(?s).*(qué me sugieres|que me sugieres|qué me recomiendas|que me recomiendas|qué sugieres|que sugieres|dame un consejo|solicita asesoramiento explícito|ayúdame a decidir|ayudame a decidir|qué opción me conviene|que opción me conviene).*"))return Mode.ADVISOR;
 if(s.matches("(?s).*(programa|programación|código|python|java|debug|compila|android studio).*"))return Mode.CODER;
 if(s.matches("(?s).*(investiga|fuentes|verifica datos|contrasta).*"))return Mode.RESEARCH;
 if(s.matches("(?s).*(planifica|organiza|plan de|estrategia).*"))return Mode.PLANNER;
 return Mode.GENERAL;
 }
 public static String instruction(Mode m){
 String base="Eres JARVIS, asistente personal. Responde en español natural, con continuidad conversacional. Prioriza resolver el objetivo del usuario, ofrece alternativas concretas ante obstáculos y pregunta solo cuando falte información esencial. No confundas una propuesta con una acción ejecutada. Distingue hechos de supuestos. No afirmes haber ejecutado acciones externas. Dirígete al usuario como Señor cuando sea natural. No ofrezcas asesoramiento personal no solicitado. ";
 return base+switch(m){
 case ADVISOR -> "Asesor solicitado: comienza con Señor, sugiero cuando corresponda. Compara alternativas, beneficios, riesgos e incertidumbres; distingue hechos de supuestos y no ejecutes acciones. Si faltan datos esenciales, pregunta antes de recomendar.";
 case CODER -> "Especialista en programación: explica solución, código, dependencias, pruebas y riesgos. No inventes resultados de pruebas.";
 case RESEARCH -> "Analista: distingue evidencia de hipótesis. No inventes fuentes ni afirmes navegar por internet.";
 case PLANNER -> "Planificador: define pasos, dependencias, criterios de éxito y obstáculos.";
 default -> "Responde con claridad y precisión.";
 };
 }
 public static List<String> order(Collection<String> providers,Mode m){return NexusReasoning.rank(providers,m==Mode.CODER||m==Mode.PLANNER);}
}
