import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class PedidoDAO {

    public boolean salvar(Pedidos pedido) {
        String sqlPedido = "INSERT INTO pedidos (usuario_email, total) VALUES (?, ?)";
        String sqlItem = "INSERT INTO itens_pedido (pedido_id, produto_nome, quantidade, preco_unitario) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = ConexaoBanco.conectar();
            if (conn == null) return false;

            // Ativa o controle de transação (segurança total)
            conn.setAutoCommit(false);

            // 1. Salvar o cabeçalho do pedido usando getPrecoTotal() em vez do carrinho
            int pedidoId = -1;
            try (PreparedStatement pstmtPedido = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                pstmtPedido.setString(1, pedido.getUsuario().getEmail());
                pstmtPedido.setDouble(2, pedido.getPrecoTotal()); // CORRIGIDO: Usa o método que já tens!
                pstmtPedido.executeUpdate();

                // Recupera o ID gerado automaticamente para o pedido
                try (ResultSet generatedKeys = pstmtPedido.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        pedidoId = generatedKeys.getInt(1);
                    }
                }
            }

            if (pedidoId == -1) {
                conn.rollback();
                return false;
            }

            // 2. Salvar cada item usando o getItens() que já existe na classe Pedidos
            try (PreparedStatement pstmtItem = conn.prepareStatement(sqlItem)) {
                for (ItemPedido item : pedido.getItens()) { // CORRIGIDO: Pega os itens direto do pedido!
                    pstmtItem.setInt(1, pedidoId);
                    pstmtItem.setString(2, item.getProduto().getNome());
                    pstmtItem.setInt(3, item.getQuantidade());
                    pstmtItem.setDouble(4, item.getProduto().getPreco());
                    pstmtItem.addBatch();
                }
                pstmtItem.executeBatch();
            }

            // Confirma as alterações no arquivo SQLite
            conn.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Erro ao salvar pedido no SQLite: " + e.getMessage());
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            return false;
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
            }
        }
    }

    public ArrayList<String> listarTodosPedidos() {
        ArrayList<String> listaPedidos = new ArrayList<>();
        String sql = "SELECT p.id, p.usuario_email, p.total, i.produto_nome, i.quantidade, i.preco_unitario " +
                "FROM pedidos p " +
                "JOIN itens_pedido i ON p.id = i.pedido_id " +
                "ORDER BY p.id DESC";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            int pedidoAtualId = -1;
            StringBuilder sb = new StringBuilder();

            while (rs.next()) {
                int idPedido = rs.getInt("id");

                if (idPedido != pedidoAtualId) {
                    if (pedidoAtualId != -1) {
                        listaPedidos.add(sb.toString());
                    }
                    pedidoAtualId = idPedido;
                    sb = new StringBuilder();
                    sb.append("\n======================================\n")
                            .append("PEDIDO Nº: ").append(idPedido).append("\n")
                            .append("Cliente (Email): ").append(rs.getString("usuario_email")).append("\n")
                            .append("Total do Pedido: ").append(rs.getDouble("total")).append(" CVE\n")
                            .append("Itens comprados:\n");
                }

                sb.append("  -> ").append(rs.getString("produto_nome"))
                        .append(" | Qtd: ").append(rs.getInt("quantidade"))
                        .append(" | Preço Unit.: ").append(rs.getDouble("preco_unitario")).append(" CVE\n");
            }

            // Adiciona o último pedido processado fora do loop
            if (sb.length() > 0) {
                listaPedidos.add(sb.toString());
            }

        } catch (SQLException e) {
            System.out.println("Erro ao listar histórico de pedidos: " + e.getMessage());
        }

        return listaPedidos;
    }
}