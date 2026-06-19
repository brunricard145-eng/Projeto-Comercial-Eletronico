import java.util.ArrayList;

public class Relatorio {
    private ArrayList<Pedidos> listaPedidos;
    private ArrayList<Produto> listaProdutos;
    private ArrayList<Usuario> listaUsuarios;

    // Construtor que recebe as listas do sistema para análise
    public Relatorio(ArrayList<Pedidos> listaPedidos, ArrayList<Produto> listaProdutos, ArrayList<Usuario> listaUsuarios) {
        this.listaPedidos = listaPedidos;
        this.listaProdutos = listaProdutos;
        this.listaUsuarios = listaUsuarios;
    }

    /**
     * 1. Relatório de Vendas Totais e Faturamento
     */
    public void gerarRelatorioVendas() {
        System.out.println("\n=================================");
        System.out.println("     RELATÓRIO GERAL DE VENDAS   ");
        System.out.println("=================================");

        int totalPedidos = listaPedidos.size();
        double faturamentoTotal = 0;
        int totalItensVendidos = 0;

        for (Pedidos pedido : listaPedidos) {
            // Apenas contabiliza se o pedido não estiver cancelado
            if (!pedido.getStatusPedido().equalsIgnoreCase("Cancelado")) {
                faturamentoTotal += pedido.getPrecoTotal();
                for (ItemPedido item : pedido.getItens()) {
                    totalItensVendidos += item.getQuantidade();
                }
            }
        }

        System.out.println("Total de Pedidos Realizados: " + totalPedidos);
        System.out.println("Total de Itens Comercializados: " + totalItensVendidos);
        System.out.println("Faturamento Total Bruto: " + faturamentoTotal + " CVE");
        System.out.println("=================================\n");
    }

    /**
     * 2. Relatório de Produtos Mais Vendidos (Top Produtos)
     * Abordagem simples por contagem direta sem bibliotecas complexas
     */
    public void gerarRelatorioProdutosMaisVendidos() {
        System.out.println("\n=================================");
        System.out.println("      PRODUTOS MAIS VENDIDOS     ");
        System.out.println("=================================");

        if (listaProdutos.isEmpty()) {
            System.out.println("Nenhum produto cadastrado no sistema.");
            return;
        }

        // Percorre cada produto cadastrado e descobre quanto dele já foi vendido nos pedidos
        for (Produto produto : listaProdutos) {
            int qtdVendida = 0;

            for (Pedidos pedido : listaPedidos) {
                if (!pedido.getStatusPedido().equalsIgnoreCase("Cancelado")) {
                    for (ItemPedido item : pedido.getItens()) {
                        if (item.getProduto().getNome().equalsIgnoreCase(produto.getNome())) {
                            qtdVendida += item.getQuantidade();
                        }
                    }
                }
            }

            System.out.println("- " + produto.getNome() + " | Categoria: " + produto.getCategoria() + " | Total Vendido: " + qtdVendida + " unidades");
        }
        System.out.println("=================================\n");
    }

    /**
     * 3. Relatório de Usuários Mais Ativos (Quem comprou mais)
     */
    public void gerarRelatorioUsuariosMaisAtivos() {
        System.out.println("\n=================================");
        System.out.println("       USUÁRIOS MAIS ATIVOS      ");
        System.out.println("=================================");

        if (listaUsuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado no sistema.");
            return;
        }

        // Mapeia a atividade de cada usuário cadastrado
        for (Usuario usuario : listaUsuarios) {
            int pedidosFeitos = 0;
            double totalGasto = 0;

            for (Pedidos pedido : listaPedidos) {
                if (pedido.getUsuario().getEmail().equalsIgnoreCase(usuario.getEmail())) {
                    pedidosFeitos++;
                    if (!pedido.getStatusPedido().equalsIgnoreCase("Cancelado")) {
                        totalGasto += pedido.getPrecoTotal();
                    }
                }
            }

            System.out.println("- " + usuario.getNome() + " (" + usuario.getEmail() + ") | Pedidos: " + pedidosFeitos + " | Total Gasto: " + totalGasto + " CVE");
        }
        System.out.println("=================================\n");
    }

}
