import java.util.ArrayList;

public class Carrinho_Compras {

    // Lista de itens adicionados temporariamente ao carrinho
    private ArrayList<ItemPedido> itens;

    // CORRIGIDO: O nome do construtor agora combina exatamente com a classe
    public Carrinho_Compras() {
        this.itens = new ArrayList<>();
    }

    // Retorna a lista de itens do carrinho
    public ArrayList<ItemPedido> getItens() {
        return itens;
    }

    /**
     * Adiciona um produto ao carrinho.
     * Se o produto já existir no carrinho, apenas atualiza a quantidade.
     */
    public void adicionarItem(Produto produto, int quantidade) {
        if (quantidade <= 0) {
            System.out.println("Quantidade inválida para adição!");
            return;
        }

        // Verifica se há stock suficiente antes de meter no carrinho
        if (produto.getStock() < quantidade) {
            System.out.println("Stock insuficiente para o produto: " + produto.getNome());
            return;
        }

        // Verifica se o produto já está no carrinho para não duplicar linhas
        for (int i = 0; i < itens.size(); i++) {
            ItemPedido item = itens.get(i);
            if (item.getProduto().getNome().equalsIgnoreCase(produto.getNome())) {
                int novaQuantidade = item.getQuantidade() + quantidade;

                // Valida novamente o stock com base na nova quantidade total esperada
                if (produto.getStock() < novaQuantidade) {
                    System.out.println("Não é possível adicionar mais unidades. Limite de stock atingido!");
                    return;
                }

                // Atualiza remove o antigo e adiciona com a nova quantidade
                itens.remove(i);
                itens.add(new ItemPedido(produto, novaQuantidade));
                System.out.println("Quantidade atualizada no carrinho: " + produto.getNome());
                return;
            }
        }

        // Se for um produto novo no carrinho, adiciona um novo ItemPedido
        itens.add(new ItemPedido(produto, quantidade));
        System.out.println(produto.getNome() + " adicionado ao carrinho!");
    }

    /**
     * Remove completamente um item do carrinho com base no nome do produto.
     */
    public boolean removerItem(String nomeProduto) {
        for (int i = 0; i < itens.size(); i++) {
            ItemPedido item = itens.get(i);
            if (item.getProduto().getNome().equalsIgnoreCase(nomeProduto)) {
                itens.remove(i);
                System.out.println(nomeProduto + " foi removido do carrinho.");
                return true;
            }
        }
        System.out.println("Produto não encontrado no carrinho!");
        return false;
    }

    /**
     * Calcula o valor total acumulado no carrinho atualmente.
     */
    public double calcularTotalCarrinho() {
        double total = 0;
        for (ItemPedido item : itens) {
            total += item.calcularSubTotal();
        }
        return total;
    }

    /**
     * Limpa todo o conteúdo do carrinho.
     */
    public void limparCarrinho() {
        this.itens.clear();
    }

    /**
     * Mostra o estado atual do carrinho no ecrã.
     */
    public void mostrarCarrinho() {
        if (itens.isEmpty()) {
            System.out.println("\nO seu carrinho de compras está vazio!");
            return;
        }

        System.out.println("\n===== CARRINHO DE COMPRAS =====");
        for (ItemPedido item : itens) {
            System.out.println("- " + item.getProduto().getNome()
                    + " | Qtd: " + item.getQuantidade()
                    + " | Subtotal: " + item.calcularSubTotal() + " CVE");
        }
        System.out.println("===============================");
        System.out.println("TOTAL DO CARRINHO: " + calcularTotalCarrinho() + " CVE");
    }
}