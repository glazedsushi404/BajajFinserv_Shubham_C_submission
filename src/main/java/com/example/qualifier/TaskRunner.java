package com.example.qualifier;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class TaskRunner implements CommandLineRunner {
    @Override
    public void run(String... args) throws Exception {
        // 1. Generate the webhook and accessToken
        RestTemplate restTemplate = new RestTemplate();
        String generationUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        String inputBody = """
        {
          "name": "Shubham C",
          "regNo": "22BAI1137",
          "email": "shubham.20210719@gmail.com"
        }
        """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(inputBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(generationUrl, entity, String.class);
        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonResponse = mapper.readTree(response.getBody());
        String webhookUrl = jsonResponse.get("webhook").asText();
        String accessToken = jsonResponse.get("accessToken").asText();

        // 2. Prepare SQL as per the problem statement
        String sql = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, "
                   + "TIMESTAMPDIFF(YEAR, e.DOB, CURRENT_DATE) AS AGE, d.DEPARTMENT_NAME "
                   + "FROM PAYMENTS p "
                   + "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID "
                   + "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID "
                   + "WHERE DAY(p.PAYMENT_TIME) <> 1 "
                   + "ORDER BY p.AMOUNT DESC "
                   + "LIMIT 1;";

        // 3. Submit the solution using the dynamic webhook URL and the correct Authorization header
        String submitBody = "{ \"finalQuery \": \"" + sql.replace("\"", "\\\"") + "\" }";
        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitHeaders.setBearerAuth(accessToken);

        HttpEntity<String> submitEntity = new HttpEntity<>(submitBody, submitHeaders);

        // Print debug logs to ensure correct URL and token usage
        System.out.println("Submitting to webhook: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);
        System.out.println("Submission Body: " + submitBody);

        ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhookUrl, submitEntity, String.class);

        System.out.println("Submission status: " + submitResponse.getBody());
    }
}
