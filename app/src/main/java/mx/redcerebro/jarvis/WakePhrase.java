package mx.redcerebro.jarvis;
import java.util.regex.*;
public final class WakePhrase {
 private static final Pattern P=Pattern.compile("^\\s*jarvis(?:[\\s,.:;!]+(.*))?\\s*$",Pattern.CASE_INSENSITIVE|Pattern.UNICODE_CASE);
 public static String command(String speech){if(speech==null)return null;Matcher m=P.matcher(speech);if(!m.matches())return null;return m.group(1)==null?"":m.group(1).trim();}
}
