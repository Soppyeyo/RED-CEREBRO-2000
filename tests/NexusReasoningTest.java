import mx.redcerebro.jarvis.*;
import java.util.*;
public class NexusReasoningTest{
 public static void main(String[] args){
 if(!NexusReasoning.rank(List.of("Gemini","Groq"),true).equals(List.of("Groq","Gemini")))throw new AssertionError();
 if(!NexusReasoning.rank(List.of("Groq","Gemini"),false).equals(List.of("Gemini","Groq")))throw new AssertionError();
 if(!NexusReasoning.valid(new Decision("click",2,""),2,true,false,false))throw new AssertionError();
 if(NexusReasoning.valid(new Decision("click",2,""),2,false,true,false))throw new AssertionError();
 if(NexusReasoning.valid(new Decision("type",2,""),2,false,true,false))throw new AssertionError();
 if(NexusReasoning.valid(new Decision("scroll",2,""),3,false,false,true))throw new AssertionError();
 if(!NexusReasoning.terminal(new Decision("stop",-1,"")))throw new AssertionError();
 System.out.println("7 checks passed");
 }}
