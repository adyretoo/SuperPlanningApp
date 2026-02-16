package com.example.superplanningapp;

import io.github.cdimascio.dotenv.Dotenv;
import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;

public class AIService {

    private static final Dotenv dotenv = Dotenv.load();
    private static final String API_KEY = dotenv.get("GEMINI_API_KEY");

    // Используем модель gemini-2.0-flash
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

    public static CompletableFuture<String> askAI(String userMessage) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // 1. Создаем JSON-структуру для запроса
                JSONObject textPart = new JSONObject();
                // Добавляем инструкцию отвечать на русском
                textPart.put("text", "Отвечай на русском языке. " + userMessage);

                JSONObject parts = new JSONObject();
                parts.put("parts", new JSONArray().put(textPart));

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("contents", new JSONArray().put(parts));

                // 2. Настраиваем HTTP-клиент
                HttpClient client = HttpClient.newHttpClient();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(API_URL))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(jsonBody.toString(), StandardCharsets.UTF_8))
                        .build();

                // 3. Отправляем запрос
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                // 4. Обрабатываем ответ
                if (response.statusCode() == 200) {
                    JSONObject responseJson = new JSONObject(response.body());

                    // Извлекаем текст ответа из сложной структуры JSON
                    return responseJson.getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text");
                } else {
                    // Если ошибка, выводим её в консоль для отладки
                    System.err.println("Ошибка API (" + response.statusCode() + "): " + response.body());
                    return "Ошибка сервера: " + response.statusCode();
                }

            } catch (Exception e) {
                e.printStackTrace();
                return "Ошибка соединения: " + e.getMessage();
            }
        });
    }
}