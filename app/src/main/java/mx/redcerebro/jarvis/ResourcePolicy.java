package mx.redcerebro.jarvis;
public final class ResourcePolicy {
 public enum Mode { NORMAL, ECO, DEFER }
 public static Mode decide(int thermal, boolean lowMemory, boolean saver, int battery, boolean charging){
  if(thermal>=4 || lowMemory || (!charging && battery>=0 && battery<=5)) return Mode.DEFER;
  if(thermal>=2 || saver || (!charging && battery>=0 && battery<=20)) return Mode.ECO;
  return Mode.NORMAL;
 }
 public static int attempts(Mode m){return m==Mode.DEFER?0:m==Mode.ECO?1:3;}
}
