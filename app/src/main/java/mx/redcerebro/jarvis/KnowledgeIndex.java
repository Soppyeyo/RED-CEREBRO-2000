package mx.redcerebro.jarvis;
import java.util.*;
import java.text.Normalizer;
final class KnowledgeIndex {
 static String normalize(String s){return Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]"," ").trim().replaceAll(" +"," ");}
 static Set<String> words(String s){Set<String> w=new HashSet<>(Arrays.asList(normalize(s).split(" ")));w.removeAll(Arrays.asList("","el","la","de","que","un","una","jarvis","como","para","en","y","los","las"));return w;}
 static Set<String> critical(String s){Set<String> out=new HashSet<>(); java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?<![\\p{L}\\p{N}])[+-]?\\d+(?:[.,]\\d+)*%?|\\b(?:no|sin|nunca|jamas|excepto)\\b").matcher(Normalizer.normalize(s,Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase(Locale.ROOT));while(m.find())out.add(m.group());return out;}
 static boolean compatible(String a,String b){return critical(a).equals(critical(b));}
 static Set<String> concepts(String s){
  Set<String> out=new HashSet<>();
  for(String w:words(s))out.add(switch(w){
   case "ordenador","computadora","computador","pc" -> "computadora";
   case "celular","movil","telefono" -> "telefono";
   case "archivo","fichero" -> "archivo";
   case "guardar","almacenar" -> "guardar";
   case "borrar","eliminar" -> "eliminar";
   case "instalar","instalacion" -> "instalar";
   case "configurar","configuracion" -> "configurar";
   default -> w;
  });
  return out;
 }
 static double related(String a,String b){
  if(!compatible(a,b))return 0;
  Set<String> x=concepts(a),y=concepts(b),common=new HashSet<>(x);common.retainAll(y);
  if(common.size()<2)return 0;
  return common.size()/Math.sqrt((double)x.size()*y.size());
 }
 static double score(String a,String b){if(!compatible(a,b))return 0;Set<String>x=words(a),y=words(b);if(x.isEmpty()||y.isEmpty())return 0;Set<String> both=new HashSet<>(x);both.retainAll(y);return both.size()/Math.sqrt((double)x.size()*y.size());}
 static boolean exact(String a,String b){return compatible(a,b)&&!normalize(a).isEmpty()&&normalize(a).equals(normalize(b));}
}
