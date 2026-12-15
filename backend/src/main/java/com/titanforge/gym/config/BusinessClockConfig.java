package com.titanforge.gym.config;
import java.time.*;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
@Configuration
public class BusinessClockConfig {
 @Bean public Clock businessClock(@Value("${app.business.zone:${user.timezone:UTC}}") String zone) { return Clock.system(ZoneId.of(zone)); }
}
