package com.titanforge.gym.security;
import jakarta.validation.*;import java.lang.annotation.*;
/** BCrypt's input boundary is bytes, not UTF-16 character count. */
@Documented @Constraint(validatedBy=Utf8Password.Validator.class) @Target({ElementType.FIELD,ElementType.PARAMETER}) @Retention(RetentionPolicy.RUNTIME)
public @interface Utf8Password {
 String message() default "Password must not exceed 72 UTF-8 bytes";
 Class<?>[] groups() default {};Class<? extends Payload>[] payload() default {};
 class Validator implements ConstraintValidator<Utf8Password,String>{
  public boolean isValid(String value,ConstraintValidatorContext context){return value==null||value.getBytes(java.nio.charset.StandardCharsets.UTF_8).length<=72;}
 }
}
