package estudio.modelo;

/**
 * Classe abstrata com os dados comuns a alunos e instrutores. Não pode ser instanciada: só
 * existem Aluno e Instrutor.
 */
public abstract class Pessoa {

    /** Nome da pessoa (obrigatório). */
    private String nome;

    /** CPF com 11 números, guardado como foi digitado. */
    private String cpf;

    /** Telefone (obrigatório). */
    private String telefone;

    /** E-mail (obrigatório). */
    private String email;

    /**
     * Cria os dados comuns; é chamado pelas subclasses com super().
     *
     * @param nome nome da pessoa
     * @param cpf CPF com 11 números
     * @param telefone telefone de contato
     * @param email e-mail de contato
     * @throws RegraNegocioException se algum campo for inválido
     */
    protected Pessoa(String nome, String cpf, String telefone, String email) {
        setNome(nome);
        setCpf(cpf);
        setTelefone(telefone);
        setEmail(email);
    }

    /**
     * Cada subclasse informa o seu tipo (polimorfismo).
     *
     * @return o tipo da pessoa, como Aluno ou Instrutor
     */
    public abstract String getTipo();

    /**
     * Retira pontos, traço e espaços das pontas para permitir a comparação de CPFs.
     *
     * @param cpf CPF digitado (pode ser nulo)
     * @return o CPF sem pontuação, ou um texto vazio
     */
    public static String normalizarCpf(String cpf) {
        return cpf == null ? "" : cpf.replace(".", "").replace("-", "").trim();
    }

    /**
     * Devolve o nome.
     *
     * @return o nome
     */
    public String getNome() {
        return nome;
    }

    /**
     * Altera o nome.
     *
     * @param nome novo nome
     * @throws RegraNegocioException se estiver vazio
     */
    public void setNome(String nome) {
        this.nome = Validador.textoObrigatorio(nome, "Nome");
    }

    /**
     * Devolve o CPF.
     *
     * @return o CPF como foi digitado
     */
    public String getCpf() {
        return cpf;
    }

    /**
     * O CPF é obrigatório e deve ter 11 números (pontos e traço são opcionais).
     *
     * @param cpf novo CPF
     * @throws RegraNegocioException se estiver vazio ou não tiver 11 números
     */
    public void setCpf(String cpf) {
        String texto = Validador.textoObrigatorio(cpf, "CPF");
        if (!normalizarCpf(texto).matches("\\d{11}")) {
            throw new RegraNegocioException("O CPF deve ter 11 números.");
        }
        this.cpf = texto;
    }

    /**
     * Devolve o telefone.
     *
     * @return o telefone
     */
    public String getTelefone() {
        return telefone;
    }

    /**
     * Altera o telefone.
     *
     * @param telefone novo telefone
     * @throws RegraNegocioException se estiver vazio
     */
    public void setTelefone(String telefone) {
        this.telefone = Validador.textoObrigatorio(telefone, "Telefone");
    }

    /**
     * Devolve o e-mail.
     *
     * @return o e-mail
     */
    public String getEmail() {
        return email;
    }

    /**
     * Altera o e-mail.
     *
     * @param email novo e-mail
     * @throws RegraNegocioException se estiver vazio
     */
    public void setEmail(String email) {
        this.email = Validador.textoObrigatorio(email, "E-mail");
    }

    /**
     * Copia os dados comuns de outra pessoa (usado na atualização do cadastro).
     *
     * @param outra pessoa com os novos dados
     */
    protected void copiarDadosPessoais(Pessoa outra) {
        this.nome = outra.nome;
        this.cpf = outra.cpf;
        this.telefone = outra.telefone;
        this.email = outra.email;
    }

    /**
     * Texto usado nas caixas de seleção e tabelas.
     *
     * @return o nome da pessoa
     */
    @Override
    public String toString() {
        return nome;
    }
}
