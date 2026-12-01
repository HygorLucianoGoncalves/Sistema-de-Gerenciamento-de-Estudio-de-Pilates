package estudio.modelo;

/** Grupo muscular trabalhado por um exercício. */
public enum GrupoMuscular {
    /** Abdômen. */
    ABDOMEN("Abdômen"),

    /** Costas. */
    COSTAS("Costas"),

    /** Pernas. */
    PERNAS("Pernas"),

    /** Glúteos. */
    GLUTEOS("Glúteos"),

    /** Braços. */
    BRACOS("Braços"),

    /** Ombros. */
    OMBROS("Ombros"),

    /** Corpo inteiro. */
    CORPO_INTEIRO("Corpo inteiro");

    /** Nome mostrado nas telas. */
    private final String rotulo;

    /**
     * Cria um grupo muscular.
     *
     * @param rotulo nome mostrado nas telas
     */
    GrupoMuscular(String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Texto usado nas caixas de seleção e tabelas.
     *
     * @return o nome do grupo muscular
     */
    @Override
    public String toString() {
        return rotulo;
    }
}
