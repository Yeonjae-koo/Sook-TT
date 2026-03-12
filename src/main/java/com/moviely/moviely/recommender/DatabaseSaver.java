package com.moviely.moviely.recommender;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static com.moviely.moviely.recommender.TMDBApi.fetchMovies;
public class DatabaseSaver {

    private static final String API_KEY = "30128efc2c043a3d07d226edd574fe38";
    private static final String DB_URL = "jdbc:mysql://moviely-db.cv48qgwiaofm.ap-northeast-2.rds.amazonaws.com:3306/Moviely?useSSL=false";
    private static final String USER = "admin";
    private static final String PASS = "Moviely2024!";

    public static void main(String[] args) {
        System.setProperty("https.protocols", "TLSv1.2");

        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            int page = 1;
            int totalPages = Integer.MAX_VALUE;

            while (page <= totalPages) {
                JSONObject pageData = fetchMovies(page);

                if (pageData != null) {
                    JSONArray results = pageData.getJSONArray("results");
                    totalPages = pageData.getInt("total_pages");

                    for (int i = 0; i < results.length(); i++) {
                        JSONObject movie = results.getJSONObject(i);
                        int movie_id = movie.getInt("id");
                        JSONObject credits = fetchCredits(String.valueOf(movie_id));
                        JSONObject etc = fetchEtc(String.valueOf(movie_id));

                        insertMovieData(conn, movie);
                        assert credits != null;
                        insertPeopleData(conn, credits, movie_id);
                        assert etc != null;
                        insertEtcData(conn, etc, movie_id);

                        String newPlatform = "wavve";
                        updateFlatrate(conn, movie_id, newPlatform);
                    }
                }
                page++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private static JSONObject fetchMovies(int page) {
        String url = String.format("https://api.themoviedb.org/3/discover/movie?api_key=%s&language=ko-KR&page=%d&include_adult=true&region=KR&watch_region=KR&with_watch_providers=356", API_KEY, page);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return new JSONObject(response.body());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void insertMovieData(Connection conn, JSONObject movie) {
        String insertQuery = "INSERT INTO movie (movie_id, title, overview, genre, vote_average, vote_count, release_date, poster_path, popularity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        if (movie.isNull("overview")) {
            System.out.println("삽입 건너뛰기: 영화 ID " + movie.getInt("id") + " - overview가 null입니다.");
            return;
        }

        try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
            pstmt.setInt(1, movie.getInt("id"));
            pstmt.setString(2, movie.getString("title"));
            pstmt.setString(3, movie.getString("overview"));
            pstmt.setString(4, convertGenreIdsToString(movie.getJSONArray("genre_ids")));
            pstmt.setDouble(5, movie.getDouble("vote_average"));
            pstmt.setString(6, String.valueOf(movie.getInt("vote_count")));

            String releaseDate = movie.isNull("release_date") ? null : movie.getString("release_date");
            if (releaseDate != null && releaseDate.isEmpty()) {
                releaseDate = null;
            }
            pstmt.setString(7, releaseDate);

            String posterPath = movie.isNull("poster_path") ? null : movie.getString("poster_path");
            pstmt.setString(8, posterPath);
            pstmt.setDouble(9, movie.getDouble("popularity"));

            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("삽입 성공: 영화 ID " + movie.getInt("id"));
            } else {
                System.out.println("삽입된 행 없음: 영화 ID " + movie.getInt("id"));
            }
        } catch (Exception e) {
            System.out.println("삽입 오류: 영화 ID " + movie.getInt("id") + ": " + e.getMessage());

            e.printStackTrace();
        }
    }

    private static String convertGenreIdsToString(JSONArray genreIds) {
        if (genreIds == null) return "";
        List<String> genreIdList = new ArrayList<>();
        for (int i = 0; i < genreIds.length(); i++) {
            genreIdList.add(String.valueOf(genreIds.getInt(i)));
        }
        return String.join(",", genreIdList);
    }

    private static JSONObject fetchCredits(String movie_id) {
        String url = String.format("https://api.themoviedb.org/3/movie/%s/credits?api_key=%s", movie_id, API_KEY);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return new JSONObject(response.body());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void insertPeopleData(Connection conn, JSONObject people, int movie_id) {
        String insertActorQuery = "INSERT INTO people (actor_name, movie_id) VALUES (?, ?)";
        String insertDirectorQuery = "INSERT INTO people (director_name, movie_id) VALUES (?, ?)";

        JSONArray cast = people.getJSONArray("cast");
        JSONArray crew = people.getJSONArray("crew");

        try {
            // Insert actors
            for (int i = 0; i < cast.length(); i++) {
                JSONObject actor = cast.getJSONObject(i);
                try (PreparedStatement pstmt = conn.prepareStatement(insertActorQuery)) {
                    pstmt.setString(1, actor.getString("name"));
                    pstmt.setInt(2, movie_id);
                    pstmt.executeUpdate();
                } catch (SQLException e) {
                    throw new RuntimeException(e);
                }
            }

            // Insert directors
            for (int i = 0; i < crew.length(); i++) {
                JSONObject crewMember = crew.getJSONObject(i);
                if ("Director".equals(crewMember.getString("job"))) {
                    try (PreparedStatement pstmt = conn.prepareStatement(insertDirectorQuery)) {
                        pstmt.setString(1, crewMember.getString("name"));
                        pstmt.setInt(2, movie_id);
                        pstmt.executeUpdate();
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    private static JSONObject fetchEtc(String movie_id) {
        String url = String.format("https://api.themoviedb.org/3/movie/%s?api_key=%s&append_to_response=credits,external_ids", movie_id, API_KEY);
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return new JSONObject(response.body());
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void insertEtcData(Connection conn, JSONObject movie, int movie_id) {
        String updateQuery = "UPDATE movie SET run_time = ?, link = ?, production_countries = ? WHERE movie_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
            pstmt.setInt(1, movie.getInt("runtime"));
            pstmt.setString(2, "https://www.themoviedb.org/movie/" + movie.getInt("id"));
            pstmt.setString(3, convertCountriesArrayToString(movie.getJSONArray("production_countries")));
            pstmt.setInt(4, movie_id);

            int result = pstmt.executeUpdate();
            if (result > 0) {
                System.out.println("Etc Data Update Successful for Movie ID: " + movie_id);
            } else {
                System.out.println("No Rows Updated for Movie ID: " + movie_id);
            }
        } catch (SQLException e) {
            System.out.println("Update error for Movie ID " + movie_id + ": " + e.getMessage());
            e.printStackTrace();
        }
    }


    private static String convertCountriesArrayToString(JSONArray countries) {
        List<String> countryList = new ArrayList<>();
        for (int i = 0; i < countries.length(); i++) {
            JSONObject country = countries.getJSONObject(i);
            countryList.add(country.getString("iso_3166_1"));
        }
        return String.join(", ", countryList);
    }


    private static void updateFlatrate(Connection conn, long movie_id, String newPlatform) {
        String updateFlatrateQuery = "UPDATE movie SET flatrate = IF(flatrate IS NULL OR flatrate = '', ?, CONCAT(flatrate, IF(flatrate LIKE ? , '', ', '), ?)) WHERE movie_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(updateFlatrateQuery)) {
            pstmt.setString(1, newPlatform);
            pstmt.setString(2, "%" + newPlatform + "%");
            pstmt.setString(3, newPlatform);
            pstmt.setLong(4, movie_id);

            // 쿼리 실행
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Flatrate 업데이트 성공: 영화 ID " + movie_id);
            } else {
                System.out.println("Flatrate 업데이트된 행 없음: 영화 ID " + movie_id);
            }
        } catch (SQLException e) {
            System.out.println("Flatrate 업데이트 오류: 영화 ID " + movie_id + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}