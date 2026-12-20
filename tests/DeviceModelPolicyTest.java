package mx.redcerebro.jarvis;
import java.io.*;
import java.security.*;
import java.util.HexFormat;
public class DeviceModelPolicyTest {
 static void check(boolean v){if(!v)throw new AssertionError();}
 static void fails(Throwing r)throws Exception{try{r.run();throw new AssertionError("expected failure");}catch(IOException|IllegalArgumentException expected){}}
 interface Throwing{void run()throws Exception;}
 public static void main(String[] args)throws Exception{
  long mib=1024L*1024;
  check(DeviceModelPolicy.canRun(600*mib,2000*mib,true,true));
  check(!DeviceModelPolicy.canRun(1100*mib,2000*mib,true,true));
  check(!DeviceModelPolicy.canRun(600*mib,1000*mib,true,true));
  check(!DeviceModelPolicy.canRun(600*mib,2000*mib,false,true));
  check(!DeviceModelPolicy.canRun(600*mib,2000*mib,true,false));
  byte[] bytes=new byte[(int)mib];bytes[10]=123;
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  String hash=DeviceModelPolicy.copy(new ByteArrayInputStream(bytes),out,mib,()->false);
  check(java.util.Arrays.equals(bytes,out.toByteArray()));
  check(hash.equals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))));
  fails(()->DeviceModelPolicy.copy(new ByteArrayInputStream(new byte[(int)mib+1]),new ByteArrayOutputStream(),mib,()->false));
  fails(()->DeviceModelPolicy.copy(new ByteArrayInputStream(new byte[10]),new ByteArrayOutputStream(),mib,()->false));
  fails(()->DeviceModelPolicy.copy(new ByteArrayInputStream(bytes),new ByteArrayOutputStream(),mib,()->true));
  fails(()->DeviceModelPolicy.prompt("x".repeat(1801)));
  check(DeviceModelPolicy.prompt(" hola ").equals("hola"));
  System.out.println("DeviceModelPolicy: 12 checks OK");
 }
}
