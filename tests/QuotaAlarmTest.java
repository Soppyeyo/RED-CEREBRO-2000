import mx.redcerebro.jarvis.*;
public class QuotaAlarmTest{
 public static void main(String[] args){
 Quota q=new Quota();for(int i=0;i<30;i++)if(!q.reserve("A",0))throw new AssertionError();
 if(q.reserve("A",0)||!q.reserve("B",0)||!q.reserve("A",86400000))throw new AssertionError();
 q.failure("B",429,86400000);if(q.reserve("B",86400001)||!q.reserve("B",90000000))throw new AssertionError();
 if(LocalAssistant.alarm("Jarvis, pon una alarma a las 07:30").hour()!=7||LocalAssistant.alarm("pon alarma a las 25:00")!=null)throw new AssertionError();
 System.out.println("QuotaAlarmTest OK");
 }}
