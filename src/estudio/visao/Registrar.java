package estudio.visao;

import estudio.modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Tela para criar um novo usuário. Ao ser fechada, volta para o Login. */
public class Registrar extends TelaBase {

    private static final long serialVersionUID = 1L;

    // Campos de entrada.
    private final JTextField campoLogin = new JTextField(18);
    private final JPasswordField campoSenha = new JPasswordField(18);

    /** Sem um Login anterior: abre um novo Login ao terminar. */
    public Registrar() {
        this(null);
    }

    /**
     * Sobrecarga: monta a tela e volta para o Login recebido.
     *
     * @param login tela que será mostrada ao terminar, ou nulo para criar outra
     */
    public Registrar(Login login) {
        super("Registrar", 420, 220);
        addWindowListener(new WindowAdapter() {
            // Ao fechar a tela, volta para o Login.
            @Override
            public void windowClosed(WindowEvent evento) {
                Login destino = login != null ? login : new Login();
                destino.setVisible(true);
            }
        });

        JPanel formulario = criarFormulario();
        adicionarCampo(formulario, 0, "Novo login:", campoLogin);
        adicionarCampo(formulario, 1, "Senha:", campoSenha);

        JPanel conteudo = new JPanel(new BorderLayout(10, 10));
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 30, 15, 30));
        conteudo.add(formulario, BorderLayout.CENTER);
        conteudo.add(criarPainelBotoes(
                criarBotao("Salvar", this::salvar),
                criarBotao("Voltar", this::dispose)), BorderLayout.SOUTH);
        setContentPane(conteudo);
    }

    /**
     * Cadastra o usuário e fecha a tela.
     *
     * @throws estudio.modelo.RegraNegocioException se os campos estiverem vazios ou o login
     *     já existir
     */
    private void salvar() {
        estudio.cadastrarUsuario(
                new Usuario(campoLogin.getText(), new String(campoSenha.getPassword())));
        mostrarInfo("Usuário cadastrado com sucesso!");
        dispose();
    }
}
