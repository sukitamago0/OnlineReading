package com.example.poject_a.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();

        // 注册 Hibernate6Module 处理懒加载（如果使用 Hibernate）
//        objectMapper.registerModule(new Hibernate6Module());

        // 注册 JavaTimeModule 以支持 Java 8 时间类
        objectMapper.registerModule(new JavaTimeModule());

        // 禁用时间戳，按指定格式返回时间
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        // 禁用写入空的字段
//        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

        // 配置其他 Jackson 特性，避免不必要的字段丢失
//        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        return objectMapper;
    }
}
