package com.titanforge.gym.security;
import java.util.*;import java.nio.charset.StandardCharsets;import org.junit.jupiter.api.Test;import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;import org.springframework.test.util.ReflectionTestUtils;import static org.junit.jupiter.api.Assertions.*;
@EnabledIfEnvironmentVariable(named="TITANFORGE_RETIRED_KEY_VERIFY",matches="true")
class RetiredSigningKeyTest{
 @Test void actualCurrentValidatorRejectsHistoricallySignedSyntheticToken()throws Exception{
  String current=System.getenv("TITANFORGE_REVIEW_CURRENT_JWT"),retired=System.getenv("TITANFORGE_REVIEW_RETIRED_JWT");assertNotNull(current);assertNotNull(retired);assertFalse(current.equals(retired));
  var jwt=new JwtUtil();ReflectionTestUtils.setField(jwt,"secret",current);ReflectionTestUtils.setField(jwt,"expirationMs",60000L);jwt.validateConfiguration();
  assertTrue(jwt.sessionClaims(jwt.generateSessionToken("synthetic@example.invalid","MEMBER","member",UUID.randomUUID().toString(),60),"member").isPresent());
  long now=System.currentTimeMillis()/1000;var base=Base64.getUrlEncoder().withoutPadding();
  String header=base.encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));String body=base.encodeToString(("{\"iss\":\"titanforge\",\"sub\":\"synthetic@example.invalid\",\"role\":\"MEMBER\",\"context\":\"member\",\"sid\":\"nonexistent-synthetic-session\",\"aud\":[\"titanforge-member\"],\"iat\":"+now+",\"exp\":"+(now+60)+"}").getBytes(StandardCharsets.UTF_8));
  var mac=javax.crypto.Mac.getInstance("HmacSHA256");mac.init(new javax.crypto.spec.SecretKeySpec(retired.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));String token=header+"."+body+"."+base.encodeToString(mac.doFinal((header+"."+body).getBytes(StandardCharsets.UTF_8)));
  assertTrue(jwt.validClaims(token).isEmpty());assertTrue(jwt.sessionClaims(token,"member").isEmpty());
 }
}
