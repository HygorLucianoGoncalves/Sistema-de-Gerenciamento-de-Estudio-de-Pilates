package estudio.modelo;

/** Validações usadas por várias classes do modelo. */
final class Validador {

    /** Construtor privado: a classe só tem métodos estáticos e não é instanciada. */
    private Validador() {
        // Sem nada a preparar.
    }

    /**
     * Confere um campo de texto obrigatório.
     *
     * @param valor texto digitado
     * @param campo nome do campo, usado na mensagem de erro
     * @return o texto sem espaços nas pontas
     * @throws RegraNegocioException se o texto for nulo ou estiver vazio
     */
    static String textoObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new RegraNegocioException("Preencha o campo " + campo + ".");
        }
        return valor.trim();
    }

    /**
     * Confere se um objeto obrigatório foi informado.
     *
     * @param <T> tipo do objeto
     * @param valor objeto recebido
     * @param mensagem mensagem de erro
     * @return o próprio objeto
     * @throws RegraNegocioException se o objeto for nulo
     */
    static <T> T obrigatorio(T valor, String mensagem) {
        if (valor == null) {
            throw new RegraNegocioException(mensagem);
        }
        return valor;
    }

    /**
     * Trata um campo de texto opcional.
     *
     * @param valor texto digitado (pode ser nulo)
     * @return o texto sem espaços nas pontas, ou um texto vazio
     */
    static String textoOpcional(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
