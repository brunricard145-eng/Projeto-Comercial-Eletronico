import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;


public class ProdutoDAO {

    // Método para salvar um novo produto no SQLite
    /**
     * Salva um produto de forma permanente no banco de dados SQLite.
     */
    public boolean salvar(Produto produto) {
        String sql = "INSERT INTO produtos (nome, descricao, categoria, preco, estoque) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, produto.getNome());
            pstmt.setString(2, produto.getDescricao());
            pstmt.setString(3, produto.getCategoria());
            pstmt.setDouble(4, produto.getPreco());
            pstmt.setInt(5, produto.getStock());

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao salvar produto no SQLite: " + e.getMessage());
            return false;
        }
    }

    /**
     * Procura e devolve todos os produtos guardados no banco de dados.
     */
    public ArrayList<Produto> listarTodos() {
        ArrayList<Produto> lista = new ArrayList<>();
        String sql = "SELECT * FROM produtos";

        try (Connection conn = ConexaoBanco.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Produto p = new Produto(
                        rs.getString("nome"),
                        rs.getString("descricao"),
                        rs.getString("categoria"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque")
                );
                lista.add(p);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar produtos do SQLite: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Atualiza a quantidade em stock de um produto específico (importante quando uma compra é feita).
     */
    public void atualizarEstoque(String nome, int novoEstoque) {
        String sql = "UPDATE produtos SET estoque = ? WHERE nome = ?";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, novoEstoque);
            pstmt.setString(2, nome);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar stock no SQLite: " + e.getMessage());
        }
    }

    /**
     * Remove um produto do banco de dados SQLite com base no nome.
     */
    public boolean remover(String nome) {
        String sql = "DELETE FROM produtos WHERE nome = ?";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, nome);

            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0; // Devolve true se o produto existia e foi apagado

        } catch (SQLException e) {
            System.out.println("Erro ao remover produto no SQLite: " + e.getMessage());
            return false;
        }
    }


    // Garante que a assinatura tem os 4 argumentos: nomeProduto, precoNovo, estoqueNovo E operacao
    public boolean atualizarPrecoEEstoque(String nomeProduto, double precoNovo, int estoqueNovo, int operacao) {
        String sql = "";

        // Define a query SQL dinamicamente com base na subopção escolhida
        if (operacao == 1) {
            sql = "UPDATE produtos SET preco = ? WHERE nome = ?";
        } else if (operacao == 2) {
            sql = "UPDATE produtos SET estoque = ? WHERE nome = ?";
        } else if (operacao == 3) {
            sql = "UPDATE produtos SET preco = ?, estoque = ? WHERE nome = ?";
        }

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Preenche os pontos de interrogação (?) de acordo com a operação
            if (operacao == 1) {
                pstmt.setDouble(1, precoNovo);
                pstmt.setString(2, nomeProduto);
            } else if (operacao == 2) {
                pstmt.setInt(1, estoqueNovo);
                pstmt.setString(2, nomeProduto);
            } else if (operacao == 3) {
                pstmt.setDouble(1, precoNovo);
                pstmt.setInt(2, estoqueNovo);
                pstmt.setString(3, nomeProduto);
            }

            int linhas = pstmt.executeUpdate();
            return linhas > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao atualizar produto no SQLite: " + e.getMessage());
            return false;
        }
    }

    public boolean deduzirEstoque(String nomeProduto, int quantidadeComprada) {
        // O próprio SQL vai subtrair a quantidade comprada ao stock atual
        String sql = "UPDATE produtos SET estoque = estoque - ? WHERE nome = ?";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, quantidadeComprada);
            pstmt.setString(2, nomeProduto);

            int linhasAfetadas = pstmt.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException e) {
            System.out.println("Erro ao deduzir stock no SQLite: " + e.getMessage());
            return false;
        }
    }
}