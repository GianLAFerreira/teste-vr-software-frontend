package padroes.projeto.swingclient.http;

import com.fasterxml.jackson.core.type.TypeReference;
import okhttp3.*;
import padroes.projeto.swingclient.AppConfig;
import padroes.projeto.swingclient.exception.ApiException;
import padroes.projeto.swingclient.model.Pedido;
import padroes.projeto.swingclient.model.StatusResponse;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

public class ApiClient {

    private final OkHttpClient http = new OkHttpClient.Builder()
            .connectTimeout(Duration.ofSeconds(5))
            .readTimeout(Duration.ofSeconds(10))
            .writeTimeout(Duration.ofSeconds(10))
            .build();

    private final String baseUrl;

    public ApiClient() {
        this.baseUrl = AppConfig.getBaseUrl();
    }

    public UUID enviarPedido(Pedido pedido) throws ApiException {
        String url = baseUrl + "/api/pedidos";
        String json;
        try {
            json = JsonUtil.mapper().writeValueAsString(pedido);
        } catch (Exception e) {
            throw new ApiException("Não foi possível serializar o pedido.");
        }

        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request req = new Request.Builder().url(url).post(body).build();

        try (Response resp = http.newCall(req).execute()) {
            if (!resp.isSuccessful()) {
                String friendly = friendlyMessageForPost(resp);
                throw new ApiException(resp.code(), friendly);
            }
            String respJson = resp.body() != null ? resp.body().string() : "{}";
            Map<String, String> map = JsonUtil.mapper().readValue(respJson, new TypeReference<>() {});
            String idStr = map.get("id");
            return (idStr == null || idStr.isBlank()) ? pedido.getId() : UUID.fromString(idStr);
        } catch (IOException ioe) {
            throw new ApiException("Servidor indisponível. Verifique sua conexão e tente novamente.");
        } catch (ApiException ae) {
            throw ae;
        } catch (Exception e) {
            throw new ApiException("Falha inesperada ao enviar o pedido.");
        }
    }

    public StatusResponse consultarStatus(UUID id) throws ApiException {
        String url = baseUrl + "/api/pedidos/status/" + id;
        Request req = new Request.Builder().url(url).get().build();

        try (Response resp = http.newCall(req).execute()) {
            if (resp.code() == 404) {
                return null; // ainda não encontrado
            }
            if (!resp.isSuccessful()) {
                // No polling, não vamos estourar uma mensagem detalhada; apenas um texto curto
                throw new ApiException(resp.code(), "Falha ao consultar status (HTTP " + resp.code() + ").");
            }
            String json = resp.body() != null ? resp.body().string() : "{}";
            return JsonUtil.mapper().readValue(json, StatusResponse.class);
        } catch (IOException ioe) {
            throw new ApiException("Backend offline.");
        } catch (ApiException ae) {
            throw ae;
        } catch (Exception e) {
            throw new ApiException("Falha inesperada ao consultar status.");
        }
    }

    private String friendlyMessageForPost(Response resp) {
        int code = resp.code();
        try {
            String body = resp.body() != null ? resp.body().string() : "";
            if (code == 400 && body != null && !body.isBlank()) {
                // Tenta extrair campos de validação do backend (formato do @ControllerAdvice sugerido)
                Map<String, Object> map = JsonUtil.mapper().readValue(body, new TypeReference<>() {});
                if (map.containsKey("fields")) {
                    Map<String, String> fields = (Map<String, String>) map.get("fields");
                    StringBuilder sb = new StringBuilder("Dados inválidos:");
                    fields.forEach((k, v) -> sb.append("\n- ").append(k).append(": ").append(v));
                    return sb.toString();
                }
                if (map.containsKey("erro")) {
                    return String.valueOf(map.get("erro"));
                }
            }
        } catch (Exception ignore) {
            // se parsing falhar, cai no fallback abaixo
        }
        return switch (code) {
            case 400 -> "Dados inválidos. Verifique os campos e tente novamente.";
            case 404 -> "Recurso não encontrado.";
            case 500 -> "Erro no servidor. Tente novamente em instantes.";
            default -> "Falha (HTTP " + code + "). Tente novamente.";
        };
    }
}
