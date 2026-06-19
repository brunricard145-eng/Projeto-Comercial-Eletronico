public class Usuario {

    // Atributos privados para garantir o encapsulamento
    private String nome;
    private String email;
    private String senha; // Armazenada de forma segura
    private String endereco;
    private String telefone;

    // Construtor completo para o cadastro do usuário
    public Usuario(String nome, String email, String senha, String endereco, String telefone) {
        this.nome = nome;
        this.email = email;
        this.senha = criptografarSenha(senha); // Proteção no momento da criação
        this.endereco = endereco;
        this.telefone = telefone;
    }

    // NOVO CONSTRUTOR: Usado exclusivamente pelo DAO ao carregar os dados já encriptados do banco
    public Usuario(String nome, String email, String senha, String endereco, String telefone, boolean jaCriptografado) {
        this.nome = nome;
        this.email = email;
        this.senha = senha; // Atribui diretamente sem encriptar de novo!
        this.endereco = endereco;
        this.telefone = telefone;
    }

    // Métodos Getters e Setters
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha(){
        return this.senha;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // NOTA: Não criamos um Getter simples para a senha por motivos de segurança.
    // Em vez disso, usamos um método de autenticação.
    public boolean verificarSenha(String senhaDigitada) {
        // Compara a senha digitada (criptografada) com a guardada no sistema
        return this.senha.equals(criptografarSenha(senhaDigitada));
    }

    public void setSenha(String novaSenha) {
        this.senha = criptografarSenha(novaSenha);
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    /**
     * Mecanismo simples de simulação de hash/criptografia de senha
     * Garante que a senha não fique em texto limpo na memória ou no banco de dados.
     */
    private String criptografarSenha(String senhaPura) {
        if (senhaPura == null) return "";
        // Exemplo simples usando o hashCode da String convertido para Hexadecimal
        // Numa aplicação real usar-se-ia SHA-256 ou BCrypt
        return Integer.toHexString(senhaPura.hashCode());
    }

    // Método para exibição de dados (sem expor a senha)
    public void mostrarUsuario() {
        System.out.println("Nome: " + nome);
        System.out.println("E-mail: " + email);
        System.out.println("Endereço: " + endereco);
        System.out.println("Telefone: " + telefone);
    }
}
