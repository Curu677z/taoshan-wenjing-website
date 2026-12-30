package com.taoshanwenjing;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.taoshanwenjing.mapper")
public class TaoshanWenjingApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaoshanWenjingApplication.class, args);
    }
}
