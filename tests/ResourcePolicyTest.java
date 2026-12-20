import mx.redcerebro.jarvis.ResourcePolicy;
import static mx.redcerebro.jarvis.ResourcePolicy.Mode.*;
public class ResourcePolicyTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
 check(ResourcePolicy.decide(0,false,false,80,false)==NORMAL);
 check(ResourcePolicy.decide(4,false,false,80,true)==DEFER);
 check(ResourcePolicy.decide(0,true,false,80,true)==DEFER);
 check(ResourcePolicy.decide(2,false,false,80,true)==ECO);
 check(ResourcePolicy.decide(0,false,true,80,true)==ECO);
 check(ResourcePolicy.decide(0,false,false,5,false)==DEFER);
 check(ResourcePolicy.decide(0,false,false,20,false)==ECO);
 check(ResourcePolicy.decide(0,false,false,5,true)==NORMAL);
 check(ResourcePolicy.attempts(ECO)==1 && ResourcePolicy.attempts(DEFER)==0 && ResourcePolicy.attempts(NORMAL)==3);
 System.out.println("9 pruebas OK");
 }}
