package com.paulouchoa.notiflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class NotiflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotiflowApplication.class, args);
    }
}
