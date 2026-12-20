package mx.redcerebro.jarvis;
final class NoticePolicy {
 static boolean allowed(boolean enabled, boolean locked, boolean selected, boolean secret, boolean ongoing, boolean group) {
 return enabled && !locked && selected && !secret && !ongoing && !group;
 }
 static boolean sensitive(String s) { return s!=null && (s.toLowerCase(java.util.Locale.ROOT).matches("(?s).*(código|codigo|verification|verificación|otp|contraseña|password|pin de|one.time|security code).*") || s.matches("(?s).*\\b[0-9]{4,8}\\b.*")); }
 static String clean(String s) {
 if(s==null)return "";
 String clean=s.replaceAll("[\\p{Cntrl}]", " ").trim(); return clean.substring(0,Math.min(300,clean.length()));
 }
}
