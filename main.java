package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        // 1. Send POST request to generate webhook
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        ObjectMapper mapper = new ObjectMapper();
        String json = "{\"name\": \"John Doe\", \"regNo\": \"REG12347\", \"email\": \"john@example.com\"}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(json, headers);

        ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, request, String.class);
        JsonNode response = mapper.readTree(responseEntity.getBody());
        String webhookUrl = response.get("webhook").asText();
        String accessToken = response.get("accessToken").asText();

        // 2. Solve SQL problem (mocked solution here, replace accordingly)
        String finalQuery = "SELECT * FROM users WHERE active = 1;";

        // 3. Submit SQL answer to returned webhook URL using JWT Authorization
        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitHeaders.setBearerAuth(accessToken); // JWT Auth
        String answerJson = "{\"finalQuery\": \"" + finalQuery + "\"}";
        HttpEntity<String> answerRequest = new HttpEntity<>(answerJson, submitHeaders);

        ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhookUrl, answerRequest, String.class);

        // 4. Print result (optional)
        System.out.println("Submission Response: " + submitResponse.getBody());
    }
}
