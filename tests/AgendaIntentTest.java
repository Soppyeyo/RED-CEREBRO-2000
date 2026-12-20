package mx.redcerebro.jarvis;
public class AgendaIntentTest{
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  check(AgendaIntent.parse("Jarvis, añade una tarea: visitar IMSS").title().equals("visitar IMSS"));
  check(AgendaIntent.parse("anota pendiente llamar").kind().equals("add"));
  check(AgendaIntent.parse("Muéstrame mis tareas").kind().equals("list"));
  check(AgendaIntent.parse("abre mi agenda").kind().equals("list"));
  check(AgendaIntent.parse("¿cómo agrego una tarea?")==null);
  check(AgendaIntent.parse("no agregues una tarea: llamar")==null);
  check(AgendaIntent.parse("agrega una tarea:   ")==null);
  check(AgendaIntent.parse("agrega una tarea: "+"x".repeat(301))==null);
  System.out.println("AgendaIntent: 8 checks OK");
 }
}
