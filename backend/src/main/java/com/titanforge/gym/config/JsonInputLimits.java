package com.titanforge.gym.config;
import org.springframework.context.annotation.*;import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
/** Bound parser work before DTO validation without changing ordinary API shapes. */
@Configuration public class JsonInputLimits {
 @Bean public Jackson2ObjectMapperBuilderCustomizer boundedJson(){return builder->builder.postConfigurer(mapper->mapper.getFactory().setStreamReadConstraints(com.fasterxml.jackson.core.StreamReadConstraints.builder().maxStringLength(16384).maxNestingDepth(64).maxNumberLength(128).maxDocumentLength(262144).build()));}
}
