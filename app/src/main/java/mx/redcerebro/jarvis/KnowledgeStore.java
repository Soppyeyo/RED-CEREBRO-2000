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
final class KnowledgeStore extends SQLiteOpenHelper {
 KnowledgeStore(Context c){super(c,"nexus_knowledge.db",null,1);}
 public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE knowledge(id TEXT PRIMARY KEY, payload BLOB NOT NULL, iv BLOB NOT NULL, created INTEGER NOT NULL)");}
 public void onUpgrade(SQLiteDatabase d,int a,int b){throw new IllegalStateException("Migration required");}
 private SecretKey key() throws Exception {KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);String alias="nexus_knowledge_v1";if(k.containsAlias(alias))return (SecretKey)k.getKey(alias,null);KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(alias,3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());return g.generateKey();}
 void save(String question,String answer)throws Exception{if(question.isBlank()||answer.isBlank()||question.length()>6000||answer.length()>24000)throw new IllegalArgumentException("Invalid entry");String id=UUID.randomUUID().toString();Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());c.updateAAD(id.getBytes(StandardCharsets.UTF_8));byte[] data=c.doFinal(new org.json.JSONArray().put(question).put(answer).toString().getBytes(StandardCharsets.UTF_8));ContentValues v=new ContentValues();v.put("id",id);v.put("payload",data);v.put("iv",c.getIV());v.put("created",System.currentTimeMillis());getWritableDatabase().insertOrThrow("knowledge",null,v);}
 String find(String q,boolean exact)throws Exception{double best=0;String result=null;try(Cursor rows=getReadableDatabase().query("knowledge",null,null,null,null,null,"created DESC","1000")){SecretKey k=key();while(rows.moveToNext()){String id=rows.getString(0);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,k,new GCMParameterSpec(128,rows.getBlob(2)));c.updateAAD(id.getBytes(StandardCharsets.UTF_8));org.json.JSONArray a=new org.json.JSONArray(new String(c.doFinal(rows.getBlob(1)),StandardCharsets.UTF_8));String question=a.getString(0);if(KnowledgeIndex.exact(q,question))return a.getString(1);double score=KnowledgeIndex.related(q,question);if(!exact&&score>best&&score>=.75){best=score;result="Registro relacionado (verificar antes de reutilizar): "+question+"\\n"+a.getString(1);}}}return result;}
 void clear(){getWritableDatabase().delete("knowledge",null,null);}
}
