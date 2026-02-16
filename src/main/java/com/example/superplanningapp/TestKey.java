package com.example.superplanningapp;

import io.github.cdimascio.dotenv.Dotenv;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class TestKey {

    private static final Dotenv dotenv = Dotenv.load();
    private static final String API_KEY = dotenv.get("GEMINI_API_KEY");

    public static void main(String[] args) {
        System.out.println("Проверка ключа...");

        // Этот запрос просто просит список доступных моделей
        String url = "https://generativelanguage.googleapis.com/v1beta/models?key=" + API_KEY;

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET() // Используем GET, а не POST
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Код ответа: " + response.statusCode());
            System.out.println("Ответ сервера:\n" + response.body());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}