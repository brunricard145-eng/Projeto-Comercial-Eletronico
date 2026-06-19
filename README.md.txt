# 🛒 Sistema de Gestão de Loja Comercial

**Curso:** Engenharia Informática e Sistemas Computacionais  
**Disciplina:** Programação Orientada a Objetos (POO)  
**Instituição:** Universidade de Mindelo  
**Docente:** Prof. Joelson Adolfo Santos Spínola  

---

## 📝 1. Relatório Técnico do Projeto

### 1.1. Introdução e Objetivo
Este projeto consiste no desenvolvimento de uma aplicação robusta em **Java** para a automação e gestão de fluxos comerciais (venda de produtos). O objetivo principal é aplicar os conceitos fundamentais do paradigma de Programação Orientada a Objetos (POO) combinados com a persistência de dados local utilizando o motor de base de dados **SQLite**.

### 1.2. Arquitetura e Decisões de Implementação
O sistema foi estruturado seguindo o padrão de arquitetura modular, separando as responsabilidades do sistema de forma clara:
* **Camada de Modelo (Entities):** Classes puras de objetos (`Usuario`, `Produto`, `Pedidos`, `ItemPedido`) que moldam o domínio do negócio.
* **Camada de Persistência (DAO - Data Access Object):** Classes encarregues de isolar todas as queries SQL (`UsuarioDAO`, `ProdutoDAO`, `PedidoDAO`), garantindo que o código principal não dependa diretamente do banco de dados.
* **Camada de Interface (View/Main):** Construída com a biblioteca gráfica **Java Swing** (`JOptionPane` e `JDialog`), oferecendo caixas de diálogo interativas, responsivas, redimensionáveis e fáceis de utilizar.

### 1.3. Requisitos e Regras de Negócio Implementadas
* **Validação de Segurança:** O sistema barra registos de utilizadores com senhas fora do intervalo seguro estipulado (mínimo de 4 e máximo de 12 caracteres).
* **Controlo Crítico de Stock:** Operações de compra realizam a dedução imediata das quantidades no SQLite. O carrinho impede a inserção de produtos acima da capacidade disponível em armazém.
* **Operações CRUD Completas:** Listagem por indexação numérica para modificação e eliminação segura de registos.

---

## 📚 3. Bibliotecas e Frameworks Externas (Justiticação)

Para que o sistema funcione de forma robusta e persistente, foi necessária a integração de componentes externos ao ecossistema padrão do Java SE:

1.  **SQLite JDBC Driver (`org.xerial:sqlite-jdbc`):**
    * *Justificação:* O Java, por si só, não traz um motor de base de dados embutido que guarde ficheiros localmente de forma relacional sem configuração complexa. Esta biblioteca externa funciona como um "tradutor" (driver) que permite ao código Java comunicar diretamente com o ficheiro local do banco de dados SQLite através da API padrão `java.sql`. Foi escolhida por ser leve, dispensar a instalação de servidores pesados (como MySQL ou PostgreSQL) e criar a base de dados num único ficheiro local, facilitando a portabilidade do projeto académico.

---

## ⚙️ 4. Funcionamento Detalhado das Classes

O projeto segue o padrão arquitetural de separação de responsabilidades. Abaixo está detalhado o papel e funcionamento de cada classe do sistema:

### 4.1. Camada de Modelo (Entities)
* **`Usuario`:** Modela o cliente da loja. Guarda os atributos de registo (Nome, Email, Endereço, Telefone) e encapsula a segurança através do método `verificarSenha(String)` para autenticação no Login.
* **`Produto`:** Representa os itens do inventário. Contém informações cruciais como o nome, preço unitário (em CVE) e a quantidade atual em `stock`.
* **`ItemPedido`:** Funciona como uma classe associativa. Ela junta um objeto `Produto` a uma `quantidade` específica escolhida pelo utilizador, calculando dinamicamente o subtotal daquela linha de compra.
* **`Carrinho_Compras`:** Funciona como uma memória temporária (em runtime). Armazena uma lista (`ArrayList`) de objetos `ItemPedido`. Permite adicionar novos itens acumulando quantidades e limpa a estrutura assim que a venda é fechada.
* **`Pedidos`:** Consolida a venda final. Associa o `Usuario` ativo que realizou a compra à lista definitiva de `ItemPedido` transferidos do carrinho, além de calcular o valor total faturado.

### 4.2. Camada de Persistência (DAO - Data Access Object)
* **`ConexaoBanco`:** Responsável por carregar o driver do SQLite e gerir o ciclo de vida da ligação física com o ficheiro da base de dados através do método `conectar()`. Também executa o script de inicialização para criar as tabelas automaticamente se elas não existirem.
* **`UsuarioDAO`:** Concentra as operações SQL de utilizadores. Contém os métodos de inserção (`salvar`), busca por email para validação de credenciais, e listagem para o relatório do administrador.
* **`ProdutoDAO`:** Realiza o CRUD do inventário no SQLite. Além de inserir e listar, possui a lógica crítica de `deduzirEstoque` (atua na finalização do pedido) e `atualizarPrecoEEstoque`, que altera apenas os campos selecionados sem corromper dados antigos.
* **`PedidoDAO`:** Trata da persistência histórica das vendas. Grava o cabeçalho do pedido e lê os dados relacionais para montar a String formatada do Histórico de Vendas.

---

## 🚀 5. Funcionamento do Fluxo Principal (`Main.java`)

A classe `Main.java` funciona como o **Orquestrador Central e Controlador do Sistema**. Ela executa uma estrutura em ciclo contínuo e orientada a eventos textuais:

1.  **Inicialização:** Ao arrancar, chama imediatamente o método estático `ConexaoBanco.inicializarBanco()` para garantir a integridade das tabelas do SQLite. De seguida, instancia os objetos DAO e aloca o `Carrinho_Compras` vazio na memória.
2.  **Configuração Estética (Apresentação):** Altera as propriedades globais do `UIManager` do Java Swing para aumentar o tamanho de letra das caixas de diálogo, prevenindo problemas de leitura em apresentações por projetor.
3.  **O Ciclo do Menu (`while(true)`):** Roda um loop infinito que renderiza um `JOptionPane` costumizado contendo um `JComboBox` (Menu Dropdown largo). Esse painel exibe em tempo real o **Cliente Ativo** logado e o **número de itens atuais no carrinho**.
4.  **Controlo de Fluxo (`switch-case`):** Conforme a opção selecionada no Dropdown, o fluxo divide-se:
    * *Opções 1 e 2:* Gerem o registo e autenticação, alterando o estado da variável `usuarioLogado`. No registo, um ciclo interno `while(true)` valida se o comprimento da senha cumpre estritamente o limite de 4 a 12 caracteres antes de enviar os dados para o banco.
    * *Opções 3, 5 e 8:* Extraem dados dos DAOs e invocam o método auxiliar `mostrarJanelaTextoGrande`, que cria caixas de texto com barras de rolagem (`JScrollPane`) configuradas como **redimensionáveis e maximizáveis** via `JDialog`.
    * *Opções 6 e 7 (Fluxo do Carrinho):** A opção 6 exibe os clientes e produtos em listas indexadas numéricas (`[0], [1]...`) criadas pelo método `pedirInputGrande`. O utilizador digita o número do índice e a quantidade pretendida. O sistema valida se há stock suficiente e insere no carrinho. A opção 7 junta o cliente ao carrinho, grava no banco e abate o stock dos produtos correspondentes.
    * *Opções 9 e 10:* Permitem atualizar valores ou remover permanentemente registos de produtos usando a mesma técnica de seleção rápida por índices numéricos.
5.  **Encerramento Seguro:** A opção 11 ou o fecho manual da janela quebra o ciclo `while(true)`, encerrando a execução do programa Java em segurança.


## 📊 2. Diagrama de Classes UML

O diagrama abaixo ilustra a modelação das entidades do sistema, os seus atributos, métodos e as relações de associação e composição (como a relação entre o Pedido, Itens e Produtos).

```mermaid
classDiagram
    class Usuario {
        -String nome
        -String email
        -String senha
        -String endereco
        -String telefone
        +verificarSenha(String senha) boolean
        +getNome() String
        +getEmail() String
    }

    class Produto {
        -String nome
        -String descricao
        -String categoria
        -double preco
        -int stock
        +getNome() String
        +getPreco() double
        +getStock() int
    }

    class ItemPedido {
        -Produto produto
        -int quantidade
        +getProduto() Produto
        +getQuantidade() int
        +Subtotal() double
    }

    class Carrinho_Compras {
        -ArrayList~ItemPedido~ itens
        +adicionarItem(Produto p, int qtd) void
        +getItens() ArrayList
        +limpar() void
    }

    class Pedidos {
        -Usuario usuario
        -ArrayList~ItemPedido~ itens
        -double total
        +getUsuario() Usuario
        +getItens() ArrayList
    }

    Pedidos "1" *-- "1..*" ItemPedido : Composto por
    ItemPedido "1" --> "1" Produto : Referencia
    Pedidos "1" --> "1" Usuario : Pertence a
    Carrinho_Compras "1" *-- "0..*" ItemPedido : Armazena provisoriamente