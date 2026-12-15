package com.titanforge.gym.config;
import com.titanforge.gym.controller.SpaFrontendController;
import com.titanforge.gym.security.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers=SpaFrontendController.class,properties={"app.web.spa-enabled=true","app.auth.mode=cookie","app.auth.cookies.secure=false","app.jwt.secret=${random.uuid}${random.uuid}","spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration"})
@ActiveProfiles("cookie-local")
@Import({CookieSecurityConfig.class,CookieSettings.class,ContextCsrfRepository.class,SessionSecrets.class,JwtUtil.class,RateLimitFilter.class})
class SpaFrontendSecurityTest {
 @Autowired MockMvc http;
 @MockBean CookieSessions sessions;
 @Test void publicShellNeverGrantsProtectedApiAccess()throws Exception{
  for(String path:new String[]{"/","/gyms/1","/account","/admin/payments"})http.perform(get(path)).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
  for(String path:new String[]{"/api/members","/api/payment-obligations","/api/gym-tenancy/admin/options"})http.perform(get(path)).andExpect(status().isUnauthorized());
  http.perform(get("/api/members").with(user("synthetic").roles("MEMBER"))).andExpect(status().isForbidden());
 }
 @Test void shellDoesNotPermitPrivateFilesOrUnsafeRequests()throws Exception{
  for(String path:new String[]{"/.env","/application.properties","/backups/private.sql"})http.perform(get(path)).andExpect(status().isUnauthorized());
  http.perform(post("/api/member-auth/signup").header("Origin","http://localhost").contentType("application/json").content("{}")).andExpect(status().isForbidden());
  http.perform(post("/admin")).andExpect(status().isForbidden());
 }
}
