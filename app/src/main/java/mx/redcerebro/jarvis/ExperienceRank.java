package mx.redcerebro.jarvis;
import java.util.*;
final class ExperienceRank {
 static double score(String query,String goal){
  if(query==null||goal==null)return 0;
  if(KnowledgeIndex.exact(query,goal))return 2;
  Set<String> a=KnowledgeIndex.concepts(query),b=KnowledgeIndex.concepts(goal);
  Set<String> common=new HashSet<>(a);common.retainAll(b);
  if(common.size()<2)return 0;
  double s=KnowledgeIndex.related(query,goal);
  return s>=0.70?s:0;
 }
 record Match(Experience experience,double score){}
 static void offer(List<Match> matches,Experience e,String query){
  double s=score(query,e.goal());if(s==0)return;
  matches.add(new Match(e,s));
  matches.sort(Comparator.comparingDouble(Match::score).reversed());
  if(matches.size()>3)matches.remove(matches.size()-1);
 }
 static String render(List<Match> matches){
  if(matches.isEmpty())return null;
  StringJoiner j=new StringJoiner("\n\n");
  for(Match m:matches)j.add((m.score()==2?"Coincidencia exacta normalizada":"Experiencia relacionada (verificar antes de reutilizar)")+"\n"+m.experience().display());
  return j.toString();
 }
}
