package com.titanforge.gym.config;
import java.nio.file.*;import java.util.*;import org.junit.jupiter.api.Test;import org.yaml.snakeyaml.Yaml;import static org.junit.jupiter.api.Assertions.*;
class DeploymentAssetsTest {
 @SuppressWarnings("unchecked") @Test void composeKeepsSecretsOffFrontendAndDatabaseOffHostPorts()throws Exception{
  Path root=Path.of(System.getProperty("basedir","."),"..");var doc=(Map<String,Object>)new Yaml().load(Files.readString(root.resolve("compose.yaml")));var services=(Map<String,Map<String,Object>>)doc.get("services");
  assertEquals(Set.of("mysql","backend","frontend","demo"),services.keySet());assertFalse(services.get("mysql").containsKey("ports"));assertFalse(services.get("backend").containsKey("ports"));assertFalse(services.get("frontend").containsKey("secrets"));
  var env=(Map<String,Object>)services.get("backend").get("environment");assertEquals("prod",env.get("SPRING_PROFILES_ACTIVE"));assertEquals("cookie",env.get("TITANFORGE_AUTH_MODE"));assertTrue(env.get("TITANFORGE_DB_URL").toString().contains("sslMode=VERIFY_IDENTITY"));assertEquals("configtree:/run/secrets/",env.get("SPRING_CONFIG_IMPORT"));
  assertTrue(services.get("mysql").containsKey("volumes"));assertTrue(services.get("demo").containsKey("profiles"));assertTrue(Files.readString(root.resolve("deploy/mysql/20-runtime.sh")).contains("GRANT SELECT, INSERT, UPDATE, DELETE ON titanforge.*"));
 }
}
