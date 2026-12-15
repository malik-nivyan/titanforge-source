package com.titanforge.gym.security;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class PasswordBoundaryTest{
 @Test void utf8ByteLimitIsNotACharacterCount(){var rule=new Utf8Password.Validator();assertTrue(rule.isValid("a".repeat(72),null));assertFalse(rule.isValid("a".repeat(73),null));assertTrue(rule.isValid("é".repeat(36),null));assertFalse(rule.isValid("é".repeat(37),null));}
 @Test void applicationEncoderDoesNotAcceptAnOverlongAliasOfTheSamePrefix(){var encoder=new BoundedBCryptPasswordEncoder();String prefix="x".repeat(72),hash=encoder.encode(prefix);assertTrue(encoder.matches(prefix,hash));assertFalse(encoder.matches(prefix+"different-suffix",hash));assertThrows(IllegalArgumentException.class,()->encoder.encode("é".repeat(37)));}
}
