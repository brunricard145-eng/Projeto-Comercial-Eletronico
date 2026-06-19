import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
public class UsuarioDAO {

    // Salvar um novo usuário no banco de dados SQLite (ORDEM CORRIGIDA)
    public boolean salvar(Usuario usuario) {
        // Colocámos o nome primeiro para bater com a ordem padrão
        String sql = "INSERT INTO usuarios (nome, email, senha, endereco, telefone) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, usuario.getNome());     // 1 = Nome
            pstmt.setString(2, usuario.getEmail());    // 2 = Email
            pstmt.setString(3, usuario.getSenha());    // 3 = Senha
            pstmt.setString(4, usuario.getEndereco()); // 4 = Endereço
            pstmt.setString(5, usuario.getTelefone()); // 5 = Telefone

            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao salvar usuário no banco: " + e.getMessage());
            return false;
        }
    }

    // Buscar um usuário pelo e-mail (usado para o login/autenticação)
    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = ?";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email.trim());

            // O 'rs' nasce aqui e só pode ser usado dentro destas chaves {}
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Reconstrói o objeto Usuario usando o novo construtor com o "true"
                    return new Usuario(
                            rs.getString("nome"),
                            rs.getString("email"),
                            rs.getString("senha"), // Este já vem em hash (ex: b18ec83)
                            rs.getString("endereco"),
                            rs.getString("telefone"),
                            true // Indica que já está criptografado e evita re-criptografia!
                    );
                }
            } // O 'rs' morre aqui automaticamente de forma segura

        } catch (SQLException e) {
            System.out.println("Erro ao buscar usuário: " + e.getMessage());
        }

        return null; // Caso não encontre nenhum usuário com esse e-mail ou dê erro
    }

    public ArrayList<Usuario> listarTodosUsuarios() {
        ArrayList<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Usuario u = new Usuario(
                        rs.getString("nome"),
                        rs.getString("email"),
                        rs.getString("senha"),
                        rs.getString("endereco"),
                        rs.getString("telefone")
                );
                lista.add(u);
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar utilizadores do SQLite: " + e.getMessage());
        }
        return lista;
    }

}