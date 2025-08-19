package ru.javamentor;

import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.javamentor.model.User;

import java.util.List;

public class ApiClient {

    private static final String BASE_URL = "http://94.198.50.185:7081/api/users";
    private static String sessionId = "";
    private static final StringBuilder resultCode = new StringBuilder();

    public static void main(String[] args) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            // 1. Получение всех пользователей и сохранение session id
            System.out.println("Шаг 1: Получение всех пользователей...");
            ResponseEntity<String> response = restTemplate.getForEntity(BASE_URL, String.class);

            // Извлекаем session id из cookies
            List<String> cookies = response.getHeaders().get("Set-Cookie");
            if (cookies != null && !cookies.isEmpty()) {
                for (String cookie : cookies) {
                    if (cookie.contains("JSESSIONID")) {
                        sessionId = cookie.split(";")[0];
                        System.out.println("Session ID получен: " + sessionId);
                        break;
                    }
                }
            }

            // 2. Добавление нового пользователя
            System.out.println("Шаг 2: Добавление пользователя...");
            User newUser = new User(3L, "James", "Brown", (byte) 30);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Cookie", sessionId);

            HttpEntity<User> requestEntity = new HttpEntity<>(newUser, headers);
            ResponseEntity<String> postResponse = restTemplate.postForEntity(
                    BASE_URL, requestEntity, String.class);

            if (postResponse.getStatusCode() == HttpStatus.OK) {
                String part1 = postResponse.getBody();
                resultCode.append(part1);
                System.out.println("Первая часть кода: " + part1);
            }

            // 3. Изменение пользователя
            System.out.println("Шаг 3: Изменение пользователя...");
            User updatedUser = new User(3L, "Thomas", "Shelby", (byte) 30);

            HttpEntity<User> putEntity = new HttpEntity<>(updatedUser, headers);
            ResponseEntity<String> putResponse = restTemplate.exchange(
                    BASE_URL, HttpMethod.PUT, putEntity, String.class);

            if (putResponse.getStatusCode() == HttpStatus.OK) {
                String part2 = putResponse.getBody();
                resultCode.append(part2);
                System.out.println("Вторая часть кода: " + part2);
            }

            // 4. Удаление пользователя
            System.out.println("Шаг 4: Удаление пользователя...");
            HttpEntity<String> deleteEntity = new HttpEntity<>(headers);
            ResponseEntity<String> deleteResponse = restTemplate.exchange(
                    BASE_URL + "/3", HttpMethod.DELETE, deleteEntity, String.class);

            if (deleteResponse.getStatusCode() == HttpStatus.OK) {
                String part3 = deleteResponse.getBody();
                resultCode.append(part3);
                System.out.println("Третья часть кода: " + part3);
            }

            // Итоговый результат
            System.out.println("====================================");
            System.out.println("ИТОГОВЫЙ КОД: " + resultCode.toString());
            System.out.println("Длина кода: " + resultCode.length() + " символов");
            System.out.println("====================================");

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}