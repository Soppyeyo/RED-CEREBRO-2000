package mx.redcerebro.jarvis;
import java.io.*;
public class VisionLimitsTest{
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] a)throws Exception{
 check(VisionLimits.sample(1000,1000)==1);
 check(VisionLimits.sample(4000,3000)==2);
 check(VisionLimits.sample(100000,100000)==64);
 check(VisionLimits.read(new ByteArrayInputStream(new byte[]{1})).length==1);
 try{VisionLimits.sample(0,100);throw new AssertionError();}catch(IllegalArgumentException expected){}
 try{VisionLimits.read(new ByteArrayInputStream(new byte[VisionLimits.MAX_BYTES+1]));throw new AssertionError();}catch(IOException expected){}
 try{VisionLimits.read(new ByteArrayInputStream(new byte[0]));throw new AssertionError();}catch(IOException expected){}
 System.out.println("VisionLimits OK");
 }
}
