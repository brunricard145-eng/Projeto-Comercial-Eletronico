public class Produto {

    // Atributos privados (Encapsulamento)
        private String nome;
        private String descricao;   // Novo requisito
        private String categoria;   // Novo requisito
        private double preco;
        private int stock;

        // Construtor atualizado
        public Produto(String nome, String descricao, String categoria, double preco, int stock) {
            this.nome = nome;
            this.descricao = descricao;
            this.categoria = categoria;
            this.preco = preco;
            this.stock = stock;
        }

        // Métodos Getters e Setters
        public String getNome() {
            return nome;
        }

        public void setNome(String nome) {
            this.nome = nome;
        }

        public String getDescricao() {
            return descricao;
        }

        public void setDescricao(String descricao) {
            this.descricao = descricao;
        }

        public String getCategoria() {
            return categoria;
        }

        public void setCategoria(String categoria) {
            this.categoria = categoria;
        }

        public double getPreco() {
            return preco;
        }

        public void setPreco(double preco) {
            if (preco >= 0) {
                this.preco = preco;
            }
        }

        public int getStock() {
            return stock;
        }

        public void setStock(int stock) {
            if (stock >= 0) {
                this.stock = stock;
            }
        }

        // Gerenciamento de Stock (Reutilizado do seu código base)
        public void adicionarStock(int quantidade) {
            if (quantidade > 0) {
                this.stock += quantidade;
            }
        }

        public boolean removerStock(int quantidade) {
            if (quantidade > 0 && quantidade <= this.stock) {
                this.stock -= quantidade;
                return true;
            }
            return false;
        }

        public double valorTotalStock() {
            return this.preco * this.stock;
        }

    // Método para exibição de dados atualizado
        public void mostrarProduto() {
            System.out.println("Produto: " + nome);
            System.out.println("Categoria: " + categoria);
            System.out.println("Descrição: " + descricao);
            System.out.println("Preço: " + preco + " CVE");
            System.out.println("Stock: " + stock + " unidades");
        }

}
