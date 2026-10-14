package org.cpts422.orbitbook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OrbitBookApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrbitBookApplication.class, args);
    }

}
