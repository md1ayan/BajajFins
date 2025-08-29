package com.example.hiring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;
import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class HiringApp {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(HiringApp.class, args);
    }

    @PostConstruct
    public void run() {
        try {
            // Step 1: Call webhook generation API
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            Map<String, String> body = new HashMap<>();
            body.put("name", "Ayan");
            body.put("regNo", "REG0021");  // Replace with your regNo
            body.put("email", "your_email@example.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

            String webhookUrl = (String) response.get("webhook");
            String accessToken = (String) response.get("accessToken");

            // Step 2: SQL Query
            String finalQuery = """
                SELECT 
                    p.AMOUNT AS SALARY,
                    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
                    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
                    d.DEPARTMENT_NAME
                FROM PAYMENTS p
                JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
                JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
                WHERE DAY(p.PAYMENT_TIME) <> 1
                ORDER BY p.AMOUNT DESC
                LIMIT 1;
                """;

            // Step 3: Send SQL query to webhook
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken);

            Map<String, String> queryBody = new HashMap<>();
            queryBody.put("finalQuery", finalQuery);

            HttpEntity<Map<String, String>> sqlRequest = new HttpEntity<>(queryBody, headers);
            ResponseEntity<String> webhookResponse = restTemplate.postForEntity(webhookUrl, sqlRequest, String.class);

            System.out.println("✅ Submission Response: " + webhookResponse.getBody());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
