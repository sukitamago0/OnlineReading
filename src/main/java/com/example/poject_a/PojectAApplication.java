package com.example.poject_a;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableElasticsearchRepositories(basePackages = "com.example.poject_a.dao")
@EnableScheduling
public class PojectAApplication {

    public static void main(String[] args) {
        SpringApplication.run(PojectAApplication.class, args);
    }

}
