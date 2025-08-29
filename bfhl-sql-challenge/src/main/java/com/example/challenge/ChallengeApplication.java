package com.example.challenge;

import com.example.challenge.service.ChallengeService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChallengeApplication implements ApplicationRunner {

    private final ChallengeService service;

    public ChallengeApplication(ChallengeService service) {
        this.service = service;
    }

    public static void main(String[] args) {
        SpringApplication.run(ChallengeApplication.class, args);
    }

    @Override
    public void run(ApplicationArguments args) {
        service.runChallenge();
    }
}
