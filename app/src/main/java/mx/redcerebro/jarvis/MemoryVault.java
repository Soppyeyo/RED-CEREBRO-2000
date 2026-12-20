package mx.redcerebro.jarvis;
import android.content.*;
import android.security.keystore.*;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
final class MemoryVault {
 private final SharedPreferences prefs;
 MemoryVault(Context c){prefs=c.getSharedPreferences("memory_v2",Context.MODE_PRIVATE);}
 private javax.crypto.SecretKey key() throws Exception {
 KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
 if(ks.containsAlias("jarvis_memory_v2"))return (javax.crypto.SecretKey)ks.getKey("jarvis_memory_v2",null);
 KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");
 g.init(new KeyGenParameterSpec.Builder("jarvis_memory_v2",KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());return g.generateKey();}
 String sealDraft(String text) throws Exception {Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());return Base64.getEncoder().encodeToString(c.getIV())+":"+Base64.getEncoder().encodeToString(c.doFinal(text.getBytes(StandardCharsets.UTF_8)));}
 String openDraft(String value) throws Exception {String[] p=value.split(":",-1);if(p.length!=2)throw new IllegalArgumentException("draft");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.getDecoder().decode(p[0])));return new String(c.doFinal(Base64.getDecoder().decode(p[1])),StandardCharsets.UTF_8);}
 PrivateMemory load() throws Exception {String s=prefs.getString("data","");if(s.isEmpty())return new PrivateMemory();String[] p=s.split(":");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,Base64.getDecoder().decode(p[0])));return PrivateMemory.decode(new String(c.doFinal(Base64.getDecoder().decode(p[1])),StandardCharsets.UTF_8));}
 void save(PrivateMemory m) throws Exception {Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());String s=Base64.getEncoder().encodeToString(c.getIV())+":"+Base64.getEncoder().encodeToString(c.doFinal(m.encode().getBytes(StandardCharsets.UTF_8)));if(!prefs.edit().putString("data",s).commit())throw new java.io.IOException("save");}
}
