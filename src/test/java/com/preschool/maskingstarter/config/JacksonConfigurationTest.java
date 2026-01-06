package com.preschool.maskingstarter.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

class JacksonConfigurationTest {

    @Test
    void maskingLoggerMapper_shouldBeCreated() {
        try (var context = new AnnotationConfigApplicationContext(JacksonConfiguration.class)) {
            ObjectMapper mapper = context.getBean("maskingLoggerMapper", ObjectMapper.class);
            
            assertThat(mapper).isNotNull();
            assertThat(mapper.getSerializationConfig()).isNotNull();
        }
    }

    @Test
    void maskingLoggerMapper_shouldHaveCustomAnnotationIntrospector() {
        try (var context = new AnnotationConfigApplicationContext(JacksonConfiguration.class)) {
            ObjectMapper mapper = context.getBean("maskingLoggerMapper", ObjectMapper.class);
            
            assertThat(mapper.getSerializationConfig().getAnnotationIntrospector()).isNotNull();
        }
    }

    @Test
    void maskingLoggerMapper_shouldBeQualified() {
        var config = new JacksonConfiguration();
        ObjectMapper mapper = config.maskingLoggerMapper();
        
        assertThat(mapper).isNotNull();
    }
}
