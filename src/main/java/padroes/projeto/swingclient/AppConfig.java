package padroes.projeto.swingclient;

public class AppConfig {
    public static String getBaseUrl() {
        String url = System.getProperty("backend.baseUrl", System.getenv("BACKEND_BASE_URL"));
        return (url == null || url.isBlank()) ? "http://localhost:8080" : url;
    }
}
