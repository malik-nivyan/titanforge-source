package com.titanforge.gym.config;
import org.junit.jupiter.api.Test;import org.springframework.mock.env.MockEnvironment;import static org.junit.jupiter.api.Assertions.*;
class RailwaySettingsValidatorTest {
 MockEnvironment environment(){var e=new MockEnvironment();e.setActiveProfiles("prod","railway");e.setProperty("app.auth.mode","cookie");e.setProperty("app.auth.cookies.secure","true");e.setProperty("server.tomcat.remoteip.internal-proxies","127\\.0\\.0\\.1");return e;}
 @Test void explicitProductionTrustConfigurationPasses(){assertDoesNotThrow(()->new RailwaySettingsValidator(environment()).validate());}
 @Test void missingProductionOrBroadTrustIsRejected(){var e=environment();e.setActiveProfiles("railway");assertThrows(IllegalStateException.class,()->new RailwaySettingsValidator(e).validate());for(String regex:new String[]{"",".*","^.*$",".+","["}){var bad=environment();bad.setProperty("server.tomcat.remoteip.internal-proxies",regex);assertThrows(IllegalStateException.class,()->new RailwaySettingsValidator(bad).validate());}}
}
