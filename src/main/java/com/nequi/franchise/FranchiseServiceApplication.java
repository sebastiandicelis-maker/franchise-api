package com.nequi.franchise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableReactiveMongoAuditing;

@SpringBootApplication
@EnableReactiveMongoAuditing
public class FranchiseServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FranchiseServiceApplication.class, args);
    }
}
