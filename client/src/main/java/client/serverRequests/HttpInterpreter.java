package client.serverRequests;

import client.FriendlyException;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class HttpInterpreter {

    private final HttpClient client;
    private final String serverUrl;
    Gson gson = new Gson();

    public HttpInterpreter(int port) {
        this.client = HttpClient.newHttpClient();
        this.serverUrl = "http://localhost:" + port;
    }


    public HttpInterpreter() {
        this.client = HttpClient.newHttpClient();
        this.serverUrl = "http://localhost:8080";
    }


    private HttpRequest buildUrl(String type, String endpoint, String body, String authToken) {
        String url = serverUrl + endpoint;
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(url));
        HttpRequest request;
        if (type.contains("/POST")) {
            request = builder.header("Authorization", authToken).header("Content-Type",
                    "application/json").POST(HttpRequest.BodyPublishers.ofString(body)).build();
        }
        else if (type.contains("/PUT")) {
            request = builder.header("Authorization", authToken).header("Content-Type",
                    "application/json").PUT(HttpRequest.BodyPublishers.ofString(body)).build();
        }
        else if (type.contains("/GET")) {
            request = builder.header("Authorization", authToken).GET().build();
        }
        else {
            request = builder.header("Authorization", authToken).DELETE().build();
        }
        return request;
    }


    private HttpRequest makeSpecialGet(Map<String, String> gameDetails, String authToken) {
        String url = serverUrl + "/game/" + gameDetails.get("gameName");
        return HttpRequest.newBuilder().uri(URI.create(url)).header("Authorization", authToken).GET().build();
    }


    public String doGet(String type, String endpoint, Map<String, String> gameDetails, String authToken) throws FriendlyException {
        HttpRequest request;
        if (endpoint.equals("/game")) {
            request = buildUrl(type, endpoint, null, authToken);
        }
        else {
            request = makeSpecialGet(gameDetails, authToken);
        }
        return sendRequest(request).body();
    }


    public String doPost(String type, String endpoint, String body, String authToken)
            throws FriendlyException {
        HttpRequest request = buildUrl(type, endpoint, body, authToken);
        return sendRequest(request).body();
    }


    public String doPut(String type, String endpoint, String body, String authToken)
            throws FriendlyException {
        HttpRequest request = buildUrl(type, endpoint, body, authToken);
        return sendRequest(request).body();
    }


    public void doDelete(String type, String endpoint, String authToken) throws FriendlyException {
        HttpRequest request = buildUrl(type, endpoint, null, authToken);
        sendRequest(request).body();
    }


    private HttpResponse<String> sendRequest(HttpRequest request)
            throws FriendlyException {
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                Type errorMap = new TypeToken<Map<String, Object>>() {}.getType();
                Map<String, Object> error = gson.fromJson(response.body(), errorMap);
                throw new FriendlyException(response.statusCode(), String.valueOf(error.get("message")));
            }
        }
        catch (Exception ex) {
            throw new FriendlyException(500, "Something went wrong while trying to execute your command. Please try again.");
        }
        return response;
    }
}