package com.moviely.moviely.recommender;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONObject;

public class TMDBApi {
    private static final String API_KEY = "30128efc2c043a3d07d226edd574fe38";

    private static final String BASE_URL = "https://api.themoviedb.org/3/movie/popular?api_key=" + API_KEY;

    public static JSONObject fetchMovies() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return new JSONObject(response.body());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}