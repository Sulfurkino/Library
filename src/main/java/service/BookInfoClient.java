package service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class BookInfoClient {
    private final HttpClient client = HttpClient.newHttpClient();
    private final String baseURL;

    public BookInfoClient(String baseURL) {
        this.baseURL = baseURL;
    }
    public String find(int bookID) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseURL+"/books/"+bookID))
                .header("Accept","application/json")
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }
}
