package com.titanforge.gym.controller;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;import org.springframework.jdbc.core.JdbcTemplate;import java.util.Map;
/** Staff-only by existing /api/** authorization. No configuration or exception detail. */
@RestController @RequestMapping("/api/operations")
public class OperationsController {
 private final JdbcTemplate jdbc;public OperationsController(JdbcTemplate j){jdbc=j;}
 @GetMapping("/health")public ResponseEntity<Map<String,String>> health(){try{jdbc.queryForObject("select 1",Integer.class);return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header("X-TitanForge-Version","6C").body(Map.of("status","UP","database","UP","version","6C"));}catch(org.springframework.dao.DataAccessException e){return ResponseEntity.status(503).cacheControl(CacheControl.noStore()).body(Map.of("status","DOWN","version","6C"));}}
}
