import mx.redcerebro.jarvis.Experience;
public class ExperienceTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
 Experience e=new Experience(" Abrir cámara ","Paso 1","Funcionó",true);
 check(e.matches("ABRIR CÁMARA"));check(!e.matches("abrir"));check(e.display().contains("Éxito reportado"));
 check(new Experience("a","b","c",false).display().contains("Fallo reportado"));
 try{new Experience("","b","c",true);throw new AssertionError();}catch(IllegalArgumentException expected){}
 try{new Experience("a","x".repeat(8001),"c",true);throw new AssertionError();}catch(IllegalArgumentException expected){}
 System.out.println("6 checks passed");
 }}
