package com.titanforge.gym.config;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import static org.junit.jupiter.api.Assertions.*;

class DeploymentConfigurationTest {
 @TempDir Path directory;
 @Test void configTreeSecretsOverrideRequiredBaseEnvironmentPlaceholders() throws Exception {
  String value=java.util.UUID.randomUUID().toString();
  for(String name:new String[]{"spring.datasource.password","app.jwt.secret","app.gym-payments.config-key"})Files.writeString(directory.resolve(name),value);
  new ApplicationContextRunner().withInitializer(new ConfigDataApplicationContextInitializer())
   .withPropertyValues("spring.config.location=classpath:/application.properties","spring.config.import=configtree:"+directory.toAbsolutePath().toString().replace('\\','/')+"/")
   .run(context->{assertNull(context.getStartupFailure());for(String name:new String[]{"spring.datasource.password","app.jwt.secret","app.gym-payments.config-key"})assertEquals(value,context.getEnvironment().getProperty(name));});
 }
 @Test void containerHealthProbeDoesNotPermitOtherInsecureCookieRequests() throws Exception {
  var env=new org.springframework.mock.env.MockEnvironment();env.setActiveProfiles("prod");
  var settings=new com.titanforge.gym.security.CookieSettings(true,600,3600,7200,5,env);
  var guard=new com.titanforge.gym.security.CookieRequestGuard(settings,java.util.List.of("https://demo.example.invalid"));
  for(String path:new String[]{"/api/health","/api/auth/csrf"}){
   var request=new org.springframework.mock.web.MockHttpServletRequest("GET",path);request.setServletPath(path);
   var response=new org.springframework.mock.web.MockHttpServletResponse();var invoked=new java.util.concurrent.atomic.AtomicBoolean();
   guard.doFilter(request,response,(a,b)->invoked.set(true));
   assertEquals(path.equals("/api/health"),invoked.get());if(!invoked.get())assertEquals(403,response.getStatus());
  }
 }
}
