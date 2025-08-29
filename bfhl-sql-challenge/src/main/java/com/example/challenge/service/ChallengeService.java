package com.example.challenge.service;

import com.example.challenge.dto.GenerateWebhookRequest;
import com.example.challenge.dto.GenerateWebhookResponse;
import com.example.challenge.dto.SubmitSolutionRequest;
import com.example.challenge.solver.SqlSolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChallengeService {

    private final WebClient webClient;

    @Value("${app.candidate.name}")
    private String candidateName;
    @Value("${app.candidate.regNo}")
    private String candidateRegNo;
    @Value("${app.candidate.email}")
    private String candidateEmail;

    @Value("${endpoints.generate}")
    private String generateEndpoint;
    @Value("${endpoints.fallbackSubmit}")
    private String fallbackSubmit;

    @Value("${app.auth.bearer-prefix:false}")
    private boolean bearerPrefix;

    public void runChallenge() {
        log.info("Starting BFHL SQL challenge flow...");

        
        GenerateWebhookRequest payload =
                new GenerateWebhookRequest(candidateName, candidateRegNo, candidateEmail);

        GenerateWebhookResponse resp = webClient.post()
                .uri(generateEndpoint)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(GenerateWebhookResponse.class)
                .doOnError(err -> log.error("generateWebhook failed", err))
                .block();

        if (resp == null || resp.getWebhook() == null || resp.getAccessToken() == null) {
            log.warn("Missing webhook or accessToken in response. Using fallback submit endpoint.");
        } else {
            log.info("Received webhook: {}", resp.getWebhook());
        }

        String webhookUrl = (resp != null && resp.getWebhook() != null) ? resp.getWebhook() : fallbackSubmit;
        String accessToken = (resp != null) ? resp.getAccessToken() : null;

     
        boolean odd = SqlSolver.isOddQuestion(candidateRegNo);
        log.info("regNo={} -> last two digits are {} -> Question {}", candidateRegNo, (odd ? "odd" : "even"), (odd ? "1" : "2"));

        String finalSql = SqlSolver.getFinalSqlForRegNo(candidateRegNo);
        log.info("Prepared final SQL ({} chars).", finalSql.length());

        SubmitSolutionRequest submit = new SubmitSolutionRequest(finalSql);

        WebClient.RequestBodySpec req = webClient.post()
                .uri(webhookUrl)
                .contentType(MediaType.APPLICATION_JSON);

        if (accessToken != null && !accessToken.isBlank()) {
            String headerVal = bearerPrefix ? ("Bearer " + accessToken) : accessToken;
            req = req.header(HttpHeaders.AUTHORIZATION, headerVal);
        } else {
            log.warn("No accessToken available; sending without Authorization header (may fail).");
        }

        String submitResult = req
                .bodyValue(submit)
                .retrieve()
                .bodyToMono(String.class)
                .onErrorResume(e -> {
                    log.error("Submission failed", e);
                    return Mono.just("Submission failed: " + e.getMessage());
                })
                .block();

        log.info("Submission response: {}", submitResult);
        log.info("BFHL SQL challenge flow completed.");
    }
}
