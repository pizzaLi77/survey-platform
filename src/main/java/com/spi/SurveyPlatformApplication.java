package com.spi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.spi.agent.mapper")
@SpringBootApplication
public class SurveyPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(SurveyPlatformApplication.class, args);
    }

}
