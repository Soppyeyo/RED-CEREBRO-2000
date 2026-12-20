package mx.redcerebro.jarvis;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.security.keystore.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.security.KeyStore;
import java.nio.charset.StandardCharsets;
import java.util.*;
final class ExperienceStore extends SQLiteOpenHelper {
 ExperienceStore(Context c){super(c,"nexus_experience.db",null,1);}
 public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE experience(id TEXT PRIMARY KEY, payload BLOB NOT NULL, iv BLOB NOT NULL, created INTEGER NOT NULL)");}
 public void onUpgrade(SQLiteDatabase d,int a,int b){throw new IllegalStateException("Migration required");}
 private static synchronized SecretKey key() throws Exception {
 KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);String alias="nexus_experience_v1";
 if(k.containsAlias(alias))return (SecretKey)k.getKey(alias,null);
 KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(alias,3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());return g.generateKey();}
 void save(Experience e)throws Exception{
 String id=UUID.randomUUID().toString();Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());c.updateAAD(id.getBytes(StandardCharsets.UTF_8));
 byte[] data=c.doFinal(new org.json.JSONArray().put(e.goal()).put(e.steps()).put(e.outcome()).put(e.success()).toString().getBytes(StandardCharsets.UTF_8));
 ContentValues v=new ContentValues();v.put("id",id);v.put("payload",data);v.put("iv",c.getIV());v.put("created",System.currentTimeMillis());getWritableDatabase().insertOrThrow("experience",null,v);}
 String find(String q)throws Exception{
 List<ExperienceRank.Match> matches=new ArrayList<>();SecretKey k=key();
 try(Cursor rows=getReadableDatabase().query("experience",null,null,null,null,null,"created DESC","1000")){
 while(rows.moveToNext()){Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,k,new GCMParameterSpec(128,rows.getBlob(2)));c.updateAAD(rows.getString(0).getBytes(StandardCharsets.UTF_8));
 org.json.JSONArray a=new org.json.JSONArray(new String(c.doFinal(rows.getBlob(1)),StandardCharsets.UTF_8));Experience e=new Experience(a.getString(0),a.getString(1),a.getString(2),a.getBoolean(3));ExperienceRank.offer(matches,e,q);}}
 return ExperienceRank.render(matches);}
 void clear(){getWritableDatabase().delete("experience",null,null);}
}
