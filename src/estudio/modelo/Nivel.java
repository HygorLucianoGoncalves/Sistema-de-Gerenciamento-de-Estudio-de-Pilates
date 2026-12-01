package estudio.modelo;

/**
 * Nível usado para a experiência do aluno e para a dificuldade do exercício. O valor
 * numérico (1 a 3) é usado no relatório de evolução.
 */
public enum Nivel {
    /** Iniciante, valor 1. */
    INICIANTE("Iniciante", 1),

    /** Intermediário, valor 2. */
    INTERMEDIARIO("Intermediário", 2),

    /** Avançado, valor 3. */
    AVANCADO("Avançado", 3);

    /** Nome mostrado nas telas. */
    private final String rotulo;

    /** Peso numérico do nível (1 a 3). */
    private final int valor;

    /**
     * Cria um nível.
     *
     * @param rotulo nome mostrado nas telas
     * @param valor peso numérico do nível
     */
    Nivel(String rotulo, int valor) {
        this.rotulo = rotulo;
        this.valor = valor;
    }

    /**
     * Informa o peso numérico do nível.
     *
     * @return valor de 1 a 3
     */
    public int getValor() {
        return valor;
    }

    /**
     * Texto usado nas caixas de seleção e tabelas.
     *
     * @return o nome do nível
     */
    @Override
    public String toString() {
        return rotulo;
    }
}
