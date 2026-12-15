package com.titanforge.gym.controller;
import com.titanforge.gym.service.*;import java.time.LocalDate;import java.io.IOException;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;
@RestController @RequestMapping("/api/business/analytics") public class AnalyticsController {
 private final AnalyticsService service;private final ExcelReportingService excel;public AnalyticsController(AnalyticsService service,ExcelReportingService excel){this.service=service;this.excel=excel;}
 @GetMapping("/config")public Object config(){return java.util.Map.of("enabled",true);}
 @ModelAttribute public void privateResponses(jakarta.servlet.http.HttpServletResponse response){response.setHeader("Cache-Control","no-store");}
 @GetMapping public AnalyticsService.Snapshot get(@RequestParam(required=false)LocalDate from,@RequestParam(required=false)LocalDate to,@RequestParam(required=false)Integer gymId){return service.snapshot(from,to,gymId);}
 @GetMapping("/export.csv")public ResponseEntity<String> csv(@RequestParam(required=false)LocalDate from,@RequestParam(required=false)LocalDate to,@RequestParam(required=false)Integer gymId,@RequestParam String fingerprint){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).header("Content-Disposition","attachment; filename=\"titanforge-analytics.csv\"").body(service.csv(service.checked(from,to,gymId,fingerprint)));}
 @GetMapping("/export.xlsx")public ResponseEntity<byte[]> xlsx(@RequestParam(required=false)LocalDate from,@RequestParam(required=false)LocalDate to,@RequestParam(required=false)Integer gymId,@RequestParam String fingerprint)throws IOException{return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).header("Content-Disposition","attachment; filename=\"titanforge-analytics.xlsx\"").body(excel.analytics(service.checked(from,to,gymId,fingerprint),service));}
}
