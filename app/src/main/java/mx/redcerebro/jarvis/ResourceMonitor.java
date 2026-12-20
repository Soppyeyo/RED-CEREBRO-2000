package mx.redcerebro.jarvis;
import android.app.ActivityManager;
import android.content.Context;
import android.os.*;
final class ResourceMonitor {
 static ResourcePolicy.Mode mode(Context c){
  PowerManager pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);
  BatteryManager bm=(BatteryManager)c.getSystemService(Context.BATTERY_SERVICE);
  ActivityManager am=(ActivityManager)c.getSystemService(Context.ACTIVITY_SERVICE);
  ActivityManager.MemoryInfo info=new ActivityManager.MemoryInfo();
  if(am!=null)am.getMemoryInfo(info);
  int thermal=pm!=null&&Build.VERSION.SDK_INT>=29?pm.getCurrentThermalStatus():0;
  int battery=bm==null?-1:bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
  return ResourcePolicy.decide(thermal,info.lowMemory,pm!=null&&pm.isPowerSaveMode(),battery,bm!=null&&bm.isCharging());
 }
}
