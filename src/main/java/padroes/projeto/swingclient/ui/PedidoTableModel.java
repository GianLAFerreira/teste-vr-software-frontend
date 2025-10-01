package padroes.projeto.swingclient.ui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PedidoTableModel extends AbstractTableModel {

    private final List<Row> rows = new ArrayList<>();
    private final String[] columns = {"ID do Pedido", "Status"};

    public static class Row {
        public final UUID id;
        public String status;

        public Row(UUID id, String status) {
            this.id = id;
            this.status = status;
        }
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Row r = rows.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> r.id.toString();
            case 1 -> r.status;
            default -> "";
        };
    }

    public void addPedido(UUID id, String status) {
        rows.add(new Row(id, status));
        int last = rows.size() - 1;
        fireTableRowsInserted(last, last);
    }

    public void updateStatus(UUID id, String newStatus) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).id.equals(id)) {
                rows.get(i).status = newStatus;
                fireTableRowsUpdated(i, i);
                break;
            }
        }
    }

    public List<UUID> idsParaPolling() {
        List<UUID> ids = new ArrayList<>();
        for (Row r : rows) {
            if (!"SUCESSO".equalsIgnoreCase(r.status) && !"FALHA".equalsIgnoreCase(r.status)) {
                ids.add(r.id);
            }
        }
        return ids;
    }
}
