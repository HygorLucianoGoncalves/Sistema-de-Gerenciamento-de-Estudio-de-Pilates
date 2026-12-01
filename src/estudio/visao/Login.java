package estudio.visao;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Tela de entrada do sistema. */
public class Login extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Campos de entrada.
    private final JTextField campoLogin = new JTextField(18);
    private final JPasswordField campoSenha = new JPasswordField(18);

    /** Monta a tela com login, senha e os botões Entrar e Registrar. */
    public Login() {
        super("Login", 420, 220);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel formulario = criarFormulario();
        adicionarCampo(formulario, 0, "Login:", campoLogin);
        adicionarCampo(formulario, 1, "Senha:", campoSenha);

        JButton entrar = criarBotao("Entrar", this::entrar);
        JButton registrar = criarBotao("Registrar", this::abrirRegistrar);
        getRootPane().setDefaultButton(entrar); // a tecla Enter aciona o botão

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 30, 15, 30));
        conteudo.add(formulario, BorderLayout.CENTER);
        conteudo.add(criarPainelBotoes(entrar, registrar), BorderLayout.SOUTH);
        setContentPane(conteudo);
    }

    /**
     * Confere o acesso, abre a Home e fecha o Login.
     *
     * @throws estudio.modelo.RegraNegocioException se o login ou a senha estiverem errados
     */
    private void entrar() {
        estudio.autenticar(campoLogin.getText(), new String(campoSenha.getPassword()));
        new Home().setVisible(true);
        dispose();
    }

    /** Limpa a senha, abre a tela Registrar e esconde o Login. */
    private void abrirRegistrar() {
        campoSenha.setText("");
        new Registrar(this).setVisible(true);
        setVisible(false);
    }
}
