package com.titanforge.gym.controller;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Optional production shell; returning HTML never authorizes its protected API calls. */
@Controller
@ConditionalOnProperty(name="app.web.spa-enabled",havingValue="true")
public class SpaFrontendController {
 public static final String[] PUBLIC_PATHS={"/","/index.html","/assets/**","/fonts/**","/forge-mark.svg","/gyms","/gyms/*","/plans","/login","/member-login","/signup","/account","/intelligence","/checkin/*","/admin","/admin/*"};
 @GetMapping({"/","/gyms","/gyms/{gymId}","/plans","/login","/member-login","/signup","/account","/intelligence","/checkin/{gymId}","/admin","/admin/{page}"})
 public String page(){return "forward:/index.html";}
}
