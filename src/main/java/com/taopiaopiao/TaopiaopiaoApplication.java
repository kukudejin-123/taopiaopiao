package com.taopiaopiao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TaopiaopiaoApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaopiaopiaoApplication.class, args);
    }
}
