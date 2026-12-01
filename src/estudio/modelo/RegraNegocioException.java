package estudio.modelo;

/**
 * Erro lançado quando uma regra do sistema é violada (campo vazio, CPF repetido, horário
 * ocupado, login inválido etc.). As telas capturam este erro e mostram a mensagem ao
 * usuário.
 */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Cria o erro com a mensagem que será mostrada ao usuário.
     *
     * @param mensagem texto que explica a regra violada
     */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
