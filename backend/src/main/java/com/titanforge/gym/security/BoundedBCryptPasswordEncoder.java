package com.titanforge.gym.security;
/** Preserve existing BCrypt hashes while forbidding ambiguous overlong aliases. */
public final class BoundedBCryptPasswordEncoder extends org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder {
 private static boolean bounded(CharSequence value){return value!=null&&value.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72;}
 @Override public String encode(CharSequence raw){if(!bounded(raw))throw new IllegalArgumentException("Password exceeds the supported UTF-8 boundary");return super.encode(raw);}
 @Override public boolean matches(CharSequence raw,String encoded){return bounded(raw)&&super.matches(raw,encoded);}
}
