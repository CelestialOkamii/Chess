package client.websocket;

public class FriendlyException extends Throwable{

    private final int statusCode;
    private final String body;

    public FriendlyException(int statusCode, String body) {
        super(body);
        this.statusCode = statusCode;
        this.body = body;
    }

    public FriendlyException(Exception ex) {
        super(ex.getMessage(), ex);
        this.statusCode = 500;
        this.body = ex.getMessage();
    }

    public int statusCode() {
        return statusCode;
    }

    public String body() {
        return body;
    }
}
