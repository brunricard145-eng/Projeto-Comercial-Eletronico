import java.util.ArrayList;
import java.util.Date;

public class Pedidos {

    // Atributos privados (Encapsulamento)
    private Usuario usuario;
    private ArrayList<ItemPedido> itens;
    private double precoTotal;
    private Date dataCompra;
    private String statusPedido;


    public Pedidos(Usuario usuario, Carrinho_Compras carrinho) {
        this.usuario = usuario;
        this.itens = new ArrayList<>();

        // Copia os itens que estavam no carrinho para o pedido
        for (ItemPedido itemCarrinho : carrinho.getItens()) {
            Produto prod = itemCarrinho.getProduto();
            int qtd = itemCarrinho.getQuantidade();

            // Consolida a dedução do stock real do produto na loja
            prod.removerStock(qtd);

            // Adiciona à lista final do pedido
            this.itens.add(new ItemPedido(prod, qtd));
        }

        this.precoTotal = calcularTotal();
        this.dataCompra = new Date();
        this.statusPedido = "Pendente";
    }

    // Métodos Getters e Setters
    public Usuario getUsuario() {
        return usuario;
    }

    public ArrayList<ItemPedido> getItens() {
        return itens;
    }

    public double getPrecoTotal() {
        return precoTotal;
    }

    public Date getDataCompra() {
        return dataCompra;
    }

    public String getStatusPedido() {
        return statusPedido;
    }

    public void setStatusPedido(String statusPedido) {
        this.statusPedido = statusPedido;
    }

    /**
     * Calcula o valor total final percorrendo os itens consolidados.
     */
    private double calcularTotal() {
        double total = 0;
        for (ItemPedido item : itens) {
            total += item.calcularSubTotal();
        }
        return total;
    }

    /**
     * Mostra o relatório completo do Pedido no ecrã.
     */
    public void mostrarPedido() {
        System.out.println("\n=================================");
        System.out.println("         DETALHES DO PEDIDO      ");
        System.out.println("=================================");
        System.out.println("Cliente: " + usuario.getNome());
        System.out.println("E-mail: " + usuario.getEmail());
        System.out.println("Data: " + dataCompra);
        System.out.println("Status: " + statusPedido);
        System.out.println("---------------------------------");

        for (ItemPedido item : itens) {
            System.out.println("- " + item.getProduto().getNome()
                    + " | Qtd: " + item.getQuantidade()
                    + " | Subtotal: " + item.calcularSubTotal() + " CVE");
        }

        System.out.println("---------------------------------");
        System.out.println("TOTAL FINAL: " + precoTotal + " CVE");
        System.out.println("=================================\n");
    }
}