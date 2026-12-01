package estudio.modelo;

/** Equipamento disponível no estúdio. */
public class Equipamento {

    /** Nome do equipamento. */
    private String nome;

    /** Quantidade disponível (zero ou mais). */
    private int quantidade;

    /**
     * Cria um equipamento.
     *
     * @param nome nome do equipamento
     * @param quantidade quantidade disponível
     * @throws RegraNegocioException se o nome estiver vazio ou a quantidade for negativa
     */
    public Equipamento(String nome, int quantidade) {
        setNome(nome);
        setQuantidade(quantidade);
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
     * Devolve a quantidade.
     *
     * @return a quantidade disponível
     */
    public int getQuantidade() {
        return quantidade;
    }

    /**
     * Altera a quantidade.
     *
     * @param quantidade nova quantidade
     * @throws RegraNegocioException se for negativa
     */
    public void setQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new RegraNegocioException("A quantidade não pode ser negativa.");
        }
        this.quantidade = quantidade;
    }

    /**
     * Copia os dados de outro equipamento (usado na atualização).
     *
     * @param outro equipamento com os novos dados
     */
    void copiarDados(Equipamento outro) {
        this.nome = outro.nome;
        this.quantidade = outro.quantidade;
    }

    /**
     * Texto que representa o equipamento.
     *
     * @return o nome
     */
    @Override
    public String toString() {
        return nome;
    }
}
