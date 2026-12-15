package com.titanforge.gym.config;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import java.util.Arrays;
import java.util.regex.Pattern;

/** Opt-in cohosting must not bypass the existing production validation. */
@Component @Profile("railway")
public class RailwaySettingsValidator {
 private final Environment environment;
 public RailwaySettingsValidator(Environment environment){this.environment=environment;}
 @PostConstruct void validate(){
  if(!Arrays.asList(environment.getActiveProfiles()).contains("prod")
    ||!"cookie".equals(environment.getProperty("app.auth.mode"))
    ||!environment.getProperty("app.auth.cookies.secure",Boolean.class,true))
   throw new IllegalStateException("Railway cohosting requires prod and secure cookie authentication.");
  String expression=environment.getProperty("server.tomcat.remoteip.internal-proxies","");
  try{var trusted=Pattern.compile(expression);if(expression.isBlank()||trusted.matcher("untrusted").matches()||trusted.matcher("203.0.113.42").matches()||trusted.matcher("198.51.100.42").matches())throw new IllegalArgumentException();}
  catch(IllegalArgumentException failure){throw new IllegalStateException("Configure an explicit verified trusted ingress expression, not a blanket proxy trust.");}
 }
}
