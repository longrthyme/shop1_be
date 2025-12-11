package com.example.mansclothes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ManSClothesApplication {

    public static void main(String[] args) {
        SpringApplication.run(ManSClothesApplication.class, args);
    }

}
