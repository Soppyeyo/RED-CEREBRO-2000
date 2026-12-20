import mx.redcerebro.jarvis.Decision;
public class DecisionTest {public static void main(String[] args){new Decision("click",0,"");new Decision("type",99,"hola");new Decision("done",-1,"");int n=0;for(String a:new String[]{"delete","click","done","type"}){try{new Decision(a,-2,"");}catch(IllegalArgumentException e){n++;}}if(n!=4)throw new AssertionError();System.out.println("7 checks passed");}}
