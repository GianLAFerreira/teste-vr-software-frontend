package padroes.projeto.swingclient.ui;

import padroes.projeto.swingclient.exception.ApiException;
import padroes.projeto.swingclient.http.ApiClient;
import padroes.projeto.swingclient.model.Pedido;
import padroes.projeto.swingclient.model.StatusResponse;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class MainFrame extends JFrame {

    private final JTextField txtProduto = new JTextField();
    private final JTextField txtQuantidade = new JTextField();
    private final JButton btnEnviar = new JButton("Enviar Pedido");
    private final PedidoTableModel tableModel = new PedidoTableModel();
    private final JTable table = new JTable(tableModel);

    private final ApiClient api = new ApiClient();

    private final Timer pollingTimer;

    public MainFrame() {
        super("Cliente de Pedidos - Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        form.add(new JLabel("Produto:"), c);
        c.gridx = 1; c.gridy = 0; c.weightx = 1.0;
        form.add(txtProduto, c);

        c.weightx = 0;
        c.gridx = 0; c.gridy = 1;
        form.add(new JLabel("Quantidade:"), c);
        c.gridx = 1; c.gridy = 1; c.weightx = 1.0;
        form.add(txtQuantidade, c);

        c.gridx = 1; c.gridy = 2; c.weightx = 0;
        form.add(btnEnviar, c);

        JScrollPane scroll = new JScrollPane(table);

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        btnEnviar.addActionListener(e -> enviarPedido());

        // Polling a cada 3 segundos
        pollingTimer = new Timer(3000, e -> executarPolling());
        pollingTimer.setRepeats(true);
        pollingTimer.start();
    }

    private void enviarPedido() {
        String produto = txtProduto.getText().trim();
        String qStr = txtQuantidade.getText().trim();

        if (produto.isBlank()) {
            JOptionPane.showMessageDialog(this, "Produto não pode ser vazio.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int qtd;
        try {
            qtd = Integer.parseInt(qStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantidade inválida.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (qtd <= 0) {
            JOptionPane.showMessageDialog(this, "Quantidade deve ser maior que zero.", "Validação", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UUID id = UUID.randomUUID();
        Pedido pedido = new Pedido(id, produto, qtd, LocalDateTime.now());

        tableModel.addPedido(id, "ENVIADO, AGUARDANDO PROCESSO");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                try {
                    UUID confirmado = api.enviarPedido(pedido);
                    if (!confirmado.equals(id)) {
                        SwingUtilities.invokeLater(() ->
                                tableModel.updateStatus(id, "ENVIADO (id srv: " + confirmado + "), AGUARDANDO PROCESSO")
                        );
                    }
                } catch (ApiException ae) {
                    SwingUtilities.invokeLater(() -> {
                        tableModel.updateStatus(id, "ERRO NO ENVIO: " + ae.getMessage());
                        JOptionPane.showMessageDialog(MainFrame.this,
                                ae.getMessage(),
                                "Falha ao enviar",
                                JOptionPane.ERROR_MESSAGE);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        tableModel.updateStatus(id, "ERRO NO ENVIO: falha inesperada");
                        JOptionPane.showMessageDialog(MainFrame.this,
                                "Falha inesperada ao enviar o pedido.",
                                "Erro",
                                JOptionPane.ERROR_MESSAGE);
                    });
                }
                return null;
            }
        }.execute();
    }

    private void executarPolling() {
        java.util.List<UUID> idsPendentes = tableModel.idsParaPolling();
        if (idsPendentes.isEmpty()) return;

        new SwingWorker<Void, StatusResponse>() {
            @Override
            protected Void doInBackground() {
                for (UUID id : idsPendentes) {
                    try {
                        StatusResponse resp = api.consultarStatus(id);
                        if (resp != null && resp.getStatus() != null) {
                            publish(resp);
                        }
                    } catch (ApiException ae) {
                        // Sem popup no polling; apenas marca status amigável
                        StatusResponse r = new StatusResponse();
                        r.setId(id);
                        r.setStatus("ERRO: " + ae.getMessage());
                        publish(r);
                    } catch (Exception ex) {
                        StatusResponse r = new StatusResponse();
                        r.setId(id);
                        r.setStatus("ERRO: falha inesperada");
                        publish(r);
                    }
                }
                return null;
            }

            @Override
            protected void process(java.util.List<StatusResponse> chunks) {
                for (StatusResponse r : chunks) {
                    if (r.getStatus() == null) continue;
                    tableModel.updateStatus(r.getId(), r.getStatus().toUpperCase());
                }
            }
        }.execute();
    }
}
