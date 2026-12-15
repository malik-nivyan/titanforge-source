package com.titanforge.gym.controller;
import com.titanforge.gym.service.*;import java.time.LocalDate;import java.util.*;
import org.springframework.web.bind.annotation.*;import org.springframework.http.*;
@RestController @RequestMapping("/api/business")
public class BusinessReportingController {
 private final BusinessReportingService service;private final ExcelReportingService excel;
 public BusinessReportingController(BusinessReportingService s,ExcelReportingService e){service=s;excel=e;}
 @GetMapping("/reminders") public BusinessReportingService.Reminders reminders(){return service.reminders();}
 @GetMapping("/overview") public BusinessReportingService.Overview overview(@RequestParam(required=false)LocalDate from,@RequestParam(required=false)LocalDate to){return service.overview(from,to);}
 @GetMapping("/reports/{kind}/page") public ReportQueries.Page<List<Object>> page(@PathVariable String kind,@RequestParam(required=false)LocalDate from,@RequestParam(required=false)LocalDate to,@RequestParam(defaultValue="All")String status,@RequestParam(defaultValue="")String query,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size){return service.page(kind,from,to,status,query,page,size);}
 @GetMapping("/reports/{kind}.csv") public ResponseEntity<String> export(@PathVariable String kind,@RequestParam(required=false)LocalDate from,@RequestParam(required=false)LocalDate to,@RequestParam(defaultValue="All")String status,@RequestParam(defaultValue="")String query){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.parseMediaType("text/csv;charset=UTF-8")).header("Content-Disposition","attachment; filename=\"titanforge-"+kind.replaceAll("[^a-z]","")+".csv\"").body(service.export(kind,from,to,status,query));}
 @GetMapping("/reports/{kind}.xlsx") public ResponseEntity<byte[]> xlsx(@PathVariable String kind,@RequestParam(required=false)LocalDate from,@RequestParam(required=false)LocalDate to,@RequestParam(defaultValue="All")String status,@RequestParam(defaultValue="")String query)throws java.io.IOException{return ResponseEntity.ok().cacheControl(CacheControl.noStore()).contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).header("Content-Disposition","attachment; filename=\"titanforge-"+kind.replaceAll("[^a-z]","")+".xlsx\"").body(excel.export(kind,from,to,status,query));}
}
