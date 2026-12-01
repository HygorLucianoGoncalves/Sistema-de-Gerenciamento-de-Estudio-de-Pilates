package estudio.modelo;

/** Exercício disponível no catálogo do estúdio. */
public class Exercicio {

    /** Nome do exercício. */
    private String nome;

    /** Explicação de como o exercício é feito. */
    private String descricao;

    /** Grupo muscular alvo. */
    private GrupoMuscular grupoMuscular;

    /** Nível de dificuldade. */
    private Nivel dificuldade;

    /**
     * Cria um exercício; todos os campos são obrigatórios.
     *
     * @param nome nome do exercício
     * @param descricao descrição
     * @param grupoMuscular grupo muscular alvo
     * @param dificuldade nível de dificuldade
     * @throws RegraNegocioException se algum campo não for informado
     */
    public Exercicio(String nome, String descricao,
                     GrupoMuscular grupoMuscular, Nivel dificuldade) {
        setNome(nome);
        setDescricao(descricao);
        setGrupoMuscular(grupoMuscular);
        setDificuldade(dificuldade);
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
     * Devolve a descrição.
     *
     * @return a descrição
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Altera a descrição.
     *
     * @param descricao nova descrição
     * @throws RegraNegocioException se estiver vazia
     */
    public void setDescricao(String descricao) {
        this.descricao = Validador.textoObrigatorio(descricao, "Descrição");
    }

    /**
     * Devolve o grupo muscular.
     *
     * @return o grupo muscular
     */
    public GrupoMuscular getGrupoMuscular() {
        return grupoMuscular;
    }

    /**
     * Altera o grupo muscular.
     *
     * @param grupoMuscular novo grupo
     * @throws RegraNegocioException se não for informado
     */
    public void setGrupoMuscular(GrupoMuscular grupoMuscular) {
        this.grupoMuscular =
                Validador.obrigatorio(grupoMuscular, "Selecione o grupo muscular.");
    }

    /**
     * Devolve a dificuldade.
     *
     * @return o nível de dificuldade
     */
    public Nivel getDificuldade() {
        return dificuldade;
    }

    /**
     * Altera a dificuldade.
     *
     * @param dificuldade novo nível
     * @throws RegraNegocioException se não for informado
     */
    public void setDificuldade(Nivel dificuldade) {
        this.dificuldade =
                Validador.obrigatorio(dificuldade, "Selecione o nível de dificuldade.");
    }

    /**
     * Copia os dados de outro exercício (usado na edição).
     *
     * @param outro exercício com os novos dados
     */
    void copiarDados(Exercicio outro) {
        this.nome = outro.nome;
        this.descricao = outro.descricao;
        this.grupoMuscular = outro.grupoMuscular;
        this.dificuldade = outro.dificuldade;
    }

    /**
     * Texto usado nas listas.
     *
     * @return o nome do exercício
     */
    @Override
    public String toString() {
        return nome;
    }
}
