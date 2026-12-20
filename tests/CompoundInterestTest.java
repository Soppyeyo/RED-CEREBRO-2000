package mx.redcerebro.jarvis;
public class CompoundInterestTest {
 public static void main(String[] args){
 check("interés compuesto de 12000 al 12% durante 2 años","15052.80");
 check("interes compuesto de 13000 al 59% durante 1 año","20670.00");
 check("interés compuesto de 100 al 0% durante 3 años","100.00");
 check("interés compuesto de 100 al 10% durante 99 años","admite");
 if(FinanceMath.answer("interés compuesto mensual de 100 al 10% durante 2 años")!=null)throw new AssertionError();
 }
 static void check(String q,String expected){String a=FinanceMath.answer(q);if(a==null||!a.contains(expected))throw new AssertionError(a);}
}
