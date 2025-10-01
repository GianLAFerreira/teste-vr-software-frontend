# Cliente Swing de Pedidos

Aplicativo desktop **Java Swing** que envia **Pedidos** para o backend (Spring Boot) via HTTP e realiza polling periódico do status, exibindo tudo em uma tabela.  
Foco em **usabilidade simples**, **responsividade** e **mensagens de erro amigáveis**.

---

## 📌 Visão Geral
- Envia pedidos via `POST /api/pedidos` (backend).
- Mostra imediatamente o pedido como **ENVIADO, AGUARDANDO PROCESSO**.
- Faz polling assíncrono (a cada **3–5s**) no `GET /api/pedidos/status/{id}`.
- Atualiza a UI para: `PROCESSANDO → SUCESSO` ou `FALHA`.
- Exibe mensagens de erro amigáveis (ex.: backend offline, validação 400, etc.).

---

## 🛠 Tecnologias Utilizadas
- **Java 21**
- **Swing** (JFrame, JTextField, JButton, JTable)
- **OkHttp** (cliente HTTP)
- **Jackson** (JSON + JavaTime)
- **Lombok** (POJOs e construtores)
- **SwingWorker / Timer** (assíncrono sem travar a UI)

---

## 📂 Estrutura do Projeto (sugestão)
com.example.swingclient <br>
├── Main.java<br>
├── AppConfig.java<br>
├── http/<br>
│ ├── ApiClient.java<br>
│ ├── ApiException.java<br>
│ └── JsonUtil.java<br>
├── model/<br>
│ ├── Pedido.java<br>
│ └── StatusResponse.java<br>
└── ui/<br>
├── MainFrame.java<br>
└── PedidoTableModel.java<br>

---

## ⚙️ Funcionalidades
- **Formulário de Pedido**
    - Produto (texto)
    - Quantidade (inteiro > 0)
    - Botão **Enviar Pedido**
- **Tabela de Status**
    - ID do Pedido
    - Status: `ENVIADO / PROCESSANDO / SUCESSO / FALHA / ERRO: ...`
- **Polling Automático**
    - Implementado com `Timer` + `SwingWorker`.
    - Execução em background.
    - Atualizações de UI sempre na **Event Dispatch Thread (EDT)**.

---

## 📋 Requisitos
- Java 21
- Maven (ou Gradle)
- Backend rodando e acessível (padrão: [http://localhost:8080](http://localhost:8080))

---

## ▶️ Como Executar
1. Compile o projeto:
   ```bash
   mvn clean install
   ```
2. Execute o projeto:
```bash
   java -jar target/swing-client.jar
```
3. Certifique-se de que o backend de pedidos está em execução antes de enviar requisições.