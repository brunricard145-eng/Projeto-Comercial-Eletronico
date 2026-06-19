import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBanco {

    private static final String URL = "jdbc:sqlite:loja.db";

    public static Connection conectar() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao SQLite: " + e.getMessage());
            return null;
        }
    }

    public static void inicializarBanco() {
        String tabelaProdutos = "CREATE TABLE IF NOT EXISTS produtos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nome TEXT NOT NULL UNIQUE," +
                "descricao TEXT," +
                "categoria TEXT," +
                "preco REAL NOT NULL," +
                "estoque INTEGER NOT NULL);";

        String tabelaUsuarios = "CREATE TABLE IF NOT EXISTS usuarios (" +
                "email TEXT PRIMARY KEY," +
                "nome TEXT NOT NULL," +
                "senha TEXT NOT NULL," +
                "endereco TEXT," +
                "telefone TEXT);";

        // NOVO: Tabela de Pedidos (Cabeçalho)
        String tabelaPedidos = "CREATE TABLE IF NOT EXISTS pedidos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "usuario_email TEXT NOT NULL," +
                "total REAL NOT NULL," +
                "FOREIGN KEY (usuario_email) REFERENCES usuarios(email));";

        // NOVO: Tabela de Itens do Pedido (Relação de produtos do carrinho)
        String tabelaItensPedido = "CREATE TABLE IF NOT EXISTS itens_pedido (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "pedido_id INTEGER NOT NULL," +
                "produto_nome TEXT NOT NULL," +
                "quantidade INTEGER NOT NULL," +
                "preco_unitario REAL NOT NULL," +
                "FOREIGN KEY (pedido_id) REFERENCES pedidos(id));";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {

            stmt.execute(tabelaProdutos);
            stmt.execute(tabelaUsuarios);
            stmt.execute(tabelaPedidos);       // Cria tabela de pedidos
            stmt.execute(tabelaItensPedido);  // Cria tabela de itens
            System.out.println("Banco de dados SQLite inicializado (Todas as tabelas prontas).");

        } catch (SQLException e) {
            System.out.println("Erro ao inicializar tabelas: " + e.getMessage());
        }
    }
}
