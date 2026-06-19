import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        // Inicializa o banco de dados SQLite
        ConexaoBanco.inicializarBanco();

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        ProdutoDAO produtoDAO = new ProdutoDAO();
        PedidoDAO pedidoDAO = new PedidoDAO();

        Usuario usuarioLogado = null;
        Carrinho_Compras carrinho = new Carrinho_Compras();

        String[] opcoesMenu = {
                "1. Registar Utilizador",
                "2. Fazer Login",
                "3. Listar Utilizadores",
                "4. Cadastrar Produto [Admin]",
                "5. Listar Produtos",
                "6. Adicionar ao Carrinho",
                "7. Finalizar Pedido",
                "8. Histórico de Pedidos",
                "9. Atualizar Produto",
                "10. Remover Produto",
                "11. Sair"
        };

        // Configuração global de fontes para o ecrã de apresentação
        Font fonteGrande = new Font("Arial", Font.BOLD, 16);
        Font fonteTexto = new Font("Monospaced", Font.PLAIN, 14);
        UIManager.put("OptionPane.messageFont", fonteGrande);
        UIManager.put("OptionPane.buttonFont", fonteGrande);

        while (true) {
            String status = (usuarioLogado == null) ? "Nenhum" : usuarioLogado.getNome();

            // Constrói o texto do cabeçalho formatado
            String cabecalho = "<html><body style='width: 350px; font-family: Arial;'>" +
                    "<h2 style='margin:0; color:#2A3F54;'>SISTEMA DE GESTÃO DE LOJA</h2>" +
                    "<hr>" +
                    "<p style='font-size:13px; margin:4px 0;'>👤 <b>Cliente Ativo:</b> <span style='color:green;'>" + status + "</span></p>" +
                    "<p style='font-size:13px; margin:4px 0;'>🛒 <b>Itens no Carrinho:</b> " + carrinho.getItens().size() + "</p>" +
                    "<hr>" +
                    "<p style='font-size:12px;'>Selecione a operação pretendida no menu abaixo:</p>" +
                    "</body></html>";

            // Componente de seleção customizado
            JComboBox<String> menuDropdown = new JComboBox<>(opcoesMenu);
            menuDropdown.setFont(fonteGrande);

            // Painel contentor que força uma largura maior na janela
            JPanel painelMenu = new JPanel(new BorderLayout(0, 10));
            painelMenu.add(new JLabel(cabecalho), BorderLayout.NORTH);
            painelMenu.add(menuDropdown, BorderLayout.CENTER);
            painelMenu.setPreferredSize(new Dimension(480, 180)); // Força a largura de 480px

            int resultado = JOptionPane.showConfirmDialog(
                    null,
                    painelMenu,
                    "Painel de Controlo Principal",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (resultado == JOptionPane.CANCEL_OPTION || resultado == JOptionPane.CLOSED_OPTION) {
                break;
            }

            String selecaoStr = (String) menuDropdown.getSelectedItem();
            int opcao = Integer.parseInt(selecaoStr.split("\\.")[0].trim());

            if (opcao == 11) {
                JOptionPane.showMessageDialog(null, "A encerrar o sistema. Trabalho Concluído!");
                break;
            }

            switch (opcao) {
                case 1: // REGISTAR UTILIZADOR COM LIMITAÇÃO E VALIDAÇÃO DE SENHA
                    String nome = JOptionPane.showInputDialog("Nome do Utilizador:");
                    if (nome == null || nome.isEmpty()) break;
                    String email = JOptionPane.showInputDialog("Email:");

                    // Ciclo de validação da senha (Limite: entre 4 e 12 caracteres)
                    String senha = "";
                    while (true) {
                        senha = JOptionPane.showInputDialog("Defina uma Senha (entre 4 e 12 caracteres):");

                        // Se o utilizador clicar em Cancelar ou fechar a janela, aborta o registo
                        if (senha == null) break;

                        if (senha.length() >= 4 && senha.length() <= 12) {
                            break; // Senha cumpre o limite estipulado, sai do ciclo de validação
                        } else {
                            JOptionPane.showMessageDialog(null,
                                    "⚠️ Erro de Validação: A senha introduzida tem " + senha.length() + " caracteres.\n" +
                                            "A senha deve conter obrigatoriamente entre 4 e 12 caracteres!",
                                    "Segurança e Validação",
                                    JOptionPane.WARNING_MESSAGE);
                        }
                    }
                    if (senha == null) break; // Sai do case caso o utilizador tenha cancelado a operação

                    String endereco = JOptionPane.showInputDialog("Endereço:");
                    String telefone = JOptionPane.showInputDialog("Telefone:");

                    Usuario novoUsuario = new Usuario(nome, email, senha, endereco, telefone);
                    if (usuarioDAO.salvar(novoUsuario)) {
                        JOptionPane.showMessageDialog(null, "Utilizador '" + nome + "' registado com sucesso!");
                    } else {
                        JOptionPane.showMessageDialog(null, "Erro ao registar utilizador. Email já existe?");
                    }
                    break;

                case 2: // FAZER LOGIN
                    String loginEmail = JOptionPane.showInputDialog("Digite o seu Email:");
                    if (loginEmail == null) break;
                    String loginSenha = JOptionPane.showInputDialog("Digite a sua Senha:");

                    Usuario userBanco = usuarioDAO.buscarPorEmail(loginEmail);
                    if (userBanco != null && userBanco.verificarSenha(loginSenha)) {
                        usuarioLogado = userBanco;
                        JOptionPane.showMessageDialog(null, "Login efetuado! Bem-vindo, " + usuarioLogado.getNome());
                    } else {
                        JOptionPane.showMessageDialog(null, "Email ou senha incorretos.", "Erro", JOptionPane.ERROR_MESSAGE);
                    }
                    break;

                case 3: // LISTAR UTILIZADORES EXPANDIDO
                    ArrayList<Usuario> users = usuarioDAO.listarTodosUsuarios();
                    if (users.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Nenhum utilizador registado.");
                    } else {
                        StringBuilder sb = new StringBuilder();
                        for (Usuario u : users) {
                            sb.append(String.format("• %-15s | ✉ %s\n", u.getNome(), u.getEmail()));
                        }
                        mostrarJanelaTextoGrande(sb.toString(), "Utilizadores Registados", fonteTexto);
                    }
                    break;

                case 4: // CADASTRAR PRODUTO
                    String prodNome = JOptionPane.showInputDialog("Nome do Produto:");
                    if (prodNome == null || prodNome.isEmpty()) break;
                    String desc = JOptionPane.showInputDialog("Descrição:");
                    String cat = JOptionPane.showInputDialog("Categoria:");
                    double preco = Double.parseDouble(JOptionPane.showInputDialog("Preço (CVE):"));
                    int stock = Integer.parseInt(JOptionPane.showInputDialog("Quantidade em Stock:"));

                    Produto novoProd = new Produto(prodNome, desc, cat, preco, stock);
                    if (produtoDAO.salvar(novoProd)) {
                        JOptionPane.showMessageDialog(null, "Produto cadastrado com sucesso!");
                    } else {
                        JOptionPane.showMessageDialog(null, "Erro ao guardar produto.");
                    }
                    break;

                case 5: // LISTAR PRODUTOS EXPANDIDO
                    ArrayList<Produto> prods = produtoDAO.listarTodos();
                    if (prods.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Nenhum produto em stock.");
                    } else {
                        StringBuilder sb = new StringBuilder();
                        for (Produto p : prods) {
                            sb.append(String.format("📦 %-15s | 💰 %8.2f CVE | Stock: %d\n",
                                    p.getNome(), p.getPreco(), p.getStock()));
                        }
                        mostrarJanelaTextoGrande(sb.toString(), "Inventário de Produtos", fonteTexto);
                    }
                    break;

                case 6: // ADICIONAR AO CARRINHO POR ÍNDICE EXPANDIDO
                    ArrayList<Usuario> clientes = usuarioDAO.listarTodosUsuarios();
                    if (clientes.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Cadastre um utilizador primeiro!");
                        break;
                    }

                    StringBuilder sbClientes = new StringBuilder();
                    for (int i = 0; i < clientes.size(); i++) {
                        sbClientes.append(String.format("[%d] %s\n", i, clientes.get(i).getNome()));
                    }

                    String idxCliStr = pedirInputGrande(sbClientes.toString(), "Selecione o Índice do Cliente", fonteTexto);
                    if (idxCliStr == null || idxCliStr.isEmpty()) break;
                    int idxCli = Integer.parseInt(idxCliStr.trim());

                    if (idxCli < 0 || idxCli >= clientes.size()) {
                        JOptionPane.showMessageDialog(null, "Índice inválido.");
                        break;
                    }
                    usuarioLogado = clientes.get(idxCli);

                    boolean continuar = true;
                    while (continuar) {
                        ArrayList<Produto> listaP = produtoDAO.listarTodos();
                        if (listaP.isEmpty()) {
                            JOptionPane.showMessageDialog(null, "Sem produtos no banco.");
                            break;
                        }

                        StringBuilder sbProds = new StringBuilder();
                        for (int i = 0; i < listaP.size(); i++) {
                            sbProds.append(String.format("[%d] %-15s (Stock: %d)\n", i, listaP.get(i).getNome(), listaP.get(i).getStock()));
                        }

                        String idxProdStr = pedirInputGrande(sbProds.toString(), "Digite o índice do produto:", fonteTexto);
                        if (idxProdStr == null || idxProdStr.isEmpty()) break;
                        int idxProd = Integer.parseInt(idxProdStr.trim());

                        if (idxProd < 0 || idxProd >= listaP.size()) {
                            JOptionPane.showMessageDialog(null, "Produto inválido!");
                            continue;
                        }

                        Produto escolhido = listaP.get(idxProd);
                        int qtd = Integer.parseInt(JOptionPane.showInputDialog("Quantidade para " + escolhido.getNome() + ":"));

                        if (qtd <= 0 || qtd > escolhido.getStock()) {
                            JOptionPane.showMessageDialog(null, "Quantidade indisponível.");
                            continue;
                        }

                        carrinho.adicionarItem(escolhido, qtd);
                        JOptionPane.showMessageDialog(null, escolhido.getNome() + " adicionado ao carrinho!");

                        int resp = JOptionPane.showConfirmDialog(null, "Deseja adicionar mais algum produto?", "Carrinho", JOptionPane.YES_NO_OPTION);
                        if (resp == JOptionPane.NO_OPTION) {
                            continuar = false;
                        }
                    }
                    break;

                case 7: // FINALIZAR PEDIDO
                    if (usuarioLogado == null || carrinho.getItens().isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Carrinho vazio ou nenhum cliente associado.");
                        break;
                    }

                    Pedidos novoPedido = new Pedidos(usuarioLogado, carrinho);
                    if (pedidoDAO.salvar(novoPedido)) {
                        JOptionPane.showMessageDialog(null, "✅ Pedido fechado com sucesso e sincronizado no SQLite!");
                        for (ItemPedido item : novoPedido.getItens()) {
                            produtoDAO.deduzirEstoque(item.getProduto().getNome(), item.getQuantidade());
                        }
                        carrinho = new Carrinho_Compras();
                        usuarioLogado = null;
                    } else {
                        JOptionPane.showMessageDialog(null, "Erro ao processar o pedido.");
                    }
                    break;

                case 8: // HISTÓRICO DE PEDIDOS EXPANDIDO
                    ArrayList<String> historico = pedidoDAO.listarTodosPedidos();
                    if (historico.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Nenhum pedido realizado.");
                    } else {
                        StringBuilder sbHist = new StringBuilder();
                        for (String ped : historico) {
                            sbHist.append(ped).append("\n--------------------------------------------\n");
                        }
                        mostrarJanelaTextoGrande(sbHist.toString(), "Relatório de Vendas (SQLite)", fonteTexto);
                    }
                    break;

                case 9: // ATUALIZAR PRODUTO POR ÍNDICE EXPANDIDO
                    ArrayList<Produto> prodsAlt = produtoDAO.listarTodos();
                    if (prodsAlt.isEmpty()) {
                        JOptionPane.showMessageDialog(null, "Sem produtos para alterar.");
                        break;
                    }

                    StringBuilder sbAlt = new StringBuilder();
                    for (int i = 0; i < prodsAlt.size(); i++) {
                        sbAlt.append(String.format("[%d] %s\n", i, prodsAlt.get(i).getNome()));
                    }
                    String idxAltStr = pedirInputGrande(sbAlt.toString(), "Selecione o índice para atualizar", fonteTexto);
                    if (idxAltStr == null || idxAltStr.isEmpty()) break;
                    int idxAlt = Integer.parseInt(idxAltStr.trim());

                    String nomeAlt = prodsAlt.get(idxAlt).getNome();
                    String opStr = JOptionPane.showInputDialog("O que alterar em " + nomeAlt + "?\n1. Preço\n2. Stock\n3. Ambos");
                    if (opStr == null) break;
                    int operacao = Integer.parseInt(opStr.trim());

                    double prNovo = 0; int stNovo = 0;
                    if (operacao == 1 || operacao == 3) prNovo = Double.parseDouble(JOptionPane.showInputDialog("Novo Preço (CVE):"));
                    if (operacao == 2 || operacao == 3) stNovo = Integer.parseInt(JOptionPane.showInputDialog("Novo Stock:"));

                    if (produtoDAO.atualizarPrecoEEstoque(nomeAlt, prNovo, stNovo, operacao)) {
                        JOptionPane.showMessageDialog(null, "Produto modificado com sucesso!");
                    }
                    break;

                case 10: // REMOVER PRODUTO POR ÍNDICE EXPANDIDO
                    ArrayList<Produto> prodsRem = produtoDAO.listarTodos();
                    if (prodsRem.isEmpty()) break;

                    StringBuilder sbRem = new StringBuilder();
                    for (int i = 0; i < prodsRem.size(); i++) {
                        sbRem.append(String.format("[%d] %s\n", i, prodsRem.get(i).getNome()));
                    }
                    String idxRemStr = pedirInputGrande(sbRem.toString(), "Selecione o índice para remover", fonteTexto);
                    if (idxRemStr == null || idxRemStr.isEmpty()) break;
                    int idxRem = Integer.parseInt(idxRemStr.trim());

                    String nomeRem = prodsRem.get(idxRem).getNome();
                    int conf = JOptionPane.showConfirmDialog(null, "Remover permanentemente do SQLite: '" + nomeRem + "'?", "Aviso de Exclusão", JOptionPane.YES_NO_OPTION);

                    if (conf == JOptionPane.YES_OPTION) {
                        if (produtoDAO.remover(nomeRem)) {
                            JOptionPane.showMessageDialog(null, "Produto removido com sucesso!");
                        }
                    }
                    break;
            }
        }
    }

    // Método Auxiliar 1: Janela de Listagem TOTALMENTE REDIMENSIONÁVEL E MAXIMIZÁVEL
    private static void mostrarJanelaTextoGrande(String texto, String titulo, Font fonte) {
        JTextArea textArea = new JTextArea(texto);
        textArea.setFont(fonte);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 400)); // Tamanho inicial generoso

        JOptionPane optionPane = new JOptionPane(scrollPane, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog(null, titulo);

        dialog.setResizable(true); // 🔥 Ativa os botões de maximizar e redimensionar!
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    // Método Auxiliar 2: Prompt de Input TOTALMENTE REDIMENSIONÁVEL E MAXIMIZÁVEL
    private static String pedirInputGrande(String listaTexto, String instrucao, Font fonte) {
        JTextArea textArea = new JTextArea(listaTexto);
        textArea.setFont(fonte);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(600, 300)); // Tamanho inicial largo

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(new JLabel("<html><b>" + instrucao + "</b></html>"), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        JTextField inputField = new JTextField();
        inputField.setFont(fonte);
        panel.add(inputField, BorderLayout.SOUTH);

        JOptionPane optionPane = new JOptionPane(panel, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
        JDialog dialog = optionPane.createDialog(null, "Seleção por Índice");

        dialog.setResizable(true); // 🔥 Ativa os botões de maximizar e redimensionar!
        dialog.pack();
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);

        Object valorSelecionado = optionPane.getValue();
        if (valorSelecionado != null && (int) valorSelecionado == JOptionPane.OK_OPTION) {
            return inputField.getText();
        }
        return null;
    }
}