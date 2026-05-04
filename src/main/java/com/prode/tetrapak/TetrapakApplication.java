package com.prode.tetrapak;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TetrapakApplication {

    public static void main(String[] args) {
        SpringApplication.run(TetrapakApplication.class, args);
    }
}
