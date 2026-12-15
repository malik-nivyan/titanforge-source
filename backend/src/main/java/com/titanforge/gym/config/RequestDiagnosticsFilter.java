package com.titanforge.gym.config;
import jakarta.servlet.*;import jakarta.servlet.http.*;import java.io.IOException;import java.util.UUID;import org.springframework.stereotype.Component;import org.springframework.core.annotation.Order;import org.springframework.web.filter.OncePerRequestFilter;import org.slf4j.*;
@Component @Order(org.springframework.core.Ordered.HIGHEST_PRECEDENCE+10)
public class RequestDiagnosticsFilter extends OncePerRequestFilter {
 private static final Logger log=LoggerFactory.getLogger(RequestDiagnosticsFilter.class);
 @Override protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)throws ServletException,IOException{String id=UUID.randomUUID().toString();MDC.put("requestId",id);res.setHeader("X-Request-ID",id);res.setHeader("X-TitanForge-Version","6C");long start=System.nanoTime();try{chain.doFilter(req,res);}finally{long ms=(System.nanoTime()-start)/1000000;if(res.getStatus()>=500||ms>2000)log.warn("requestId={} method={} status={} durationMs={}",id,req.getMethod(),res.getStatus(),ms);MDC.remove("requestId");}}
}
