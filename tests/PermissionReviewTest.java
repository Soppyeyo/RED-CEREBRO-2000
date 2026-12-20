package mx.redcerebro.jarvis;
public class PermissionReviewTest{
 static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
 String r=PermissionReview.report(new String[]{"android.permission.CAMERA","android.permission.RECORD_AUDIO","android.permission.INTERNET"},new int[]{2,0,2},2);
 check(r.contains("Cámara — Concedido")&&r.contains("Micrófono — No concedido")&&!r.contains("android.permission.INTERNET"));
 check(PermissionReview.report(new String[]{"android.permission.READ_SMS"},null,2).contains("Estado desconocido"));
 check(PermissionReview.report(null,null,2).contains("No es un análisis de malware"));
 System.out.println("PermissionReview OK");
 }
}
