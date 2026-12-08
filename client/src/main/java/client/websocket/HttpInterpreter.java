package client.websocket;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Objects;

public class HttpInterpreter {

    private final HttpClient client;
    private final String serverUrl;

    public HttpInterpreter(int port) {
        this.client = HttpClient.newHttpClient();
        this.serverUrl = "http://localhost:" + port;
    }


    private HttpRequest buildUrl(String endpoint, String body, String authToken) {
        String url = serverUrl + endpoint;
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(url)).header("Content-Type",
                "application/json");
        HttpRequest request;
        if (Objects.equals(endpoint, "/POST")) {
            request = builder.header("Authorization", authToken).POST(HttpRequest.BodyPublishers.ofString(body)).build();
        }
        else if (Objects.equals(endpoint, "/PUT")) {
            request = builder.header("Authorization", authToken).PUT(HttpRequest.BodyPublishers.ofString(body)).build();
        }
        else if (Objects.equals(endpoint, "/GET")) {
            request = builder.header("Authorization", authToken).GET().build();
        }
        else {
            request = builder.header("Authorization", authToken).DELETE().build();
        }
        return request;
    }


    public HttpResponse<String> doGet(String endpoint, String authToken) throws FriendlyErrorHandler {
        HttpRequest request = buildUrl(endpoint, null, authToken);
        HttpResponse<String> response;
        try {
            response = sendRequest(request);
        }
        catch (FriendlyErrorHandler ex) {
            throw new FriendlyErrorHandler(response.statusCode(), response.body());
        }
        catch (IOException | InterruptedException ex) {
            throw new RuntimeException("Communication error", ex);
        }
        return response;
    }


    public HttpResponse<String> doPost(String endpoint, String body, String authToken)
            throws FriendlyErrorHandler {
        HttpRequest request = buildUrl(endpoint, body, authToken);
        HttpResponse<String> response;
        try {
            response = sendRequest(request);
        }
        catch (FriendlyErrorHandler ex) {
            throw new FriendlyErrorHandler(response.statusCode(), response.body());
        }
        catch (IOException | InterruptedException ex) {
            throw new RuntimeException("Communication error", ex);
        }
        return response;
    }


    public HttpResponse<String> doPut(String endpoint, String body, String authToken)
            throws FriendlyErrorHandler {
        HttpRequest request = buildUrl(endpoint, body, authToken);
        HttpResponse<String> response;
        try {
            response = sendRequest(request);
        }
        catch (FriendlyErrorHandler ex) {
            throw new FriendlyErrorHandler(response.statusCode(), response.body());
        }
        catch (IOException | InterruptedException ex) {
            throw new RuntimeException("Communication error", ex);
        }
        return response;
    }


    public HttpResponse<String> doDelete(String endpoint, String authToken) throws Exception {
        HttpRequest request = buildUrl(endpoint, null, authToken);
        HttpResponse<String> response;
        try {
            response = sendRequest(request);
        }
        catch (FriendlyErrorHandler ex) {
            throw new FriendlyErrorHandler(response.statusCode(), response.body());
        }
        catch (IOException | InterruptedException ex) {
            throw new RuntimeException("Communication error", ex);
        }
        return response;
    }


    private HttpResponse<String> sendRequest(HttpRequest request)
            throws FriendlyErrorHandler {
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                throw new FriendlyErrorHandler(response.statusCode(), response.body());
            }
        }
        catch (IOException ex) {
            throw new RuntimeException("Unable to communicate with server", ex);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Request was interrupted", ex);
        }
        return response;
    }
}