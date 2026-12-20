package mx.redcerebro.jarvis;
import java.util.*;
/** Explanations, not malware classification. */
public final class PermissionReview {
 public static String category(String permission){
  if(permission==null)return "";
  switch(permission){
   case "android.permission.RECORD_AUDIO":return "Micrófono";
   case "android.permission.CAMERA":return "Cámara";
   case "android.permission.ACCESS_FINE_LOCATION":case "android.permission.ACCESS_COARSE_LOCATION":case "android.permission.ACCESS_BACKGROUND_LOCATION":return "Ubicación";
   case "android.permission.READ_CONTACTS":case "android.permission.WRITE_CONTACTS":return "Contactos";
   case "android.permission.READ_SMS":case "android.permission.SEND_SMS":case "android.permission.RECEIVE_SMS":return "Mensajes SMS";
   case "android.permission.READ_CALL_LOG":case "android.permission.WRITE_CALL_LOG":case "android.permission.CALL_PHONE":return "Llamadas";
   case "android.permission.READ_MEDIA_IMAGES":case "android.permission.READ_MEDIA_VIDEO":case "android.permission.READ_MEDIA_AUDIO":case "android.permission.READ_EXTERNAL_STORAGE":case "android.permission.MANAGE_EXTERNAL_STORAGE":return "Archivos o multimedia";
   case "android.permission.SYSTEM_ALERT_WINDOW":return "Superposición (acceso especial)";
   case "android.permission.REQUEST_INSTALL_PACKAGES":return "Instalación de aplicaciones (acceso especial)";
   default:return "";
  }
 }
 public static String report(String[] permissions,int[] flags,int grantedMask){
  StringBuilder out=new StringBuilder();
  if(permissions!=null)for(int i=0;i<permissions.length;i++){
   String cat=category(permissions[i]);if(cat.isEmpty())continue;
   String state=(flags==null||i>=flags.length)?"Estado desconocido":(flags[i]&grantedMask)!=0?"Concedido según Android":"No concedido según Android";
   out.append(cat).append(" — ").append(state).append("\n").append(permissions[i]).append("\n\n");
  }
  if(out.length()==0)out.append("No se encontraron permisos de la lista revisada.\n");
  out.append("No es un análisis de malware. Los permisos no indican por sí solos si una aplicación es segura. Accesos especiales y uso efectivo deben revisarse en Ajustes.");
  return out.toString();
 }
}
