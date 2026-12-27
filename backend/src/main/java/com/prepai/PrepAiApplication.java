package com.prepai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PrepAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PrepAiApplication.class, args);
    }
}
