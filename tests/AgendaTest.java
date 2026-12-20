package mx.redcerebro.jarvis;
public class AgendaTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
 Agenda a=new Agenda();a.add("Visitar IMSS");a.add("Revisar\tcotización 🧠");a.toggle(1);
 Agenda b=Agenda.decode(a.encode());check(b.tasks().size()==2);check(b.tasks().get(1).done());check(b.tasks().get(1).title().equals("Revisar\tcotización 🧠"));
 b.toggle(1);check(!b.tasks().get(1).done());b.remove(0);check(b.tasks().size()==1);
 try{b.add(" ");throw new AssertionError();}catch(IllegalArgumentException expected){}
 try{Agenda.decode("x:bad");throw new AssertionError();}catch(IllegalArgumentException expected){}
 for(int i=1;i<100;i++)b.add("t"+i);try{b.add("overflow");throw new AssertionError();}catch(IllegalArgumentException expected){}
 System.out.println("Agenda OK");
 }
}
