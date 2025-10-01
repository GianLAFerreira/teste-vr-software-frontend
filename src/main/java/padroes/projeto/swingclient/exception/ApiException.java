package padroes.projeto.swingclient.exception;

public class ApiException extends Exception {
    private final int httpStatus;

    public ApiException(String message) {
        super(message);
        this.httpStatus = -1;
    }

    public ApiException(int httpStatus, String message) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
