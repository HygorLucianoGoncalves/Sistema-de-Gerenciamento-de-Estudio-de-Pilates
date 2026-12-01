package estudio.modelo;

/** Usuário que pode acessar o sistema. */
public class Usuario {

    /** Nome de acesso. */
    private final String login;

    /** Senha, guardada somente na memória e sem criptografia. */
    private final String senha;

    /**
     * Cria um usuário.
     *
     * @param login nome de acesso
     * @param senha senha
     * @throws RegraNegocioException se o login ou a senha estiverem vazios
     */
    public Usuario(String login, String senha) {
        this.login = Validador.textoObrigatorio(login, "Login");
        Validador.textoObrigatorio(senha, "Senha");
        this.senha = senha;
    }

    /**
     * Devolve o login.
     *
     * @return o login
     */
    public String getLogin() {
        return login;
    }

    /**
     * Não existe getSenha(): a senha só pode ser conferida. Maiúsculas e minúsculas fazem
     * diferença.
     *
     * @param tentativa senha digitada
     * @return verdadeiro se a senha estiver correta
     */
    public boolean senhaConfere(String tentativa) {
        return senha.equals(tentativa);
    }
}
