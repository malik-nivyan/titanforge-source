package com.titanforge.gym.intelligence;
import lombok.Getter;import lombok.Setter;import org.springframework.stereotype.Component;import org.springframework.boot.context.properties.ConfigurationProperties;
/** Offline-only settings. No provider, network endpoint, credentials or token budgets exist. */
@Component @ConfigurationProperties(prefix="app.intelligence") @Getter @Setter
public class IntelligenceSettings {
    private boolean enabled=true,persistenceEnabled=false;
    private int maxInputChars=600,requestsPerHour=100,maxMembers=2000,maxConcurrent=4,maxSavedPlans=20;
    public int inputLimit(){return Math.max(50,Math.min(1000,maxInputChars));}
    public int planLimit(){return Math.max(1,Math.min(50,maxSavedPlans));}
}
