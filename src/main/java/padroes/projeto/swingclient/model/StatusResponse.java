package padroes.projeto.swingclient.model;

import lombok.Data;

import java.util.UUID;

@Data
public class StatusResponse {
    private UUID id;
    private String status; // RECEBIDO, PROCESSANDO, SUCESSO, FALHA
}

