package com.titanforge.gym.service;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;import org.springframework.data.domain.*;import java.util.*;import jakarta.persistence.criteria.Expression;
public final class AdministrativeSearch {
 private AdministrativeSearch(){}
 public static <T> ReportQueries.Page<T> page(JpaSpecificationExecutor<T> repository,List<String> fields,String id,String query,int page,int size){ReportQueries.bounds(page,size);if(query.length()>150)throw new com.titanforge.gym.exception.BusinessRuleException(400,"Search must be at most 150 characters.");String pattern="%"+query.trim().toLowerCase(Locale.ROOT).replace("!","!!").replace("%","!%").replace("_","!_")+"%";var result=repository.findAll((root,q,cb)->{Expression<String> text=cb.literal("");for(String field:fields)text=cb.concat(cb.concat(text," "),cb.coalesce(root.get(field).as(String.class),""));return cb.like(cb.lower(text),pattern,'!');},PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,id)));return new ReportQueries.Page<>(result.getContent(),result.getTotalElements(),page,size,result.getTotalPages());}
}
