package com.atmsentinel.security;
import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Service;import javax.crypto.Mac;import javax.crypto.spec.SecretKeySpec;import java.nio.charset.StandardCharsets;import java.time.Instant;import java.util.Base64;
@Service public class TokenService {
 @Value("${atm.token.secret}") private String secret;@Value("${atm.token.expiry-minutes:180}") private long expiry;
 private String sign(String s){try{Mac m=Mac.getInstance("HmacSHA256");m.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));return Base64.getUrlEncoder().withoutPadding().encodeToString(m.doFinal(s.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
 public String issue(String role,long id,String subject){String raw=role+"|"+id+"|"+Base64.getUrlEncoder().withoutPadding().encodeToString(subject.getBytes(StandardCharsets.UTF_8))+"|"+Instant.now().plusSeconds(expiry*60).getEpochSecond();String p=Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));return p+"."+sign(p);}
 public Principal verify(String token){try{String[] a=token.split("\\.");if(a.length!=2||!java.security.MessageDigest.isEqual(sign(a[0]).getBytes(StandardCharsets.UTF_8),a[1].getBytes(StandardCharsets.UTF_8)))return null;String[] p=new String(Base64.getUrlDecoder().decode(a[0]),StandardCharsets.UTF_8).split("\\|",4);if(p.length!=4||Long.parseLong(p[3])<Instant.now().getEpochSecond())return null;return new Principal(p[0],Long.parseLong(p[1]),new String(Base64.getUrlDecoder().decode(p[2]),StandardCharsets.UTF_8));}catch(Exception e){return null;}}
 public record Principal(String role,long id,String subject){}
}
