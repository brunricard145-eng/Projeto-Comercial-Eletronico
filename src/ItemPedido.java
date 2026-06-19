public class ItemPedido {

        // Produto associado ao item do pedido
        private Produto produto;

        // Quantidade do produto comprada
        private int quantidade;

        // Construtor
        public ItemPedido(Produto produto, int quantidade){
            this.produto = produto;
            this.quantidade = quantidade;
        }

        // Métodos Getters
        public Produto getProduto(){
            return produto;
        }

        public int getQuantidade(){
            return quantidade;
        }

        // Calcula o subtotal desta linha (Preço x Quantidade)
        public double calcularSubTotal(){
            return produto.getPreco() * quantidade;
        }
    }

