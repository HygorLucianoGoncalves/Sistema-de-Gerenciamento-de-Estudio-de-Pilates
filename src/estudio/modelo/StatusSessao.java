package estudio.modelo;

/** Situação de uma sessão de pilates. */
public enum StatusSessao {
    /** Sessão marcada e ainda não encerrada. */
    AGENDADA("Agendada"),

    /** Sessão que aconteceu. */
    REALIZADA("Realizada"),

    /** Sessão cancelada; o horário fica livre. */
    CANCELADA("Cancelada");

    /** Nome mostrado nas telas. */
    private final String rotulo;

    /**
     * Cria uma situação.
     *
     * @param rotulo nome mostrado nas telas
     */
    StatusSessao(String rotulo) {
        this.rotulo = rotulo;
    }

    /**
     * Texto usado nas tabelas.
     *
     * @return o nome da situação
     */
    @Override
    public String toString() {
        return rotulo;
    }
}
